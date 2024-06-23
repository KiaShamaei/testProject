package ir.rahgozin.loan.retail.service.productplan.impl;

import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.client.loanproduct.model.DecisionParam;
import ir.rahgozin.loan.retail.infrastructure.utils.BffSystemConfig;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.SectionType;
import ir.rahgozin.loan.retail.repository.calculator.ProductPlanRepository;
import ir.rahgozin.loan.retail.repository.calculator.entity.ProductPlan;
import ir.rahgozin.loan.retail.service.productplan.ProductPlanService;
import ir.rahgozin.loan.retail.service.productplan.mapper.ProductPlanServiceMapper;
import ir.rahgozin.loan.retail.service.productplan.mapper.ProductPlanServiceMapperImpl;
import ir.rahgozin.loan.retail.utils.ProductMockHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@SpringJUnitConfig({
        ProductPlanServiceImpl.class,
        ProductMockHandler.class,
        ProductPlanServiceMapperImpl.class
})
class ProductPlanServiceImplTest extends BaseUnitTest {

    @Autowired
    ProductPlanService productPlanService;
    @MockBean
    ProductPlanRepository repository;
    @Autowired
    ProductPlanServiceMapper mapper;
    @MockBean
    BffSystemConfig systemConfig;

    @Autowired
    ProductMockHandler productMockHandler;

    public static Stream<Arguments> mockProductStatus() {
        var first = new ProductStatusDto();
        first.setInterestRate(BigDecimal.valueOf(12.5));
        first.setCode("5");
        first.setName("test");
        first.setMaxAmount(BigDecimal.valueOf(330_000_000));
        first.setMinAmount(BigDecimal.valueOf(100_000_000));
        first.setMinInstallmentCount(6);
        first.setMaxInstallmentCount(9);

        var second = new ProductStatusDto();
        second.setCode("5");
        second.setInterestRate(BigDecimal.valueOf(12.5));
        second.setMaxAmount(BigDecimal.valueOf(450_000_000));
        second.setMinAmount(BigDecimal.valueOf(100_000_000));
        second.setMinInstallmentCount(6);
        second.setMaxInstallmentCount(18);

        var third = new ProductStatusDto();
        third.setCode("5");
        third.setInterestRate(BigDecimal.valueOf(12.5));
        third.setMaxAmount(BigDecimal.valueOf(400_000_000));
        third.setMinAmount(BigDecimal.valueOf(100_000_000));
        third.setMinInstallmentCount(1);
        third.setMaxInstallmentCount(9);

        var fourth = new ProductStatusDto();
        fourth.setCode("5");
        fourth.setInterestRate(BigDecimal.valueOf(12.5));
        fourth.setMaxAmount(BigDecimal.valueOf(330_000_000));
        fourth.setMinAmount(BigDecimal.valueOf(15_000_000));
        fourth.setMinInstallmentCount(6);
        fourth.setMaxInstallmentCount(9);

        var fifth = new ProductStatusDto();
        fifth.setCode("5");
        fifth.setInterestRate(BigDecimal.valueOf(12.5));
        fifth.setMaxAmount(BigDecimal.valueOf(400_000_000));
        fifth.setMinAmount(BigDecimal.valueOf(80_000_000));
        fifth.setMinInstallmentCount(6);
        fifth.setMaxInstallmentCount(9);

        var last = new ProductStatusDto();
        last.setCode("5");
        last.setInterestRate(BigDecimal.valueOf(12.5));
        last.setMaxAmount(BigDecimal.valueOf(350_000_000));
        last.setMinAmount(BigDecimal.valueOf(300_000_000));
        last.setMinInstallmentCount(6);
        last.setMaxInstallmentCount(9);

        return Stream.of(Arguments.of(first), Arguments.of(second), Arguments.of(third), Arguments.of(fourth), Arguments.of(fifth), Arguments.of(last));
    }

    @ParameterizedTest
    @MethodSource({"mockProductStatus"})
    void givenLimitedProductStatusWithInstallmentCountAndAmount_whenGeneratingDecisionParam_thenReturnListInLimitedValues(ProductStatusDto productStatusDto) {
        Mockito.when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        ProductPlan productPlan = new ProductPlan();
        productPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        productPlan.setFromAmount(BigDecimal.valueOf(100_000_000));
        productPlan.setToAmount(BigDecimal.valueOf(400_000_000));
        productPlan.setAmountDivider(3);
        productPlan.setFromInstallment(3);
        productPlan.setToInstallment(9);
        productPlan.setInstallmentDivider(2);
        productPlan.setEnabled(true);

        Mockito.when(repository.findByEnabledAndProduct_CodeAndFromAmountGreaterThanEqualAndToAmountLessThanEqualOrderByFromAmountAsc(anyBoolean(), anyString(), any(), any()))
                .thenReturn(List.of(productPlan));

        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(productStatusDto);

        assertNotNull(decisionParams);
        assertFalse(decisionParams.isEmpty());
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isGreaterThan(decisionParam.getLoanPrincipalAmount(), productStatusDto.getMaxAmount())));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isLessThan(decisionParam.getLoanPrincipalAmount(), productStatusDto.getMinAmount())));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() < productStatusDto.getMinInstallmentCount()));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() > productStatusDto.getMaxInstallmentCount()));
        assertTrue(BigDecimalUtils.areEqual(BigDecimalUtils.min(productPlan.getToAmount(), productStatusDto.getMaxAmount()), decisionParams.get(decisionParams.size() - 1).getLoanPrincipalAmount()));
        assertTrue(BigDecimalUtils.areEqual(BigDecimalUtils.max(productPlan.getFromAmount(), productStatusDto.getMinAmount()), decisionParams.get(0).getLoanPrincipalAmount()));
    }


    @ParameterizedTest
    @MethodSource({"mockProductStatus"})
    void givenLimitedProductStatusWithInstallmentCountAndAmountAndMultiplePlan_whenGeneratingDecisionParam_thenReturnListInLimitedValues(ProductStatusDto productStatusDto) {
        Mockito.when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        ProductPlan productPlan = new ProductPlan();
        productPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        productPlan.setFromAmount(BigDecimal.valueOf(10_000_000));
        productPlan.setToAmount(BigDecimal.valueOf(100_000_000));
        productPlan.setAmountDivider(4);
        productPlan.setFromInstallment(1);
        productPlan.setToInstallment(9);
        productPlan.setInstallmentDivider(2);
        productPlan.setEnabled(true);

        ProductPlan secondPlan = new ProductPlan();
        secondPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        secondPlan.setFromAmount(BigDecimal.valueOf(100_000_000));
        secondPlan.setToAmount(BigDecimal.valueOf(400_000_000));
        secondPlan.setAmountDivider(6);
        secondPlan.setFromInstallment(1);
        secondPlan.setToInstallment(18);
        secondPlan.setInstallmentDivider(2);
        secondPlan.setEnabled(true);


        var plans = List.of(productPlan, secondPlan);
        Mockito.when(repository.findByEnabledAndProduct_CodeAndFromAmountGreaterThanEqualAndToAmountLessThanEqualOrderByFromAmountAsc(anyBoolean(), anyString(), any(), any()))
                .thenReturn(plans);

        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(productStatusDto);

        assertNotNull(decisionParams);
        assertFalse(decisionParams.isEmpty());
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isGreaterThan(decisionParam.getLoanPrincipalAmount(), productStatusDto.getMaxAmount())));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isLessThan(decisionParam.getLoanPrincipalAmount(), productStatusDto.getMinAmount())));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() < productStatusDto.getMinInstallmentCount()));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() > productStatusDto.getMaxInstallmentCount()));
        assertTrue(BigDecimalUtils.areEqual(BigDecimalUtils.min(plans.get(plans.size() - 1).getToAmount(), productStatusDto.getMaxAmount()), decisionParams.get(decisionParams.size() - 1).getLoanPrincipalAmount()));
        assertTrue(BigDecimalUtils.areEqual(BigDecimalUtils.max(plans.get(0).getFromAmount(), productStatusDto.getMinAmount()), decisionParams.get(0).getLoanPrincipalAmount()));
    }


    @Test
    void givenSecondPlanFromAmountLessThanFirstPlanToAmount_whenGenerateDecision_thenThrowException() {
        Mockito.when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        ProductPlan firstPlan = new ProductPlan();
        firstPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        firstPlan.setFromAmount(BigDecimal.valueOf(100_000_000));
        firstPlan.setToAmount(BigDecimal.valueOf(400_000_000));
        firstPlan.setAmountDivider(4);
        firstPlan.setFromInstallment(3);
        firstPlan.setToInstallment(9);
        firstPlan.setInstallmentDivider(3);
        firstPlan.setEnabled(true);

        ProductPlan secondPlan = new ProductPlan();
        secondPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        secondPlan.setFromAmount(BigDecimal.valueOf(300_000_000));
        secondPlan.setToAmount(BigDecimal.valueOf(400_000_000));
        secondPlan.setAmountDivider(4);
        secondPlan.setFromInstallment(3);
        secondPlan.setToInstallment(9);
        secondPlan.setInstallmentDivider(3);
        secondPlan.setEnabled(true);

        Mockito.when(repository.findByEnabledAndProduct_CodeAndFromAmountGreaterThanEqualAndToAmountLessThanEqualOrderByFromAmountAsc(anyBoolean(), anyString(), any(), any()))
                .thenReturn(List.of(firstPlan, secondPlan));

        assertThrows(LoanGeneralException.class, () -> {
            var productStatusDto = productMockHandler.mockProductStatusDto();
            productStatusDto.setMaxAmount(BigDecimal.valueOf(330_000_000));
            productStatusDto.setMinAmount(BigDecimal.valueOf(100_000_000));
            productStatusDto.setMinInstallmentCount(3);
            productStatusDto.setMaxInstallmentCount(9);
            productPlanService.generateDecisionParams(productStatusDto);
        });

    }

    @Test
    void givenDuplicatePlans_whenGenerateDecision_thenThrowException() {
        Mockito.when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        ProductPlan firstPlan = new ProductPlan();
        firstPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        firstPlan.setFromAmount(BigDecimal.valueOf(100_000_000));
        firstPlan.setToAmount(BigDecimal.valueOf(400_000_000));
        firstPlan.setAmountDivider(4);
        firstPlan.setFromInstallment(3);
        firstPlan.setToInstallment(9);
        firstPlan.setInstallmentDivider(3);
        firstPlan.setEnabled(true);

        ProductPlan secondPlan = new ProductPlan();
        secondPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        secondPlan.setFromAmount(BigDecimal.valueOf(100_000_000));
        secondPlan.setToAmount(BigDecimal.valueOf(400_000_000));
        secondPlan.setAmountDivider(4);
        secondPlan.setFromInstallment(3);
        secondPlan.setToInstallment(9);
        secondPlan.setInstallmentDivider(3);
        secondPlan.setEnabled(true);

        Mockito.when(repository.findByEnabledAndProduct_CodeAndFromAmountGreaterThanEqualAndToAmountLessThanEqualOrderByFromAmountAsc(anyBoolean(), anyString(), any(), any()))
                .thenReturn(List.of(firstPlan, secondPlan));

        assertThrows(LoanGeneralException.class, () -> {
            var productStatusDto = productMockHandler.mockProductStatusDto();
            productStatusDto.setMaxAmount(BigDecimal.valueOf(330_000_000));
            productStatusDto.setMinAmount(BigDecimal.valueOf(100_000_000));
            productStatusDto.setMinInstallmentCount(3);
            productStatusDto.setMaxInstallmentCount(9);
            productPlanService.generateDecisionParams(productStatusDto);
        });

    }

    @Test
    void givenPlanWithFromAmountGraterThanToAmount_whenGenerateDecision_thenThrowException() {
        Mockito.when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        ProductPlan firstPlan = new ProductPlan();
        firstPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        firstPlan.setFromAmount(BigDecimal.valueOf(100_000_000));
        firstPlan.setToAmount(BigDecimal.valueOf(400_000_000));
        firstPlan.setAmountDivider(4);
        firstPlan.setFromInstallment(3);
        firstPlan.setToInstallment(9);
        firstPlan.setInstallmentDivider(3);
        firstPlan.setEnabled(true);

        ProductPlan secondPlan = new ProductPlan();
        secondPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        secondPlan.setFromAmount(BigDecimal.valueOf(400_000_000));
        secondPlan.setToAmount(BigDecimal.valueOf(100_000_000));
        secondPlan.setAmountDivider(4);
        secondPlan.setFromInstallment(3);
        secondPlan.setToInstallment(9);
        secondPlan.setInstallmentDivider(3);
        secondPlan.setEnabled(true);

        Mockito.when(repository.findByEnabledAndProduct_CodeAndFromAmountGreaterThanEqualAndToAmountLessThanEqualOrderByFromAmountAsc(anyBoolean(), anyString(), any(), any()))
                .thenReturn(List.of(firstPlan, secondPlan));

        assertThrows(LoanGeneralException.class, () -> {
            var productStatusDto = productMockHandler.mockProductStatusDto();
            productStatusDto.setMaxAmount(BigDecimal.valueOf(330_000_000));
            productStatusDto.setMinAmount(BigDecimal.valueOf(100_000_000));
            productStatusDto.setMinInstallmentCount(3);
            productStatusDto.setMaxInstallmentCount(9);
            productPlanService.generateDecisionParams(productStatusDto);
        });

    }

}