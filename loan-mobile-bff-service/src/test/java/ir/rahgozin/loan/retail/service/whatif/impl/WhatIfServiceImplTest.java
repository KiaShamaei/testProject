package ir.rahgozin.loan.retail.service.whatif.impl;

import com.google.protobuf.ByteString;
import io.minio.MinioClient;
import io.minio.errors.*;
import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.config.SystemConfig;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.adapter.condition.impl.BannerAdapter;
import ir.rahgozin.loan.retail.adapter.loanapplication.impl.LoanApplicationAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loanapplication.mapper.LoanApplicationMapperImpl;
import ir.rahgozin.loan.retail.adapter.loanbanner.impl.LoanBannerAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loanbanner.mapper.LoanBannerMapperImpl;
import ir.rahgozin.loan.retail.adapter.loanguarantee.impl.LoanGuaranteeAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loanproduct.impl.LoanProductAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loanproduct.mapper.LoanProductMapperImpl;
import ir.rahgozin.loan.retail.adapter.loansummary.impl.LoanSummaryAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loansummary.mapper.LoanSummaryMapperImpl;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.client.account.AccountFeignHandler;
import ir.rahgozin.loan.retail.client.config.ConfigFeignHandler;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanEstablishmentFeignHandler;
import ir.rahgozin.loan.retail.client.loanonboarding.ProductOnboardingFeignHandler;
import ir.rahgozin.loan.retail.client.loanorigination.LoanOriginationFeignHandler;
import ir.rahgozin.loan.retail.client.loanproduct.client.ProductFeign;
import ir.rahgozin.loan.retail.client.loanproduct.model.DecisionParam;
import ir.rahgozin.loan.retail.client.loanproduct.model.ProductBulkDecisionMakerResponse;
import ir.rahgozin.loan.retail.infrastructure.utils.*;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.enumuration.HintTypeEnum;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapperImpl;
import ir.rahgozin.loan.retail.repository.calculator.ProductPlanRepository;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.repository.hint.HintProfileRepository;
import ir.rahgozin.loan.retail.repository.hint.HintRepository;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.service.app.impl.AppManagementServiceImpl;
import ir.rahgozin.loan.retail.service.banner.BannerService;
import ir.rahgozin.loan.retail.service.banneralert.BannerAlertService;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.hint.impl.HintProfileServiceImpl;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapper;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.loanapplication.impl.LoanApplicationValidationServiceImpl;
import ir.rahgozin.loan.retail.service.loansummary.impl.LoanSummaryServiceImpl;
import ir.rahgozin.loan.retail.service.loansummary.mapper.LoanSummaryServiceMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.service.product.ProductStatusService;
import ir.rahgozin.loan.retail.service.productgraylist.ProductGrayListManagementService;
import ir.rahgozin.loan.retail.service.productgraylist.ProductGrayListService;
import ir.rahgozin.loan.retail.service.productplan.ProductPlanService;
import ir.rahgozin.loan.retail.service.productplan.impl.ProductPlanServiceImpl;
import ir.rahgozin.loan.retail.service.productplan.mapper.ProductPlanServiceMapperImpl;
import ir.rahgozin.loan.retail.service.section.SectionService;
import ir.rahgozin.loan.retail.service.sectioninquiry.impl.SectionInquiryServiceImpl;
import ir.rahgozin.loan.retail.service.whatif.WhatIfService;
import ir.rahgozin.loan.retail.service.whatif.mapper.WhatIfServiceMapperImpl;
import ir.rahgozin.loan.retail.utils.mockhandler.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.base.Amount;
import solutions.saman.base.AmountRange;
import solutions.saman.base.RequestContext;
import solutions.saman.bluebank.LoanApplicationInitiateQuery;
import solutions.saman.bluebank.services.LoanInitiateApplicationRequest;

import java.io.IOException;
import java.math.BigDecimal;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        SectionInquiryServiceImpl.class,
        SectionMockHandler.class,
        ProductMockHandler.class,
        LoanApplicationMockHandler.class,
        LoanApplicationValidationServiceImpl.class,
        LoanApplicationAdapterImpl.class,
        GetConfigDtoMockHandler.class,
        LoanApplicationMapperImpl.class,
        ProtoMapperUtilImpl.class,
        ProtoMathUtil.class,
        StringMapperUtilImpl.class,
        ImageAssetFactoryMockHandler.class,
        LoanProductAdapterImpl.class,
        ProductPlanServiceImpl.class,
        PlaceHolderUtil.class,
        LoanProductMapperImpl.class,
        BFFConfigurationMockHandler.class,
        WhatIfServiceMapperImpl.class,
        WhatIfServiceImpl.class,
        HintProfileServiceImpl.class,
        LoanBannerAdapterImpl.class,
        ProductBulkFeignMockHandler.class,
        ProductMockHandler.class,
        BannerAdapter.class,
        LoanSummaryAdapterImpl.class,
        ImageAssetFactoryMockHandler.class,
        LoanSummaryServiceImpl.class,
        LoanBannerMapperImpl.class,
        BannerMockHandler.class,
        LoanSummaryMapperImpl.class,
        AppManagementServiceImpl.class,
        HintMockHandler.class,
        ProductPlanServiceMapperImpl.class,
        LoanSummaryServiceMapperImpl.class,
        HintMapperImpl.class,
        GuarantorMapperImpl.class,
        LoanGuaranteeAdapterImpl.class})
class WhatIfServiceImplTest extends BaseUnitTest {
    @Autowired
    WhatIfService whatIfService;
    @Autowired
    ProductBulkFeignMockHandler productBulkFeignMockHandler;
    @Autowired
    ProductPlanService productPlanService;
    @Autowired
    BFFConfigurationMockHandler bffConfigurationMockHandler;
    @Autowired
    ProductMockHandler productMockHandler;
    @Autowired
    ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    HintMockHandler hintMockHandler;
    @Autowired
    HintMapper hintMapper;
    @MockBean
    LoanOriginationFeignHandler loanOriginationFeignHandler;
    @MockBean
    ProductOnboardingFeignHandler productOnboardingFeignHandler;
    @MockBean
    SectionService sectionService;
    @MockBean
    ProductFeign productFeign;
    @MockBean
    BannerService bannerService;
    @MockBean
    ProductService productService;
    @MockBean
    ProductPlanRepository productPlanRepository;
    @MockBean
    AccountFeignHandler accountFeignHandler;
    @MockBean
    LoanEstablishmentFeignHandler loanEstablishmentFeignHandler;
    @MockBean
    ConfigFeignHandler configFeignHandler;
    @MockBean
    BFFConfigurationService bffConfigurationService;
    @MockBean
    ImageAssetFactory imageAssetFactory;
    @MockBean
    GlobalAppInfo globalAppInfo;
    @MockBean
    BannerAlertService bannerAlertService;
    @MockBean
    ProductGrayListService productGrayListService;
    @MockBean
    BffSystemConfig bffSystemConfig;
    @MockBean
    HintProfileRepository hintProfileRepository;
    @MockBean
    ProductGrayListManagementService productGrayListManagementService;
    @MockBean
    ProductStatusService productStatusService;
    @MockBean
    HintRepository hintRepository;
    @MockBean
    MinioClient minioClient;
    @MockBean
    SystemConfig systemConfig;

    MockedStatic<SecurityUtils> securityUtilsMockedStatic;

    @BeforeEach
    void setUp() throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        MockitoAnnotations.openMocks(this);
        securityUtilsMockedStatic = Mockito.mockStatic(SecurityUtils.class);
        when(SecurityUtils.getCif())
                .thenReturn("10003333");
        when(productService.getVisibleBannerProductCodes())
                .thenReturn(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListTrue());
        when(bffSystemConfig.getWhatIfMaxModes())
                .thenReturn(500);
        when(imageAssetFactory.createImagePath(anyString(), anyString()))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(globalAppInfo.getProductCardBaseImagePath())
                .thenReturn("product_base_image");
        when(globalAppInfo.getGrayListProductImagePath())
                .thenReturn("product_base_image");
        when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("product_base_image");
        when(productPlanRepository.findAllByIdInAndEnabledOrderByFromAmount(anyList(), anyBoolean()))
                .thenReturn(Collections.emptyList());
        when(bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.DEFAULT_PRODUCT_PLAN_IDS))
                .thenReturn(bffConfigurationMockHandler.mockGeneralConfig(BFFConfigurationEnum.DEFAULT_PRODUCT_PLAN_IDS, null));
        when(productGrayListManagementService.isGrayList(any(), any(), anyString()))
                .thenReturn(true);
        when(productStatusService.isWhiteList(any(ProductStatusDto.class)))
                .thenReturn(false);
        SystemConfig.MinIOConfig minioConfig = mock(SystemConfig.MinIOConfig.class);
        when(minioConfig.getDownloadExpiration()).thenReturn(36000);
        when(systemConfig.getMinioConfig()).thenReturn(minioConfig);
        when(minioClient.getPresignedObjectUrl(any()))
                .thenReturn("http://localhost:9000/TERMS_CONDITION_TEMPLATE_BUCKET_NAME/product_12345?token=exampleToken");


    }

    @Test
    void givenLoanInitiateApplicationRequest_whenDecisionParamsAreGeneratedBasedOnProductStatus_thenVerifyTheWhatIfResponsePrincipalAmountsAndTheirCases() {
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), anyList()))
                .thenReturn(productStatusDtos);
        when(productPlanRepository.findAllByIdInAndEnabledOrderByFromAmount(anyList(), anyBoolean()))
                .thenReturn(List.of(productMockHandler.mockProductPlan(productStatusDtos.get(0))));
        List<Hint> hints = hintMockHandler.mockHintList();
        when(productService.getProductHints(anyString()))
                .thenReturn(hints);
        when(productService.getByCode(anyString()))
                .thenReturn(productMockHandler.mockProductForCondition(ConditionTemplate.State.GRAY_LIST_FIRST_STEP, false));
        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(productStatusDtos.get(0), Optional.empty(), Optional.empty());

        Map<BigDecimal, List<DecisionParam>> decisionResultmap = decisionParams.stream().collect(Collectors.groupingBy(DecisionParam::getLoanPrincipalAmount));

        ProductBulkDecisionMakerResponse bulkDecisionMakerResponse = productBulkFeignMockHandler.mockBulkGetDecision(decisionParams);

        when(productFeign.getBulkDecision(any()))
                .thenReturn(bulkDecisionMakerResponse);

        var request = LoanInitiateApplicationRequest.newBuilder()
                .setContext(RequestContext.newBuilder().setRequestId(ByteString.copyFromUtf8(UUID.randomUUID().toString())).build())
                .setLoanProductId("10")
                .build();

        var whatIfResponse = whatIfService.whatIf(request);
        int termsBetweenAmounts = productStatusDtos.get(0).getMaxInstallmentCount() - productStatusDtos.get(0).getMinInstallmentCount();

        assertEquals(productStatusDtos.get(0).getMaxInstallmentCount(), whatIfResponse.getLoanApplication().getProduct().getMaximumInstallments());
        assertEquals(productStatusDtos.get(0).getMaxAmount().toString(), whatIfResponse.getLoanApplication().getProduct().getMaximumAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get(0).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getPrincipalAmount().getValue().getRawValue());

        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1)).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(1).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 2).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(2).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 3).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(3).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 4).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(4).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 5).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(5).getPrincipalAmount().getValue().getRawValue());

        assertEquals(productStatusDtos.get(0).getInterestRate().toString(), String.valueOf(whatIfResponse.getLoanApplication().getProduct().getInterestRate().getRawValue()));
        assertEquals(productStatusDtos.get(0).getInterestRate().toString(), String.valueOf(whatIfResponse.getLoanApplication().getProduct().getInterestRate().getRawValue()));

        String principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(1).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(1).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(2).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(2).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(3).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(3).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(4).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(4).getCasesCount());

        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_PRODUCT_MULTIPLE_REPAYMENT), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getInstallmentRepayments(0).getTitle());

        Hint descriptionHint = hints.stream().filter(hint -> hint.getType().equals(HintTypeEnum.PRODUCT_DESC_V2) && Hint.State.GRAY_LIST.equals(hint.getState())).findFirst().get();

        BigDecimal outstandingAmount = new BigDecimal(whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getOutstandingAmount().getValue().getRawValue());
        BigDecimal feeAmount = new BigDecimal(whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getFeeAmount().getValue().getRawValue());
        BigDecimal totalRepaymentAmount = new BigDecimal(whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getTotalRepaymentAmount().getValue().getRawValue());
        assertEquals(totalRepaymentAmount, feeAmount.add(outstandingAmount));

        assertNotEquals(Amount.getDefaultInstance(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getOutstandingAmount());
    }

    @Test
    void givenLoanInitiateApplicationRequest_whenDecisionParamsAreGeneratedBasedOnAnotherProductStatus_thenVerifyTheWhatIfResponsePrincipalAmountsAndTheirCases() {
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoList();
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), anyList()))
                .thenReturn(productStatusDtos);
        when(productPlanRepository.findAllByIdInAndEnabledOrderByFromAmount(anyList(), anyBoolean()))
                .thenReturn(List.of(productMockHandler.mockProductPlan(productStatusDtos.get(0))));
        List<Hint> hints = hintMockHandler.mockHintList();
        when(productService.getProductHints(anyString()))
                .thenReturn(hints);
        when(productService.getByCode(anyString()))
                .thenReturn(productMockHandler.mockProductForCondition(ConditionTemplate.State.GRAY_LIST_FIRST_STEP, false));
        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(productStatusDtos.get(0), Optional.empty(), Optional.empty());

        Map<BigDecimal, List<DecisionParam>> decisionResultmap = decisionParams.stream().collect(Collectors.groupingBy(DecisionParam::getLoanPrincipalAmount));

        ProductBulkDecisionMakerResponse bulkDecisionMakerResponse = productBulkFeignMockHandler.mockBulkGetDecision(decisionParams);

        when(productFeign.getBulkDecision(any()))
                .thenReturn(bulkDecisionMakerResponse);

        var request = LoanInitiateApplicationRequest.newBuilder()
                .setContext(RequestContext.newBuilder().setRequestId(ByteString.copyFromUtf8(UUID.randomUUID().toString())).build())
                .setLoanProductId("10")
                .build();

        var whatIfResponse = whatIfService.whatIf(request);
        int termsBetweenAmounts = productStatusDtos.get(0).getMaxInstallmentCount() - productStatusDtos.get(0).getMinInstallmentCount();

        assertEquals(productStatusDtos.get(0).getMaxInstallmentCount(), whatIfResponse.getLoanApplication().getProduct().getMaximumInstallments());
        assertEquals(productStatusDtos.get(0).getMaxAmount().toString(), whatIfResponse.getLoanApplication().getProduct().getMaximumAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get(0).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getPrincipalAmount().getValue().getRawValue());

        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1)).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(1).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 2).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(2).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 3).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(3).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 4).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(4).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 5).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(5).getPrincipalAmount().getValue().getRawValue());

        assertEquals(productStatusDtos.get(0).getInterestRate().toString(), String.valueOf(whatIfResponse.getLoanApplication().getProduct().getInterestRate().getRawValue()));
        assertEquals(productStatusDtos.get(0).getInterestRate().toString(), String.valueOf(whatIfResponse.getLoanApplication().getProduct().getInterestRate().getRawValue()));

        String principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(1).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(1).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(2).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(2).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(3).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(3).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(4).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(4).getCasesCount());

        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_PRODUCT_MULTIPLE_REPAYMENT), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getInstallmentRepayments(0).getTitle());

        BigDecimal outstandingAmount = new BigDecimal(whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getOutstandingAmount().getValue().getRawValue());
        BigDecimal feeAmount = new BigDecimal(whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getFeeAmount().getValue().getRawValue());
        BigDecimal totalRepaymentAmount = new BigDecimal(whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getTotalRepaymentAmount().getValue().getRawValue());
        assertEquals(totalRepaymentAmount, feeAmount.add(outstandingAmount));

        assertNotEquals(Amount.getDefaultInstance(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getOutstandingAmount());
    }

    @Test
    void givenLoanInitiateApplicationRequest_whenDecisionParamsAreGeneratedBasedOnAnotherProductStatusAndProductStatusSupportsSingleInstallmentAndStateIsWhiteList_thenVerifyTheWhatIfResponsePrincipalAmountsAndTheirCases() {
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoList();
        productStatusDtos.get(0).setMinInstallmentCount(1);
        when(productOnboardingFeignHandler.getProductStatus(anyString(), anyList()))
                .thenReturn(productStatusDtos);
        when(productPlanRepository.findAllByIdInAndEnabledOrderByFromAmount(anyList(), anyBoolean()))
                .thenReturn(List.of(productMockHandler.mockProductPlan(productStatusDtos.get(0))));
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), anyList()))
                .thenReturn(productStatusDtos);
        when(productService.getByCode(anyString()))
                .thenReturn(productMockHandler.mockProductForCondition(ConditionTemplate.State.GRAY_LIST_FIRST_STEP, false));
        List<Hint> hints = hintMockHandler.mockHintList();
        when(productService.getProductHints(anyString()))
                .thenReturn(hints);
        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(productStatusDtos.get(0), Optional.empty(), Optional.empty());
        when(productGrayListManagementService.isGrayList(any(), any(), anyString()))
                .thenReturn(false);
        when(productStatusService.isWhiteList(any(ProductStatusDto.class)))
                .thenReturn(true);

        Map<BigDecimal, List<DecisionParam>> decisionResultmap = decisionParams.stream().collect(Collectors.groupingBy(DecisionParam::getLoanPrincipalAmount));

        ProductBulkDecisionMakerResponse bulkDecisionMakerResponse = productBulkFeignMockHandler.mockBulkGetDecision(decisionParams);

        when(productFeign.getBulkDecision(any()))
                .thenReturn(bulkDecisionMakerResponse);

        var request = LoanInitiateApplicationRequest.newBuilder()
                .setContext(RequestContext.newBuilder().setRequestId(ByteString.copyFromUtf8(UUID.randomUUID().toString())).build())
                .setLoanProductId("10")
                .build();

        var whatIfResponse = whatIfService.whatIf(request);
        int termsBetweenAmounts = productStatusDtos.get(0).getMaxInstallmentCount() - productStatusDtos.get(0).getMinInstallmentCount();

        assertEquals(productStatusDtos.get(0).getMaxInstallmentCount(), whatIfResponse.getLoanApplication().getProduct().getMaximumInstallments());
        assertEquals(productStatusDtos.get(0).getMaxAmount().toString(), whatIfResponse.getLoanApplication().getProduct().getMaximumAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get(0).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getPrincipalAmount().getValue().getRawValue());

        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1)).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(1).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 2).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(2).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 3).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(3).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 4).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(4).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 5).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(5).getPrincipalAmount().getValue().getRawValue());

        assertEquals(productStatusDtos.get(0).getInterestRate().toString(), String.valueOf(whatIfResponse.getLoanApplication().getProduct().getInterestRate().getRawValue()));
        assertEquals(productStatusDtos.get(0).getInterestRate().toString(), String.valueOf(whatIfResponse.getLoanApplication().getProduct().getInterestRate().getRawValue()));

        String principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(1).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(1).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(2).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(2).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(3).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(3).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(4).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(4).getCasesCount());

        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_PRODUCT_SINGLE_REPAYMENT), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getInstallmentRepayments(0).getTitle());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_PRODUCT_MULTIPLE_REPAYMENT), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(1).getInstallmentRepayments(0).getTitle());
        Hint descriptionHint = hints.stream().filter(hint -> hint.getType().equals(HintTypeEnum.PRODUCT_DESC_V2) && Hint.State.WHITE_LIST.equals(hint.getState())).findFirst().get();

        //for case 0 we have a single repayment, so we don't set outstandingAmount
        BigDecimal installmentAmount = new BigDecimal(whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getInstallmentAmount().getValue().getRawValue());
        BigDecimal feeAmount = new BigDecimal(whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getFeeAmount().getValue().getRawValue());
        BigDecimal totalRepaymentAmount = new BigDecimal(whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getTotalRepaymentAmount().getValue().getRawValue());
        BigDecimal discountAmount = new BigDecimal(whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getDiscountAmount().getValue().getRawValue());
        assertEquals(totalRepaymentAmount.add(discountAmount), feeAmount.add(installmentAmount));

        //in single installment cases we don't initialize outstandingAmount
        assertEquals(Amount.getDefaultInstance(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getOutstandingAmount());
    }

    @Test
    void givenLoanInitiateApplicationRequestWithMinAndMax_whenProductStatusIsGrayListAndMinAndMaxMustBeAppliedOnSinglePlan_thenVerifyTheWhatIfResponsePrincipalAmountsAndTheirCases() {
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForGrayList();
        productStatusDtos.get(0).setMinInstallmentCount(1);
        productStatusDtos.get(0).setGuarantorsCount(2);
        when(productOnboardingFeignHandler.getProductStatus(anyString(), anyList()))
                .thenReturn(productStatusDtos);
        when(productPlanRepository.findAllByIdInAndEnabledOrderByFromAmount(anyList(), anyBoolean()))
                .thenReturn(List.of(productMockHandler.mockProductPlan(productStatusDtos.get(0))));
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), anyList()))
                .thenReturn(productStatusDtos);
        when(productService.getByCode(anyString()))
                .thenReturn(productMockHandler.mockProductForCondition(ConditionTemplate.State.GRAY_LIST_FIRST_STEP, false));
        List<Hint> hints = hintMockHandler.mockHintList();
        when(productService.getProductHints(anyString()))
                .thenReturn(hints);
        BigDecimal min = BigDecimal.valueOf(600_000);
        BigDecimal max = BigDecimal.valueOf(900_000);
        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(productStatusDtos.get(0), Optional.of(min), Optional.of(max));
        when(productGrayListManagementService.isGrayList(any(), any(), anyString()))
                .thenReturn(true);
        when(productStatusService.isWhiteList(any(ProductStatusDto.class)))
                .thenReturn(false);

        Map<BigDecimal, List<DecisionParam>> decisionResultmap = decisionParams.stream().collect(Collectors.groupingBy(DecisionParam::getLoanPrincipalAmount));

        ProductBulkDecisionMakerResponse bulkDecisionMakerResponse = productBulkFeignMockHandler.mockBulkGetDecision(decisionParams);

        when(productFeign.getBulkDecision(any()))
                .thenReturn(bulkDecisionMakerResponse);

        var request = LoanInitiateApplicationRequest.newBuilder()
                .setContext(RequestContext.newBuilder().setRequestId(ByteString.copyFromUtf8(UUID.randomUUID().toString())).build())
                .setLoanApplicationInitiateQuery(LoanApplicationInitiateQuery.newBuilder()
                        .setLoanProductId("10")
                        .setAmountRange(AmountRange.newBuilder().setMinimumDecimalValue(min.toString())
                                .setMaximumDecimalValue(max.toString()).build()))

                .build();

        var whatIfResponse = whatIfService.whatIf(request);
        int termsBetweenAmounts = productStatusDtos.get(0).getMaxInstallmentCount() - productStatusDtos.get(0).getMinInstallmentCount();

        assertEquals(productStatusDtos.get(0).getMaxInstallmentCount(), whatIfResponse.getLoanApplication().getProduct().getMaximumInstallments());
        assertEquals(productStatusDtos.get(0).getMaxAmount().toString(), whatIfResponse.getLoanApplication().getProduct().getMaximumAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get(0).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getPrincipalAmount().getValue().getRawValue());

        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1)).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(1).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 2).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(2).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 3).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(3).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 4).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(4).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 5).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(5).getPrincipalAmount().getValue().getRawValue());

        assertEquals(productStatusDtos.get(0).getInterestRate().toString(), String.valueOf(whatIfResponse.getLoanApplication().getProduct().getInterestRate().getRawValue()));
        assertEquals(productStatusDtos.get(0).getInterestRate().toString(), String.valueOf(whatIfResponse.getLoanApplication().getProduct().getInterestRate().getRawValue()));

        String principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(1).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(1).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(2).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(2).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(3).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(3).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(4).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(4).getCasesCount());

        //for case 0 we have a single repayment, so we don't set outstandingAmount
        BigDecimal installmentAmount = new BigDecimal(whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getInstallmentAmount().getValue().getRawValue());
        BigDecimal feeAmount = new BigDecimal(whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getFeeAmount().getValue().getRawValue());
        BigDecimal totalRepaymentAmount = new BigDecimal(whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getTotalRepaymentAmount().getValue().getRawValue());
        BigDecimal discountAmount = new BigDecimal(whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getDiscountAmount().getValue().getRawValue());
        assertEquals(totalRepaymentAmount.add(discountAmount), feeAmount.add(installmentAmount));
        if (Objects.nonNull(productStatusDtos.get(0).getGuarantorsCount())) {
            assertEquals(productStatusDtos.get(0).getGuarantorsCount(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getRequiredGuarantorsCount());
        }
        assertEquals(totalRepaymentAmount.add(discountAmount), feeAmount.add(installmentAmount));

        //in single installment cases, we don't initialize outstandingAmount
        assertEquals(Amount.getDefaultInstance(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getOutstandingAmount());
    }

    @Test
    void givenLoanInitiateApplicationRequestWithMinAndMax_whenProductStatusIsGrayListAndMinAndMaxAndProductHasPreInitiate_thenDoesThrowException() {
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForGrayList();
        productStatusDtos.get(0).setMinInstallmentCount(1);
        when(productOnboardingFeignHandler.getProductStatus(anyString(), anyList()))
                .thenReturn(productStatusDtos);
        when(productPlanRepository.findAllByIdInAndEnabledOrderByFromAmount(anyList(), anyBoolean()))
                .thenReturn(List.of(productMockHandler.mockProductPlan(productStatusDtos.get(0))));
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), anyList()))
                .thenReturn(productStatusDtos);
        BigDecimal min = BigDecimal.valueOf(600_000);
        BigDecimal max = BigDecimal.valueOf(600_000);
        when(productGrayListManagementService.isGrayList(any(), any(), anyString()))
                .thenReturn(true);
        when(productStatusService.isWhiteList(any(ProductStatusDto.class)))
                .thenReturn(false);
        when(productService.getByCode(anyString()))
                .thenReturn(productMockHandler.mockProductWithPreInitiateState());

        var request = LoanInitiateApplicationRequest.newBuilder()
                .setContext(RequestContext.newBuilder().setRequestId(ByteString.copyFromUtf8(UUID.randomUUID().toString())).build())
                .setLoanApplicationInitiateQuery(LoanApplicationInitiateQuery.newBuilder()
                        .setLoanProductId("10")
                        .setAmountRange(AmountRange.newBuilder().setMinimumDecimalValue(min.toString())
                                .setMaximumDecimalValue(max.toString()).build()))

                .build();

        assertThrows(LoanGeneralException.class, () -> whatIfService.whatIf(request));
    }

    @Test
    void givenLoanInitiateApplicationRequestWithMinAndMax_whenProductStatusIsWhiteListAndMinAndMaxAreNotEqualAndProductHasPreInitiate_thenDoesThrowException() {
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForGrayList();
        productStatusDtos.get(0).setMinInstallmentCount(1);
        when(productOnboardingFeignHandler.getProductStatus(anyString(), anyList()))
                .thenReturn(productStatusDtos);
        when(productPlanRepository.findAllByIdInAndEnabledOrderByFromAmount(anyList(), anyBoolean()))
                .thenReturn(List.of(productMockHandler.mockProductPlan(productStatusDtos.get(0))));
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), anyList()))
                .thenReturn(productStatusDtos);
        BigDecimal min = BigDecimal.valueOf(600_000);
        BigDecimal max = BigDecimal.valueOf(700_000);
        when(productGrayListManagementService.isGrayList(any(), any(), anyString()))
                .thenReturn(false);
        when(productStatusService.isWhiteList(any(ProductStatusDto.class)))
                .thenReturn(true);
        when(productService.getByCode(anyString()))
                .thenReturn(productMockHandler.mockProductWithPreInitiateState());

        var request = LoanInitiateApplicationRequest.newBuilder()
                .setContext(RequestContext.newBuilder().setRequestId(ByteString.copyFromUtf8(UUID.randomUUID().toString())).build())
                .setLoanApplicationInitiateQuery(LoanApplicationInitiateQuery.newBuilder()
                        .setLoanProductId("10")
                        .setAmountRange(AmountRange.newBuilder().setMinimumDecimalValue(min.toString())
                                .setMaximumDecimalValue(max.toString()).build()))

                .build();

        assertThrows(LoanGeneralException.class, () -> whatIfService.whatIf(request));
    }

    @AfterEach
    public void afterEach() {
        securityUtilsMockedStatic.close();
    }
}