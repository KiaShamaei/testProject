package ir.rahgozin.loan.retail.service.productplan.impl;

import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.retail.client.loanproduct.model.DecisionParam;
import ir.rahgozin.loan.retail.infrastructure.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.retail.infrastructure.utils.BffSystemConfig;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.enumuration.ProductAvailabilityStatus;
import ir.rahgozin.loan.retail.repository.calculator.ProductPlanRepository;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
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
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductPlanServiceImpl implements ProductPlanService {

    final ProductPlanRepository repository;
    final ProductPlanServiceMapper mapper;
    final BffSystemConfig bffSystemConfig;
    final BFFConfigurationService bffConfigurationService;

    @Override
    public List<ProductPlanDto> getByProductCode(String code) {
        return mapper.toCalculatorParamDtoList(
                repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(code, true));
    }

    // Todo refactor this method and don't pass optional parameters
    @Override
    public List<DecisionParam> generateDecisionParams(ProductStatusDto productStatusDto, Optional<BigDecimal> minAmount, Optional<BigDecimal> maxAmount) {

        List<ProductPlanDto> orderedPlanList = findProductPlan(productStatusDto);
        log.info("{} plans fetched for product status code {}", orderedPlanList.size(), productStatusDto.getCode());

        List<DecisionParam> decisionParams = new ArrayList<>();

        AtomicReference<BigDecimal> previousToAmount = new AtomicReference<>(BigDecimal.ZERO);
        orderedPlanList.forEach(plan -> {
            if (BigDecimalUtils.isLessThan(plan.getFromAmount(), previousToAmount.get())) {
                log.info("product plans is not sequential");
                throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_PLAN_INVALID_PRODUCT_PARAM);
            }
            if (BigDecimalUtils.isGreaterThan(plan.getFromAmount(), plan.getToAmount())) {
                log.error("assigned plans for product status by code {} is invalid, reason: {}", productStatusDto.getCode(), MobileExceptionErrorCodeEnum.ERROR_PLAN_INVALID_PRODUCT_PARAM);
                throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_PLAN_INVALID_PRODUCT_PARAM);
            }
            validateAmountsValue(plan);

            Set<Integer> installmentList = getInstallmentList(plan, productStatusDto);

            getAmountList(previousToAmount.get(), plan, productStatusDto, minAmount, maxAmount).forEach(amount -> {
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
        if (plan.getInstallmentsCalculationType().equals(ProductPlanDto.InstallmentsCalculationType.FIXED)) {
            return extractFixedLoanTerms(plan, startInstallmentCount, endInstallmentCount);
        }

        int installmentDivider = extractInstallmentDivider(plan);
        if (endInstallmentCount < startInstallmentCount) {
            return result;
        }

        int step = (endInstallmentCount - startInstallmentCount) / installmentDivider;
        int remaining = (endInstallmentCount - startInstallmentCount) % installmentDivider;
        int counter = startInstallmentCount;
        while (counter <= endInstallmentCount) {
            if (!isLoanTermValid(counter, productStatusDto)) {
                break;
            }
            result.add(counter);
            counter = counter + step;
            if (remaining > 0) {
                counter++;
                remaining--;
            } else if (step == 0) {
                break;
            }
        }
        return result;
    }

    private int extractInstallmentDivider(ProductPlanDto plan) {
        int installmentDivider;
        try {
            installmentDivider = Integer.parseInt(plan.getInstallmentsValue());
        } catch (NumberFormatException e) {
            log.error("Product plan installmentDivider is invalid product code = {}, invalid value = {}, installment type = {}", plan.getProductCode(), plan.getInstallmentsValue(), plan.getInstallmentsCalculationType());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_PLAN_INVALID_PRODUCT_PARAM);
        }
        return installmentDivider;
    }

    private Set<Integer> extractFixedLoanTerms(ProductPlanDto plan, int startInstallmentCount, int endInstallmentCount) {
        Set<Integer> result;
        try {
            result = Arrays.stream(plan.getInstallmentsValue().split(","))
                    .filter(s -> !s.isEmpty() && !s.isBlank()).map(String::strip)
                    .map(Integer::valueOf).collect(Collectors.toSet());
        } catch (NumberFormatException e) {
            log.error("Product plan fixedInstallmentsValue are invalid product code = {}, invalid value = {}, installment type = {}", plan.getProductCode(), plan.getInstallmentsValue(), plan.getInstallmentsCalculationType());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_PLAN_INVALID_PRODUCT_PARAM);
        }
        //filter the result and return only in bound terms
        result = result.stream().filter(installmentCount -> installmentCount >= startInstallmentCount &&
                installmentCount <= endInstallmentCount).collect(Collectors.toSet());

        return result;
    }

    private boolean isLoanTermValid(int loanTerm, ProductStatusDto productDto) {
        LocalDate endDate = DayUtils.moveByTenor(CurrentDateUtils.getCurrentLocalDate(), new Tenor(loanTerm, TenorCode.MONTH));
        if (productDto.getProductStatus().equals(ProductAvailabilityStatus.AVAILABLE) && (Objects.nonNull(productDto.getExpirationDate())
                && productDto.getExpirationDate().isBefore(endDate))) {
            return false;
        }

        return true;
    }

    private void validateAmountsValue(ProductPlanDto plan) {
        if (ProductPlanDto.AmountsCalculationType.FIXED_INTERVAL.equals(plan.getAmountsCalculationType())) {
            if (BigDecimalUtils.isLessThanOrEqual(plan.getAmountsValue(), BigDecimal.ZERO)) {
                log.info("Divider is fixed and amountsValue is less than or equal zero, product code: {}, amount range: {} - {}", plan.getProductCode(), plan.getFromAmount(), plan.getToAmount());
                throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_PLAN_INVALID_PRODUCT_PARAM);
            }
            return;
        }
        BigDecimal amountStep = plan.getToAmount().subtract(plan.getFromAmount()).divide(plan.getAmountsValue(), RoundingMode.DOWN);
        BigDecimal amount = plan.getFromAmount();
        int amountDivider = plan.getAmountsValue().intValue();
        for (int i = 1; i <= amountDivider; i++) {
            amount = amount.add(amountStep);
        }
        if (!amount.equals(plan.getToAmount())) {
            log.error("getToAmount for plan is:{} which is indivisible by getFromAmount:{}",
                    plan.getToAmount(), plan.getFromAmount());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_PLAN_INVALID_PRODUCT_PARAM);
        }
    }

    private List<ProductPlanDto> findProductPlan(ProductStatusDto productStatusDto) {

        List<ProductPlanDto> result = getByProductCode(productStatusDto.getCode());

        if (CollectionUtils.isEmpty(result)) {
            log.info("assigned plans for product status code {} was empty", productStatusDto.getCode());
            var defaultPlanIds = bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.DEFAULT_PRODUCT_PLAN_IDS);
            result = repository.findAllByIdInAndEnabledOrderByFromAmount(defaultPlanIds.getLongListValue(), true)
                    .stream().map(mapper::toCalculatorParamDto).toList();
        }
        return result;
    }

    private List<BigDecimal> getAmountList(BigDecimal previousAmount, ProductPlanDto plan, ProductStatusDto productStatusDto, Optional<BigDecimal> minAmount, Optional<BigDecimal> maxAmount) {
        log.info("get amount list based on {}, product code: {}, plan range:{} - {}", plan.getAmountsCalculationType(), plan.getProductCode(), plan.getFromAmount(), plan.getToAmount());
        BigDecimal comparableMinAmount;
        BigDecimal comparableMaxAmount;

        if (minAmount.isPresent() && maxAmount.isPresent()) {
            comparableMinAmount = minAmount.get();
            comparableMaxAmount = maxAmount.get();
        } else {
            comparableMinAmount = productStatusDto.getMinAmount();
            comparableMaxAmount = productStatusDto.getMaxAmount();
        }
        BigDecimal fromAmount = BigDecimalUtils.max(plan.getFromAmount(), comparableMinAmount);
        BigDecimal toAmount = BigDecimalUtils.min(plan.getToAmount(), comparableMaxAmount);
        log.info("{} - {} range is selected after comparing", fromAmount, toAmount);

        BigDecimal amount = fromAmount;
        BigDecimal stepAmount;
        if (plan.getAmountsCalculationType().equals(ProductPlanDto.AmountsCalculationType.DIVIDER)) {
            stepAmount = toAmount.subtract(amount).divide(plan.getAmountsValue(), RoundingMode.DOWN);
        } else {
            stepAmount = plan.getAmountsValue();
        }

        List<BigDecimal> amountList = new ArrayList<>();
        if (BigDecimalUtils.isLessThan(toAmount, fromAmount)) {
            return amountList;
        }

        if (BigDecimalUtils.isGreaterThan(amount, previousAmount)) {
            amountList.add(amount);
        }
        while (BigDecimalUtils.isLessThan(amount, toAmount)) {
            amount = amount.add(stepAmount);
            amountList.add(BigDecimalUtils.min(amount, toAmount));
        }
        return amountList;
    }
}
