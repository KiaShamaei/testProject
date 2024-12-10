package ir.rahgozin.loan.retail.service.productplan.impl;

import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.client.loanproduct.model.DecisionParam;
import ir.rahgozin.loan.retail.infrastructure.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.retail.infrastructure.utils.BffSystemConfig;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.ProductAvailabilityStatus;
import ir.rahgozin.loan.retail.model.enumuration.SectionType;
import ir.rahgozin.loan.retail.repository.calculator.ProductPlanRepository;
import ir.rahgozin.loan.retail.repository.calculator.entity.ProductPlan;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.productplan.ProductPlanService;
import ir.rahgozin.loan.retail.service.productplan.mapper.ProductPlanServiceMapper;
import ir.rahgozin.loan.retail.service.productplan.mapper.ProductPlanServiceMapperImpl;
import ir.rahgozin.loan.retail.utils.mockhandler.ProductMockHandler;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
    @MockBean
    BFFConfigurationService bffConfigurationService;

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
        first.setProductStatus(ProductAvailabilityStatus.AVAILABLE);

        var second = new ProductStatusDto();
        second.setCode("5");
        second.setInterestRate(BigDecimal.valueOf(12.5));
        second.setMaxAmount(BigDecimal.valueOf(450_000_000));
        second.setMinAmount(BigDecimal.valueOf(100_000_000));
        second.setMinInstallmentCount(6);
        second.setMaxInstallmentCount(18);
        second.setProductStatus(ProductAvailabilityStatus.AVAILABLE);

        var third = new ProductStatusDto();
        third.setCode("5");
        third.setInterestRate(BigDecimal.valueOf(12.5));
        third.setMaxAmount(BigDecimal.valueOf(400_000_000));
        third.setMinAmount(BigDecimal.valueOf(100_000_000));
        third.setMinInstallmentCount(1);
        third.setMaxInstallmentCount(9);
        third.setProductStatus(ProductAvailabilityStatus.AVAILABLE);

        var fourth = new ProductStatusDto();
        fourth.setCode("5");
        fourth.setInterestRate(BigDecimal.valueOf(12.5));
        fourth.setMaxAmount(BigDecimal.valueOf(330_000_000));
        fourth.setMinAmount(BigDecimal.valueOf(15_000_000));
        fourth.setMinInstallmentCount(6);
        fourth.setMaxInstallmentCount(9);
        fourth.setProductStatus(ProductAvailabilityStatus.AVAILABLE);

        var fifth = new ProductStatusDto();
        fifth.setCode("5");
        fifth.setInterestRate(BigDecimal.valueOf(12.5));
        fifth.setMaxAmount(BigDecimal.valueOf(400_000_000));
        fifth.setMinAmount(BigDecimal.valueOf(80_000_000));
        fifth.setMinInstallmentCount(6);
        fifth.setMaxInstallmentCount(9);
        fifth.setProductStatus(ProductAvailabilityStatus.AVAILABLE);

        var last = new ProductStatusDto();
        last.setCode("5");
        last.setInterestRate(BigDecimal.valueOf(12.5));
        last.setMaxAmount(BigDecimal.valueOf(350_000_000));
        last.setMinAmount(BigDecimal.valueOf(300_000_000));
        last.setMinInstallmentCount(6);
        last.setMaxInstallmentCount(9);
        last.setProductStatus(ProductAvailabilityStatus.AVAILABLE);

        return Stream.of(Arguments.of(first), Arguments.of(second), Arguments.of(third), Arguments.of(fourth), Arguments.of(fifth), Arguments.of(last));
    }

    public static Stream<Arguments> mockProductStatusDTOs() {
        return ProductMockHandler.mockProductStatus().stream().map(Arguments::of);
    }


    @Test
    void givenSinglePlan_whenProductPlansHaveGap_thenGenerateDecisionParam() {
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        List<ProductPlan> plans = new ArrayList<>();
        plans.add(productMockHandler.mockProductPlan(BigDecimal.valueOf(700_000), BigDecimal.valueOf(800_000), BigDecimal.valueOf(4),
                3, 3, "1"));
        plans.add(productMockHandler.mockProductPlan(BigDecimal.valueOf(900_000), BigDecimal.valueOf(1_000_000), BigDecimal.valueOf(4),
                1, 4, "2"));
        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(plans);
        ProductStatusDto statusDto = productMockHandler.mockProductStatusDto();
        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(statusDto, Optional.empty(), Optional.empty());

        Assertions.assertEquals(decisionParams.size(), 20);
        Assertions.assertEquals(decisionParams.get(7).getLoanTerm(), 4);
        Assertions.assertEquals(decisionParams.get(7).getLoanPrincipalAmount(), BigDecimal.valueOf(900_000));
        Assertions.assertEquals(decisionParams.get(12).getLoanTerm(), 3);
        Assertions.assertEquals(decisionParams.get(12).getLoanPrincipalAmount(), BigDecimal.valueOf(950_000));
        Assertions.assertEquals(decisionParams.get(19).getLoanTerm(), 4);
        Assertions.assertEquals(decisionParams.get(19).getLoanPrincipalAmount(), BigDecimal.valueOf(1_000_000));
    }

    @Test
    void givenSinglePlan_whenProductStatusRangeIsWiderThanPlans_thenGenerateDecisionParam() {
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        List<ProductPlan> plans = new ArrayList<>();
        plans.add(productMockHandler.mockProductPlan(BigDecimal.valueOf(700_000), BigDecimal.valueOf(800_000), BigDecimal.valueOf(1),
                3, 3, "1"));
        plans.add(productMockHandler.mockProductPlan(BigDecimal.valueOf(900_000), BigDecimal.valueOf(1_000_000), BigDecimal.valueOf(4),
                1, 4, "2"));
        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(plans);
        ProductStatusDto statusDto = productMockHandler.mockProductStatusDto();
        statusDto.setMinAmount(BigDecimal.valueOf(750_000));
        statusDto.setMaxAmount(BigDecimal.valueOf(1_500_000));
        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(statusDto, Optional.empty(), Optional.empty());

        Assertions.assertEquals(decisionParams.size(), 17);
        Assertions.assertEquals(decisionParams.get(0).getLoanTerm(), 3);
        Assertions.assertEquals(decisionParams.get(0).getLoanPrincipalAmount(), BigDecimal.valueOf(750_000));
        Assertions.assertEquals(decisionParams.get(1).getLoanTerm(), 3);
        Assertions.assertEquals(decisionParams.get(1).getLoanPrincipalAmount(), BigDecimal.valueOf(800_000));
        Assertions.assertEquals(decisionParams.get(2).getLoanTerm(), 1);
        Assertions.assertEquals(decisionParams.get(2).getLoanPrincipalAmount(), BigDecimal.valueOf(900_000));
        Assertions.assertEquals(decisionParams.get(7).getLoanTerm(), 4);
        Assertions.assertEquals(decisionParams.get(7).getLoanPrincipalAmount(), BigDecimal.valueOf(925_000));
        Assertions.assertEquals(decisionParams.get(16).getLoanTerm(), 4);
        Assertions.assertEquals(decisionParams.get(16).getLoanPrincipalAmount(), BigDecimal.valueOf(1_000_000));
    }

    @Test
    void givenSinglePlan_whenProductPlansAreNotOrdered_thenThrowException() {
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        List<ProductPlan> plans = new ArrayList<>();
        plans.add(productMockHandler.mockProductPlan(BigDecimal.valueOf(700_000), BigDecimal.valueOf(800_000), BigDecimal.valueOf(1),
                3, 3, "1"));
        plans.add(productMockHandler.mockProductPlan(BigDecimal.valueOf(500_000), BigDecimal.valueOf(600_000), BigDecimal.valueOf(4),
                1, 4, "2"));
        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(plans);
        ProductStatusDto statusDto = productMockHandler.mockProductStatusDto();
        statusDto.setMinAmount(BigDecimal.valueOf(750_000));
        statusDto.setMaxAmount(BigDecimal.valueOf(1_500_000));

        LoanGeneralException loanGeneralException = Assertions.assertThrows(
                LoanGeneralException.class,
                () -> productPlanService.generateDecisionParams(statusDto, Optional.empty(), Optional.empty()));
        Assertions.assertEquals(loanGeneralException.getCode(), MobileExceptionErrorCodeEnum.ERROR_PLAN_INVALID_PRODUCT_PARAM.getErrorCode());
    }

    @Test
    void givenSinglePlan_whenAllAreActive_thenGenerateDecisionParam() {
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(List.of(productMockHandler.mockProductPlan(BigDecimal.valueOf(700000), BigDecimal.valueOf(1000000), BigDecimal.valueOf(4),
                        5, 12, "5")));
        ProductStatusDto statusDto = productMockHandler.mockProductStatusDto();
        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(statusDto, Optional.empty(), Optional.empty());

        Assertions.assertEquals(decisionParams.get(0).getLoanTerm(), 5);
        Assertions.assertEquals(decisionParams.get(0).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));
        Assertions.assertEquals(decisionParams.get(1).getLoanTerm(), 7);
        Assertions.assertEquals(decisionParams.get(1).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));
        Assertions.assertEquals(decisionParams.get(2).getLoanTerm(), 9);
        Assertions.assertEquals(decisionParams.get(2).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));
        Assertions.assertEquals(decisionParams.get(3).getLoanTerm(), 10);
        Assertions.assertEquals(decisionParams.get(3).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));
        Assertions.assertEquals(decisionParams.get(4).getLoanTerm(), 11);
        Assertions.assertEquals(decisionParams.get(4).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));
        Assertions.assertEquals(decisionParams.get(5).getLoanTerm(), 12);
        Assertions.assertEquals(decisionParams.get(5).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));

        Assertions.assertEquals(decisionParams.get(6).getLoanTerm(), 5);
        Assertions.assertEquals(decisionParams.get(6).getLoanPrincipalAmount(), BigDecimal.valueOf(775000));
        Assertions.assertEquals(decisionParams.get(7).getLoanTerm(), 7);
        Assertions.assertEquals(decisionParams.get(7).getLoanPrincipalAmount(), BigDecimal.valueOf(775000));
        Assertions.assertEquals(decisionParams.get(8).getLoanTerm(), 9);
        Assertions.assertEquals(decisionParams.get(8).getLoanPrincipalAmount(), BigDecimal.valueOf(775000));
        Assertions.assertEquals(decisionParams.get(9).getLoanTerm(), 10);
        Assertions.assertEquals(decisionParams.get(9).getLoanPrincipalAmount(), BigDecimal.valueOf(775000));
        Assertions.assertEquals(decisionParams.get(10).getLoanTerm(), 11);
        Assertions.assertEquals(decisionParams.get(10).getLoanPrincipalAmount(), BigDecimal.valueOf(775000));
        Assertions.assertEquals(decisionParams.get(11).getLoanTerm(), 12);
        Assertions.assertEquals(decisionParams.get(11).getLoanPrincipalAmount(), BigDecimal.valueOf(775000));

        Assertions.assertEquals(decisionParams.get(12).getLoanTerm(), 5);
        Assertions.assertEquals(decisionParams.get(12).getLoanPrincipalAmount(), BigDecimal.valueOf(850000));
        Assertions.assertEquals(decisionParams.get(13).getLoanTerm(), 7);
        Assertions.assertEquals(decisionParams.get(13).getLoanPrincipalAmount(), BigDecimal.valueOf(850000));
        Assertions.assertEquals(decisionParams.get(14).getLoanTerm(), 9);
        Assertions.assertEquals(decisionParams.get(14).getLoanPrincipalAmount(), BigDecimal.valueOf(850000));
        Assertions.assertEquals(decisionParams.get(15).getLoanTerm(), 10);
        Assertions.assertEquals(decisionParams.get(15).getLoanPrincipalAmount(), BigDecimal.valueOf(850000));
        Assertions.assertEquals(decisionParams.get(16).getLoanTerm(), 11);
        Assertions.assertEquals(decisionParams.get(16).getLoanPrincipalAmount(), BigDecimal.valueOf(850000));
        Assertions.assertEquals(decisionParams.get(17).getLoanTerm(), 12);
        Assertions.assertEquals(decisionParams.get(17).getLoanPrincipalAmount(), BigDecimal.valueOf(850000));

        Assertions.assertEquals(decisionParams.get(18).getLoanTerm(), 5);
        Assertions.assertEquals(decisionParams.get(18).getLoanPrincipalAmount(), BigDecimal.valueOf(925000));
        Assertions.assertEquals(decisionParams.get(19).getLoanTerm(), 7);
        Assertions.assertEquals(decisionParams.get(19).getLoanPrincipalAmount(), BigDecimal.valueOf(925000));
        Assertions.assertEquals(decisionParams.get(20).getLoanTerm(), 9);
        Assertions.assertEquals(decisionParams.get(20).getLoanPrincipalAmount(), BigDecimal.valueOf(925000));
        Assertions.assertEquals(decisionParams.get(21).getLoanTerm(), 10);
        Assertions.assertEquals(decisionParams.get(21).getLoanPrincipalAmount(), BigDecimal.valueOf(925000));
        Assertions.assertEquals(decisionParams.get(22).getLoanTerm(), 11);
        Assertions.assertEquals(decisionParams.get(22).getLoanPrincipalAmount(), BigDecimal.valueOf(925000));
        Assertions.assertEquals(decisionParams.get(23).getLoanTerm(), 12);
        Assertions.assertEquals(decisionParams.get(23).getLoanPrincipalAmount(), BigDecimal.valueOf(925000));

        Assertions.assertEquals(decisionParams.get(24).getLoanTerm(), 5);
        Assertions.assertEquals(decisionParams.get(24).getLoanPrincipalAmount(), BigDecimal.valueOf(1000000));
        Assertions.assertEquals(decisionParams.get(25).getLoanTerm(), 7);
        Assertions.assertEquals(decisionParams.get(25).getLoanPrincipalAmount(), BigDecimal.valueOf(1000000));
        Assertions.assertEquals(decisionParams.get(26).getLoanTerm(), 9);
        Assertions.assertEquals(decisionParams.get(26).getLoanPrincipalAmount(), BigDecimal.valueOf(1000000));
        Assertions.assertEquals(decisionParams.get(27).getLoanTerm(), 10);
        Assertions.assertEquals(decisionParams.get(27).getLoanPrincipalAmount(), BigDecimal.valueOf(1000000));
        Assertions.assertEquals(decisionParams.get(28).getLoanTerm(), 11);
        Assertions.assertEquals(decisionParams.get(28).getLoanPrincipalAmount(), BigDecimal.valueOf(1000000));
        Assertions.assertEquals(decisionParams.get(29).getLoanTerm(), 12);
        Assertions.assertEquals(decisionParams.get(29).getLoanPrincipalAmount(), BigDecimal.valueOf(1000000));
    }

    @Test
    void givenSinglePlan_when1To12Installment_thenGenerateDecisionParam() {
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(List.of(productMockHandler.mockProductPlan(BigDecimal.valueOf(700000), BigDecimal.valueOf(700000), BigDecimal.valueOf(1),
                        1, 12, "12")));
        ProductStatusDto statusDto = productMockHandler.mockProductStatusDto();
        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(statusDto, Optional.empty(), Optional.empty());

        Assertions.assertEquals(decisionParams.size(), 12);

        Assertions.assertEquals(decisionParams.get(0).getLoanTerm(), 1);
        Assertions.assertEquals(decisionParams.get(0).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));
        Assertions.assertEquals(decisionParams.get(1).getLoanTerm(), 2);
        Assertions.assertEquals(decisionParams.get(1).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));
        Assertions.assertEquals(decisionParams.get(2).getLoanTerm(), 3);
        Assertions.assertEquals(decisionParams.get(2).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));
        Assertions.assertEquals(decisionParams.get(3).getLoanTerm(), 4);
        Assertions.assertEquals(decisionParams.get(3).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));
        Assertions.assertEquals(decisionParams.get(4).getLoanTerm(), 5);
        Assertions.assertEquals(decisionParams.get(4).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));
        Assertions.assertEquals(decisionParams.get(5).getLoanTerm(), 6);
        Assertions.assertEquals(decisionParams.get(5).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));
        Assertions.assertEquals(decisionParams.get(6).getLoanTerm(), 7);
        Assertions.assertEquals(decisionParams.get(6).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));
        Assertions.assertEquals(decisionParams.get(7).getLoanTerm(), 8);
        Assertions.assertEquals(decisionParams.get(7).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));
        Assertions.assertEquals(decisionParams.get(8).getLoanTerm(), 9);
        Assertions.assertEquals(decisionParams.get(8).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));
        Assertions.assertEquals(decisionParams.get(9).getLoanTerm(), 10);
        Assertions.assertEquals(decisionParams.get(9).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));
        Assertions.assertEquals(decisionParams.get(10).getLoanTerm(), 11);
        Assertions.assertEquals(decisionParams.get(10).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));
        Assertions.assertEquals(decisionParams.get(11).getLoanTerm(), 12);
        Assertions.assertEquals(decisionParams.get(11).getLoanPrincipalAmount(), BigDecimal.valueOf(700000));
    }

    @Test
    void givenPlan_whenStatusIsWhiteListAndPlanIsMoreExpandedThanProductStatusLimit_thenGenerateDecisions() {
        ProductStatusDto productStatusDto = new ProductStatusDto();
        productStatusDto.setInterestRate(BigDecimal.valueOf(12.5));
        productStatusDto.setCode("5");
        productStatusDto.setName("test");
        productStatusDto.setMaxAmount(BigDecimal.valueOf(300_000_000));
        productStatusDto.setMinAmount(BigDecimal.valueOf(200_000_000));
        productStatusDto.setMinInstallmentCount(6);
        productStatusDto.setMaxInstallmentCount(9);
        productStatusDto.setProductStatus(ProductAvailabilityStatus.AVAILABLE);

        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        ProductPlan productPlan = new ProductPlan();
        productPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        productPlan.setFromAmount(BigDecimal.valueOf(100_000_000));
        productPlan.setToAmount(BigDecimal.valueOf(400_000_000));
        productPlan.setAmountsValue(BigDecimal.valueOf(3));
        productPlan.setFromInstallment(6);
        productPlan.setToInstallment(6);
        productPlan.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        productPlan.setInstallmentsValue("1");
        productPlan.setInstallmentsCalculationType(ProductPlan.InstallmentsCalculationType.DIVIDER);
        productPlan.setEnabled(true);

        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(List.of(productPlan));

        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(productStatusDto, Optional.empty(), Optional.empty());

        assertNotNull(decisionParams);
        assertFalse(decisionParams.isEmpty());
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isGreaterThan(decisionParam.getLoanPrincipalAmount(), productStatusDto.getMaxAmount())));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isLessThan(decisionParam.getLoanPrincipalAmount(), productStatusDto.getMinAmount())));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() < productStatusDto.getMinInstallmentCount()));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() > productStatusDto.getMaxInstallmentCount()));
        assertTrue(BigDecimalUtils.areEqual(BigDecimalUtils.min(productPlan.getToAmount(), productStatusDto.getMaxAmount()), decisionParams.get(decisionParams.size() - 1).getLoanPrincipalAmount()));
        assertTrue(BigDecimalUtils.areEqual(BigDecimalUtils.max(productPlan.getFromAmount(), productStatusDto.getMinAmount()), decisionParams.get(0).getLoanPrincipalAmount()));
    }


    @Test
    void givenPlanList_whenAllAreActive_thenGenerateDecisionParam() {
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(productMockHandler.mockProductPlanList());
        ProductStatusDto statusDto = productMockHandler.mockProductStatusDto();
        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(statusDto, Optional.empty(), Optional.empty());
    }

    @ParameterizedTest
    @MethodSource({"mockProductStatus"})
    void givenLimitedProductStatusWithInstallmentCountAndAmount_whenGeneratingDecisionParam_thenReturnListInLimitedValues(ProductStatusDto productStatusDto) {
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        ProductPlan productPlan = new ProductPlan();
        productPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        productPlan.setFromAmount(BigDecimal.valueOf(100_000_000));
        productPlan.setToAmount(BigDecimal.valueOf(400_000_000));
        productPlan.setAmountsValue(BigDecimal.valueOf(3));
        productPlan.setFromInstallment(3);
        productPlan.setToInstallment(9);
        productPlan.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        productPlan.setInstallmentsValue("2");
        productPlan.setInstallmentsCalculationType(ProductPlan.InstallmentsCalculationType.DIVIDER);
        productPlan.setEnabled(true);

        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(List.of(productPlan));

        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(productStatusDto, Optional.empty(), Optional.empty());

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
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        ProductPlan productPlan = new ProductPlan();
        productPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        productPlan.setFromAmount(BigDecimal.valueOf(10_000_000));
        productPlan.setToAmount(BigDecimal.valueOf(100_000_000));
        productPlan.setAmountsValue(BigDecimal.valueOf(4));
        productPlan.setFromInstallment(1);
        productPlan.setToInstallment(9);
        productPlan.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        productPlan.setInstallmentsValue("2");
        productPlan.setInstallmentsCalculationType(ProductPlan.InstallmentsCalculationType.DIVIDER);
        productPlan.setEnabled(true);

        ProductPlan secondPlan = new ProductPlan();
        secondPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        secondPlan.setFromAmount(BigDecimal.valueOf(100_000_000));
        secondPlan.setToAmount(BigDecimal.valueOf(400_000_000));
        secondPlan.setAmountsValue(BigDecimal.valueOf(6));
        secondPlan.setFromInstallment(1);
        secondPlan.setToInstallment(18);
        secondPlan.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        secondPlan.setInstallmentsValue("2");
        secondPlan.setInstallmentsCalculationType(ProductPlan.InstallmentsCalculationType.DIVIDER);
        secondPlan.setEnabled(true);


        var plans = List.of(productPlan, secondPlan);
        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(plans);

        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(productStatusDto, Optional.empty(), Optional.empty());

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
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        ProductPlan firstPlan = new ProductPlan();
        firstPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        firstPlan.setFromAmount(BigDecimal.valueOf(100_000_000));
        firstPlan.setToAmount(BigDecimal.valueOf(400_000_000));
        firstPlan.setAmountsValue(BigDecimal.valueOf(4));
        firstPlan.setFromInstallment(3);
        firstPlan.setToInstallment(9);
        firstPlan.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        firstPlan.setInstallmentsValue("3");
        firstPlan.setInstallmentsCalculationType(ProductPlan.InstallmentsCalculationType.DIVIDER);
        firstPlan.setEnabled(true);

        ProductPlan secondPlan = new ProductPlan();
        secondPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        secondPlan.setFromAmount(BigDecimal.valueOf(300_000_000));
        secondPlan.setToAmount(BigDecimal.valueOf(400_000_000));
        secondPlan.setAmountsValue(BigDecimal.valueOf(4));
        secondPlan.setFromInstallment(3);
        secondPlan.setToInstallment(9);
        secondPlan.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        secondPlan.setInstallmentsValue("3");
        secondPlan.setInstallmentsCalculationType(ProductPlan.InstallmentsCalculationType.DIVIDER);
        secondPlan.setEnabled(true);

        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(List.of(firstPlan, secondPlan));

        assertThrows(LoanGeneralException.class, () -> {
            var productStatusDto = productMockHandler.mockProductStatusDto();
            productStatusDto.setMaxAmount(BigDecimal.valueOf(330_000_000));
            productStatusDto.setMinAmount(BigDecimal.valueOf(100_000_000));
            productStatusDto.setMinInstallmentCount(3);
            productStatusDto.setMaxInstallmentCount(9);
            productPlanService.generateDecisionParams(productStatusDto, Optional.empty(), Optional.empty());
        });

    }

    @Test
    void givenDuplicatePlans_whenGenerateDecision_thenThrowException() {
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        ProductPlan firstPlan = new ProductPlan();
        firstPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        firstPlan.setFromAmount(BigDecimal.valueOf(100_000_000));
        firstPlan.setToAmount(BigDecimal.valueOf(400_000_000));
        firstPlan.setAmountsValue(BigDecimal.valueOf(4));
        firstPlan.setFromInstallment(3);
        firstPlan.setToInstallment(9);
        firstPlan.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        firstPlan.setInstallmentsValue("3");
        firstPlan.setInstallmentsCalculationType(ProductPlan.InstallmentsCalculationType.DIVIDER);
        firstPlan.setEnabled(true);

        ProductPlan secondPlan = new ProductPlan();
        secondPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        secondPlan.setFromAmount(BigDecimal.valueOf(100_000_000));
        secondPlan.setToAmount(BigDecimal.valueOf(400_000_000));
        secondPlan.setAmountsValue(BigDecimal.valueOf(4));
        secondPlan.setFromInstallment(3);
        secondPlan.setToInstallment(9);
        secondPlan.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        secondPlan.setInstallmentsValue("3");
        secondPlan.setInstallmentsCalculationType(ProductPlan.InstallmentsCalculationType.DIVIDER);
        secondPlan.setEnabled(true);

        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(List.of(firstPlan, secondPlan));

        assertThrows(LoanGeneralException.class, () -> {
            var productStatusDto = productMockHandler.mockProductStatusDto();
            productStatusDto.setMaxAmount(BigDecimal.valueOf(330_000_000));
            productStatusDto.setMinAmount(BigDecimal.valueOf(100_000_000));
            productStatusDto.setMinInstallmentCount(3);
            productStatusDto.setMaxInstallmentCount(9);
            productPlanService.generateDecisionParams(productStatusDto, Optional.empty(), Optional.empty());
        });

    }

    @Test
    void givenPlanWithFromAmountGraterThanToAmount_whenGenerateDecision_thenThrowException() {
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        ProductPlan firstPlan = new ProductPlan();
        firstPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        firstPlan.setFromAmount(BigDecimal.valueOf(100_000_000));
        firstPlan.setToAmount(BigDecimal.valueOf(400_000_000));
        firstPlan.setAmountsValue(BigDecimal.valueOf(4));
        firstPlan.setFromInstallment(3);
        firstPlan.setToInstallment(9);
        firstPlan.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        firstPlan.setInstallmentsValue("3");
        firstPlan.setInstallmentsCalculationType(ProductPlan.InstallmentsCalculationType.DIVIDER);
        firstPlan.setEnabled(true);

        ProductPlan secondPlan = new ProductPlan();
        secondPlan.setProduct(productMockHandler.mockProduct(SectionType.PRIMARY));
        secondPlan.setFromAmount(BigDecimal.valueOf(400_000_000));
        secondPlan.setToAmount(BigDecimal.valueOf(100_000_000));
        secondPlan.setAmountsValue(BigDecimal.valueOf(4));
        secondPlan.setFromInstallment(3);
        secondPlan.setToInstallment(9);
        secondPlan.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        secondPlan.setInstallmentsValue("3");
        secondPlan.setInstallmentsCalculationType(ProductPlan.InstallmentsCalculationType.DIVIDER);
        secondPlan.setEnabled(true);

        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(List.of(firstPlan, secondPlan));

        assertThrows(LoanGeneralException.class, () -> {
            var productStatusDto = productMockHandler.mockProductStatusDto();
            productStatusDto.setMaxAmount(BigDecimal.valueOf(330_000_000));
            productStatusDto.setMinAmount(BigDecimal.valueOf(100_000_000));
            productStatusDto.setMinInstallmentCount(3);
            productStatusDto.setMaxInstallmentCount(9);
            productPlanService.generateDecisionParams(productStatusDto, Optional.empty(), Optional.empty());
        });

    }

    @Test
    void givenPlansContainFixedAndDividerTypes_whenGenerateDecision_thenValidateTheGeneratedDecisionParams() {
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        List<ProductPlan> plans = productMockHandler.mockProductPlans();
        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(plans);

        var productStatusDto = productMockHandler.mockProductStatusDto();
        productStatusDto.setMinAmount(BigDecimal.valueOf(10_000_000));
        productStatusDto.setMaxAmount(BigDecimal.valueOf(400_000_000));
        productStatusDto.setMinInstallmentCount(1);
        productStatusDto.setMaxInstallmentCount(9);
        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(productStatusDto, Optional.empty(), Optional.empty());

        assertEquals(52, decisionParams.size());
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isGreaterThan(decisionParam.getLoanPrincipalAmount(), productStatusDto.getMaxAmount())));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isLessThan(decisionParam.getLoanPrincipalAmount(), productStatusDto.getMinAmount())));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() < productStatusDto.getMinInstallmentCount()));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() > productStatusDto.getMaxInstallmentCount()));
        assertTrue(BigDecimalUtils.areEqual(BigDecimalUtils.min(plans.get(plans.size() - 1).getToAmount(), productStatusDto.getMaxAmount()), decisionParams.get(decisionParams.size() - 1).getLoanPrincipalAmount()));
        assertTrue(BigDecimalUtils.areEqual(BigDecimalUtils.max(plans.get(0).getFromAmount(), productStatusDto.getMinAmount()), decisionParams.get(0).getLoanPrincipalAmount()));
    }

    @Test
    void givenPlanDeterminerWithCommaSeperatedAndTypeIsDivider_whenGenerateDecision_thenThrowException() {
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        List<ProductPlan> plans = productMockHandler.mockProductPlans();
        plans.get(1).setInstallmentsValue("1,2,4");
        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(plans);

        var productStatusDto = productMockHandler.mockProductStatusDto();
        productStatusDto.setMinAmount(BigDecimal.valueOf(10_000_000));
        productStatusDto.setMaxAmount(BigDecimal.valueOf(400_000_000));
        productStatusDto.setMinInstallmentCount(1);
        productStatusDto.setMaxInstallmentCount(9);
        assertThrows(LoanGeneralException.class, () -> productPlanService.generateDecisionParams(productStatusDto, Optional.empty(), Optional.empty()));
    }

    @Test
    void givenPlanDeterminerWithBlankAndEmptyValuesCommaSeperatedAndTypeIsFixed_whenGenerateDecision_thenDoNotThrowException() {
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        List<ProductPlan> plans = productMockHandler.mockProductPlans();
        plans.get(0).setInstallmentsValue(",1, ,2,4,,");
        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(plans);

        var productStatusDto = productMockHandler.mockProductStatusDto();
        productStatusDto.setMinAmount(BigDecimal.valueOf(10_000_000));
        productStatusDto.setMaxAmount(BigDecimal.valueOf(400_000_000));
        productStatusDto.setMinInstallmentCount(1);
        productStatusDto.setMaxInstallmentCount(9);
        assertDoesNotThrow(() -> productPlanService.generateDecisionParams(productStatusDto, Optional.empty(), Optional.empty()));
    }

    @ParameterizedTest
    @MethodSource({"mockProductStatus"})
    void givenLimitedProductStatusWithInstallmentCountAndAmountAndDifferentPlanTypes_whenGeneratingDecisionParam_thenReturnListInLimitedValues(ProductStatusDto productStatusDto) {
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);

        List<ProductPlan> plans = productMockHandler.mockProductPlans();
        plans.get(0).setFromInstallment(1);
        plans.get(0).setToInstallment(9);
        plans.get(0).setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        plans.get(0).setInstallmentsValue("5,6,7,8,9");
        plans.get(1).setFromInstallment(1);
        plans.get(1).setToInstallment(9);
        plans.get(1).setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        plans.get(2).setFromInstallment(1);
        plans.get(2).setToInstallment(18);
        plans.get(2).setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        plans.get(2).setInstallmentsValue("9,12,14,18");

        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(plans);

        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(productStatusDto, Optional.empty(), Optional.empty());

        assertNotNull(decisionParams);
        assertFalse(decisionParams.isEmpty());
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isGreaterThan(decisionParam.getLoanPrincipalAmount(), productStatusDto.getMaxAmount())));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isLessThan(decisionParam.getLoanPrincipalAmount(), productStatusDto.getMinAmount())));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() < productStatusDto.getMinInstallmentCount()));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() > productStatusDto.getMaxInstallmentCount()));
        assertTrue(BigDecimalUtils.areEqual(BigDecimalUtils.min(plans.get(plans.size() - 1).getToAmount(), productStatusDto.getMaxAmount()), decisionParams.get(decisionParams.size() - 1).getLoanPrincipalAmount()));
        assertTrue(BigDecimalUtils.areEqual(BigDecimalUtils.max(plans.get(0).getFromAmount(), productStatusDto.getMinAmount()), decisionParams.get(0).getLoanPrincipalAmount()));
    }


    @ParameterizedTest
    @MethodSource({"mockProductStatusDTOs"})
    void givenMultiplePlanAndMinAndMaxFilter_whenGeneratingDecisionParam_thenReturnListInLimitedValues(ProductStatusDto productStatusDto) {
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);
        List<ProductPlan> plans = productMockHandler.mockProductPlans();
        plans.get(0).setFromInstallment(1);
        plans.get(0).setToInstallment(9);
        plans.get(0).setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        plans.get(0).setInstallmentsValue("5,6,7,8,9");
        plans.get(1).setFromInstallment(1);
        plans.get(1).setToInstallment(9);
        plans.get(1).setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        plans.get(2).setFromInstallment(1);
        plans.get(2).setToInstallment(18);
        plans.get(2).setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        plans.get(2).setInstallmentsValue("9,12,14,18");
        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(plans);

        BigDecimal min = BigDecimal.valueOf(20_000_000);
        BigDecimal max = BigDecimal.valueOf(100_000_000);
        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(productStatusDto, Optional.of(min), Optional.of(max));

        BigDecimal theMinimumFromAmountInPlans = plans.stream().map(ProductPlan::getFromAmount).min(BigDecimal::compareTo).get();
        BigDecimal theMaximumToAmountInPlans = plans.stream().map(ProductPlan::getToAmount).max(BigDecimal::compareTo).get();
        BigDecimal theMinimumPrincipalAmount = BigDecimalUtils.max(BigDecimalUtils.max(theMinimumFromAmountInPlans, min), productStatusDto.getMinAmount());
        BigDecimal theMaximumPrincipalAmount = BigDecimalUtils.min(BigDecimalUtils.min(theMaximumToAmountInPlans, max), productStatusDto.getMaxAmount());

        assertNotNull(decisionParams);
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isGreaterThan(decisionParam.getLoanPrincipalAmount(), theMaximumPrincipalAmount)));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isLessThan(decisionParam.getLoanPrincipalAmount(), theMinimumPrincipalAmount)));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() < productStatusDto.getMinInstallmentCount()));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() > productStatusDto.getMaxInstallmentCount()));
        assertTrue(BigDecimalUtils.areEqual(theMaximumPrincipalAmount, decisionParams.get(decisionParams.size() - 1).getLoanPrincipalAmount()));
        assertTrue(BigDecimalUtils.areEqual(theMinimumPrincipalAmount, decisionParams.get(0).getLoanPrincipalAmount()));
    }

    @ParameterizedTest
    @MethodSource({"mockProductStatusDTOs"})
    void givenMultiplePlan_whenAmountsCalculationTypeIsFixedInterval_thenReturnListInLimitedValues(ProductStatusDto productStatusDto) {
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);
        List<ProductPlan> plans = productMockHandler.mockProductPlans();
        plans.get(0).setFromInstallment(1);
        plans.get(0).setToInstallment(9);
        plans.get(0).setAmountsCalculationType(ProductPlan.AmountsCalculationType.FIXED_INTERVAL);
        plans.get(0).setAmountsValue(new BigDecimal(10_000_000));
        plans.get(0).setInstallmentsValue("5,6,7,8,9");
        plans.get(1).setFromInstallment(1);
        plans.get(1).setToInstallment(9);
        plans.get(1).setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        plans.get(2).setFromInstallment(1);
        plans.get(2).setToInstallment(18);
        plans.get(2).setAmountsCalculationType(ProductPlan.AmountsCalculationType.FIXED_INTERVAL);
        plans.get(2).setAmountsValue(new BigDecimal(70_000_000));
        plans.get(2).setInstallmentsValue("9,12,14,18");
        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(plans);

        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(productStatusDto, Optional.empty(), Optional.empty());

        BigDecimal theMinimumFromAmountInPlans = plans.stream().map(ProductPlan::getFromAmount).min(BigDecimal::compareTo).get();
        BigDecimal theMaximumToAmountInPlans = plans.stream().map(ProductPlan::getToAmount).max(BigDecimal::compareTo).get();
        BigDecimal theMinimumPrincipalAmount = BigDecimalUtils.max(theMinimumFromAmountInPlans, productStatusDto.getMinAmount());
        BigDecimal theMaximumPrincipalAmount = BigDecimalUtils.min(theMaximumToAmountInPlans, productStatusDto.getMaxAmount());

        assertNotNull(decisionParams);
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isGreaterThan(decisionParam.getLoanPrincipalAmount(), theMaximumPrincipalAmount)));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isLessThan(decisionParam.getLoanPrincipalAmount(), theMinimumPrincipalAmount)));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() < productStatusDto.getMinInstallmentCount()));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() > productStatusDto.getMaxInstallmentCount()));
        assertTrue(BigDecimalUtils.areEqual(theMaximumPrincipalAmount, decisionParams.get(decisionParams.size() - 1).getLoanPrincipalAmount()));
        assertTrue(BigDecimalUtils.areEqual(theMinimumPrincipalAmount, decisionParams.get(0).getLoanPrincipalAmount()));
    }

    @ParameterizedTest
    @MethodSource({"mockProductStatusDTOs"})
    void givenMultiplePlan_whenAmountsCalculationTypeIsFixedIntervalAndProductStatusAmountIsLessThanPlanRange_thenReturnListInLimitedValues(ProductStatusDto productStatusDto) {
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);
        productStatusDto.setMinAmount(BigDecimal.valueOf(12_000_000));
        productStatusDto.setMaxAmount(BigDecimal.valueOf(19_000_000));
        List<ProductPlan> plans = productMockHandler.mockProductPlans();
        plans.get(0).setFromInstallment(1);
        plans.get(0).setToInstallment(9);
        plans.get(0).setAmountsCalculationType(ProductPlan.AmountsCalculationType.FIXED_INTERVAL);
        plans.get(0).setAmountsValue(new BigDecimal(10000000));
        plans.get(0).setInstallmentsValue("5,6,7,8,9");
        plans.get(1).setFromInstallment(1);
        plans.get(1).setToInstallment(9);
        plans.get(1).setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        plans.get(2).setFromInstallment(1);
        plans.get(2).setToInstallment(18);
        plans.get(2).setAmountsCalculationType(ProductPlan.AmountsCalculationType.FIXED_INTERVAL);
        plans.get(2).setAmountsValue(new BigDecimal(70000000));
        plans.get(2).setInstallmentsValue("9,12,14,18");
        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(plans);

        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(productStatusDto, Optional.empty(), Optional.empty());

        BigDecimal theMinimumFromAmountInPlans = plans.stream().map(ProductPlan::getFromAmount).min(BigDecimal::compareTo).get();
        BigDecimal theMaximumToAmountInPlans = plans.stream().map(ProductPlan::getToAmount).max(BigDecimal::compareTo).get();
        BigDecimal theMinimumPrincipalAmount = BigDecimalUtils.max(theMinimumFromAmountInPlans, productStatusDto.getMinAmount());
        BigDecimal theMaximumPrincipalAmount = BigDecimalUtils.min(theMaximumToAmountInPlans, productStatusDto.getMaxAmount());

        assertNotNull(decisionParams);
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isGreaterThan(decisionParam.getLoanPrincipalAmount(), theMaximumPrincipalAmount)));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isLessThan(decisionParam.getLoanPrincipalAmount(), theMinimumPrincipalAmount)));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() < productStatusDto.getMinInstallmentCount()));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() > productStatusDto.getMaxInstallmentCount()));
        assertTrue(BigDecimalUtils.areEqual(theMaximumPrincipalAmount, decisionParams.get(decisionParams.size() - 1).getLoanPrincipalAmount()));
        assertTrue(BigDecimalUtils.areEqual(theMinimumPrincipalAmount, decisionParams.get(0).getLoanPrincipalAmount()));
    }

    @ParameterizedTest
    @MethodSource({"mockProductStatusDTOs"})
    void givenMultiplePlan_whenAmountsCalculationTypeIsFixedIntervalWithMinAndMax_thenReturnListInLimitedValues(ProductStatusDto productStatusDto) {
        when(systemConfig.getWhatIfMaxModes()).thenReturn(300);
        List<ProductPlan> plans = productMockHandler.mockProductPlans();
        plans.get(0).setFromInstallment(1);
        plans.get(0).setToInstallment(9);
        plans.get(0).setAmountsCalculationType(ProductPlan.AmountsCalculationType.FIXED_INTERVAL);
        plans.get(0).setAmountsValue(new BigDecimal(10000000));
        plans.get(0).setInstallmentsValue("5,6,7,8,9");
        plans.get(1).setFromInstallment(1);
        plans.get(1).setToInstallment(9);
        plans.get(1).setAmountsCalculationType(ProductPlan.AmountsCalculationType.FIXED_INTERVAL);
        plans.get(1).setAmountsValue(new BigDecimal(17000000));
        plans.get(2).setFromInstallment(1);
        plans.get(2).setToInstallment(18);
        plans.get(2).setAmountsCalculationType(ProductPlan.AmountsCalculationType.FIXED_INTERVAL);
        plans.get(2).setAmountsValue(new BigDecimal(70000000));
        plans.get(2).setInstallmentsValue("9,12,14,18");
        when(repository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), eq(true)))
                .thenReturn(plans);

        BigDecimal min = BigDecimal.valueOf(20_000_000);
        BigDecimal max = BigDecimal.valueOf(100_000_000);
        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(productStatusDto, Optional.of(min), Optional.of(max));

        BigDecimal theMinimumFromAmountInPlans = plans.stream().map(ProductPlan::getFromAmount).min(BigDecimal::compareTo).get();
        BigDecimal theMaximumToAmountInPlans = plans.stream().map(ProductPlan::getToAmount).max(BigDecimal::compareTo).get();
        BigDecimal theMinimumPrincipalAmount = BigDecimalUtils.max(BigDecimalUtils.max(theMinimumFromAmountInPlans, min), productStatusDto.getMinAmount());
        BigDecimal theMaximumPrincipalAmount = BigDecimalUtils.min(BigDecimalUtils.min(theMaximumToAmountInPlans, max), productStatusDto.getMaxAmount());

        assertNotNull(decisionParams);
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isGreaterThan(decisionParam.getLoanPrincipalAmount(), theMaximumPrincipalAmount)));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> BigDecimalUtils.isLessThan(decisionParam.getLoanPrincipalAmount(), theMinimumPrincipalAmount)));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() < productStatusDto.getMinInstallmentCount()));
        assertTrue(decisionParams.stream().noneMatch(decisionParam -> decisionParam.getLoanTerm() > productStatusDto.getMaxInstallmentCount()));
        assertTrue(BigDecimalUtils.areEqual(theMaximumPrincipalAmount, decisionParams.get(decisionParams.size() - 1).getLoanPrincipalAmount()));
        assertTrue(BigDecimalUtils.areEqual(theMinimumPrincipalAmount, decisionParams.get(0).getLoanPrincipalAmount()));
    }

}