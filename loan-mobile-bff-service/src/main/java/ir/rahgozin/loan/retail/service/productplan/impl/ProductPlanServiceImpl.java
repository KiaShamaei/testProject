package ir.rahgozin.loan.retail.service.productplan.impl;

import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.retail.client.loanproduct.model.DecisionParam;
import ir.rahgozin.loan.retail.infrastructure.exception.MobileExceptionErrorCodeEnum;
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
import org.springframework.beans.factory.annotation.Value;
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

    @Value("${application.config.what-if-max-modes}")
    Integer maxMode;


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
            validatePlan(plan, productStatusDto);

            List<Integer> installmentList = getInstallmentList(plan, productStatusDto);

            // Please notice that according to our situation in some cases we have one amount value more than divider number
            BigDecimal amountStep = plan.getToAmount().subtract(plan.getFromAmount()).divide(BigDecimal.valueOf(plan.getAmountDivider()));  // CHECK
            getAmountList(previousToAmount.get(), plan.getFromAmount(), amountStep, plan.getToAmount()).forEach(amount -> {
                installmentList.forEach(loanTerm -> {
                    decisionParams.add(DecisionParam.builder()
                            .loanTerm(loanTerm).loanPrincipalAmount(amount).build());
                });
            });
            previousToAmount.set(plan.getToAmount());
        });

        if (decisionParams.size() > maxMode) {
            log.error("Error in generateDecisionParams, decisionParams.size() > maxMode, decisionParams.size():{}, maxMode:{}", decisionParams.size(), maxMode);
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_IN_WHATIF_CONFIG);
        }

        return decisionParams;
    }

    private List<Integer> getInstallmentList(ProductPlanDto plan, ProductStatusDto productStatusDto) {
        List<Integer> result = new ArrayList<>();
        /*
         * Please notice that we have already validatedPlan to (plan.getToInstallment() - plan.getFromInstallment() + 1) % plan.getInstallmentDivider() == 0
         * and in case of installment we always have one installment more than divider because we always include both fromInstallment and toInstallment
         * */
        Integer installmentStep = (plan.getToInstallment() - plan.getFromInstallment() + 1) / plan.getInstallmentDivider();   // CHECK
        for (Integer i = plan.getFromInstallment(); isLoanTermValid(i, productStatusDto); i += installmentStep) {
            result.add(Math.min(i, plan.getToInstallment()));
            if (i > plan.getToInstallment()) {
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

    private void validatePlan(ProductPlanDto plan, ProductStatusDto productStatusDto) {
        // CHECK INSTALLMENTS
        if (plan.getFromInstallment() < productStatusDto.getMinInstallmentCount()) {
            log.error("fromInstallment for plan is:{} which is less than productStatusDto minInstallment:{}",
                    plan.getFromInstallment(), productStatusDto.getMinInstallmentCount());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_PLAN_INVALID_PRODUCT_PARAM);
        }

        if (plan.getToInstallment() > productStatusDto.getMaxInstallmentCount()) {
            log.error("getToInstallment for plan is:{} which is greater than productStatusDto maxInstallment:{}",
                    plan.getToInstallment(), productStatusDto.getMaxInstallmentCount());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_PLAN_INVALID_PRODUCT_PARAM);
        }

        if ((plan.getToInstallment() - plan.getFromInstallment() + 1) % plan.getInstallmentDivider() != 0) {   // EXTRA
            log.error("getToInstallment for plan is:{} which is indivisible by getFromInstallment:{}",
                    plan.getToInstallment(), plan.getFromInstallment());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_PLAN_INVALID_PRODUCT_PARAM);
        }

        if ((plan.getToInstallment() - plan.getFromInstallment() + 1) != plan.getInstallmentDivider()) {  // EXTRA
            /*
             * this if is just because we do not have support for condition other than this in mobile-app
             * If product needs to have this option that divider must have other states related Story must be defined for that
             * */
            log.error("getToInstallment for plan is:{} which is indivisible by getFromInstallment:{}",
                    plan.getToInstallment(), plan.getFromInstallment());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_PLAN_INVALID_PRODUCT_PARAM);
        }

        // CHECK AMOUNTS
        if (BigDecimalUtils.isLessThan(plan.getFromAmount(), productStatusDto.getMinAmount())) {
            log.error("fromAmount for plan is:{} which is less than productStatusDto minAmount:{}",
                    plan.getFromAmount(), productStatusDto.getMinAmount());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_PLAN_INVALID_PRODUCT_PARAM);
        }

        if (BigDecimalUtils.isGreaterThan(plan.getToAmount(), productStatusDto.getMaxAmount())) {
            log.error("getToAmount for plan is:{} which is greater than productStatusDto maxAmount:{}",
                    plan.getToAmount(), productStatusDto.getMaxAmount());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_PLAN_INVALID_PRODUCT_PARAM);
        }

        BigDecimal amountStep = plan.getToAmount().subtract(plan.getFromAmount()).divide(BigDecimal.valueOf(plan.getAmountDivider()));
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
                    .installmentDivider(productStatusDto.getMaxInstallmentCount() - productStatusDto.getMinInstallmentCount() + 1) // Please notice that number of final steps will be divider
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
