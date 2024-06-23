package ir.rahgozin.loan.retail.service.productplan.impl;

import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.retail.client.loanproduct.model.DecisionParam;
import ir.rahgozin.loan.retail.infrastructure.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.retail.infrastructure.utils.BffSystemConfig;
import ir.rahgozin.loan.retail.model.dto.AvailableProductDto;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.repository.calculator.ProductPlanRepository;
import ir.rahgozin.loan.retail.service.productplan.ProductPlanService;
import ir.rahgozin.loan.retail.service.productplan.dto.ProductPlanDto;
import ir.rahgozin.loan.retail.service.productplan.mapper.ProductPlanServiceMapper;
import ir.rahgozin.loanschedule.utils.DayUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import net.objectlab.kit.datecalc.common.Tenor;
import net.objectlab.kit.datecalc.common.TenorCode;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductPlanServiceImpl implements ProductPlanService {

    final ProductPlanRepository repository;
    final ProductPlanServiceMapper mapper;
    final BffSystemConfig bffSystemConfig;

    @Override
    public List<ProductPlanDto> getByProductCodeAndAmountBetween(String code, BigDecimal fromAmount, BigDecimal toAmount) {
        return mapper.toCalculatorParamDtoList(
                repository.findByEnabledAndProduct_CodeAndFromAmountGreaterThanEqualAndToAmountLessThanEqualOrderByFromAmountAsc(true, code, fromAmount, toAmount));
    }

    @Override
    public List<DecisionParam> generateDecisionParams(ProductStatusDto productStatusDto) {
        List<DecisionParam> decisionParams = new ArrayList<>();

        List<ProductPlanDto> orderedPlanList = findProductPlan(productStatusDto);

        AtomicReference<BigDecimal> previousToAmount = new AtomicReference<>(BigDecimal.ZERO);
        orderedPlanList.forEach(plan -> {
            if (BigDecimalUtils.isLessThan(plan.getFromAmount(), previousToAmount.get())) {
                log.info("product plans is not sequential");
                throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_IN_WHATIF_CONFIG);
            }
            if (BigDecimalUtils.isGreaterThan(plan.getFromAmount(), plan.getToAmount())) {
                throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_IN_WHATIF_CONFIG);
            }
            validateDivider(plan);

            Set<Integer> installmentList = getInstallmentList(plan, productStatusDto);

            // Please notice that according to our situation in some cases we have one amount value more than divider number
            BigDecimal amountStep = plan.getToAmount().subtract(plan.getFromAmount()).divide(BigDecimal.valueOf(plan.getAmountDivider()), RoundingMode.DOWN);
            getAmountList(previousToAmount.get(), BigDecimalUtils.max(plan.getFromAmount(), productStatusDto.getMinAmount()),
                    amountStep, BigDecimalUtils.min(plan.getToAmount(), productStatusDto.getMaxAmount())).forEach(amount -> {
                        installmentList.forEach(loanTerm -> {
                            decisionParams.add(DecisionParam.builder()
                                    .loanTerm(loanTerm).loanPrincipalAmount(amount).build());
                        });
                    });
            previousToAmount.set(plan.getToAmount());
        });

        if (decisionParams.size() > bffSystemConfig.getWhatIfMaxModes()) {
            log.error("Error in generateDecisionParams, decisionParams.size() > maxMode, decisionParams.size():{}, maxMode:{}", decisionParams.size(), bffSystemConfig.getWhatIfMaxModes());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_IN_WHATIF_CONFIG);
        }

        return decisionParams;
    }

    private Set<Integer> getInstallmentList(ProductPlanDto plan, ProductStatusDto productStatusDto) {
        Set<Integer> result = new TreeSet<>();
        int startInstallmentCount = Math.max(plan.getFromInstallment(), productStatusDto.getMinInstallmentCount());
        int endInstallmentCount = Math.min(plan.getToInstallment(), productStatusDto.getMaxInstallmentCount());
        int step = (endInstallmentCount - startInstallmentCount) / plan.getInstallmentDivider();
        int remaining = (endInstallmentCount - startInstallmentCount) % plan.getInstallmentDivider();
        int counter = startInstallmentCount;
        while (counter <= endInstallmentCount) {
            if (!isLoanTermValid(counter, productStatusDto)) {
                break;
            }
            result.add(counter);
            counter = counter + step;
            if (remaining > 0) {
                counter++;
                remaining --;
            } else if (step == 0) {
                break;
            }
        }
        return result;
    }

    private boolean isLoanTermValid(int loanTerm, ProductStatusDto productDto) {
        LocalDate endDate = DayUtils.moveByTenor(CurrentDateUtils.getCurrentLocalDate(), new Tenor(loanTerm, TenorCode.MONTH));
        if (productDto instanceof AvailableProductDto availableProductDtoExpireDate && (Objects.nonNull(availableProductDtoExpireDate.getExpirationDate())
                && availableProductDtoExpireDate.getExpirationDate().isBefore(endDate))) {
            return false;
        }

        return true;
    }

    private void validateDivider(ProductPlanDto plan) {
        BigDecimal amountStep = plan.getToAmount().subtract(plan.getFromAmount()).divide(BigDecimal.valueOf(plan.getAmountDivider()), RoundingMode.DOWN);
        BigDecimal amount = plan.getFromAmount();
        for (int i = 1; i <= plan.getAmountDivider(); i++) {
            amount = amount.add(amountStep);
        }
        if (!amount.equals(plan.getToAmount())) {
            log.error("getToAmount for plan is:{} which is indivisible by getFromAmount:{}",
                    plan.getToAmount(), plan.getFromAmount());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_PLAN_INVALID_PRODUCT_PARAM);
        }
    }

    private List<ProductPlanDto> findProductPlan(ProductStatusDto productStatusDto) {

        List<ProductPlanDto> result = getByProductCodeAndAmountBetween(productStatusDto.getCode(), productStatusDto.getMinAmount(), productStatusDto.getMaxAmount());

        if (result.isEmpty()) {
            Integer amountDivider = productStatusDto.getMaxAmount().subtract(productStatusDto.getMinAmount()).divide(productStatusDto.getIntervalAmount(), RoundingMode.DOWN).intValue();
            result = List.of(ProductPlanDto.builder()
                    .fromAmount(productStatusDto.getMinAmount())
                    .toAmount(productStatusDto.getMaxAmount())
                    .amountDivider(amountDivider)
                    .fromInstallment(productStatusDto.getMinInstallmentCount())
                    .toInstallment(productStatusDto.getMaxInstallmentCount())
                    .installmentDivider(Math.max(productStatusDto.getMaxInstallmentCount() - productStatusDto.getMinInstallmentCount(), 1))
                    .build());
        }

        return result;
    }

    private List<BigDecimal> getAmountList(BigDecimal previousToAmount, BigDecimal fromAmount, BigDecimal stepAmount, BigDecimal toAmount) {
        List<BigDecimal> amountList = new ArrayList<>();

        BigDecimal amount = fromAmount;
        if (BigDecimalUtils.isGreaterThan(fromAmount, previousToAmount)) {
            amountList.add(amount);
        }

        while (BigDecimalUtils.isLessThan(amount, toAmount)) {
            amount = amount.add(stepAmount);
            amountList.add(BigDecimalUtils.min(amount, toAmount));
        }

        return amountList;
    }
}
