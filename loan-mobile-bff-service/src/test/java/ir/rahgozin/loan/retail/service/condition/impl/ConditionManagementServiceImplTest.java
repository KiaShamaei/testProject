package ir.rahgozin.loan.retail.service.condition.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.impl.CreditStateAdapterImpl;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.CreditStateAdapterFactory;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.impl.BlockCreditStateAdapterStrategyImpl;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.impl.CompletedCreditStateAdapterStrategyImpl;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.impl.InProgressCreditStateAdapterStrategyImpl;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.impl.WaitingCreditStateAdapterStrategyImpl;
import ir.rahgozin.loan.retail.adapter.condition.impl.*;
import ir.rahgozin.loan.retail.adapter.creditstate.impl.ProductCreditStateAdapterImpl;
import ir.rahgozin.loan.retail.adapter.creditstate.mapper.ProductCreditStateMapperImpl;
import ir.rahgozin.loan.retail.adapter.loan.impl.LoanAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loan.mapper.LoanMapperImpl;
import ir.rahgozin.loan.retail.adapter.loanapplication.impl.LoanApplicationAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loanapplication.mapper.LoanApplicationMapperImpl;
import ir.rahgozin.loan.retail.adapter.loanbanner.impl.LoanBannerAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loanbanner.mapper.LoanBannerMapperImpl;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.client.account.AccountFeignHandler;
import ir.rahgozin.loan.retail.client.config.ConfigFeignHandler;
import ir.rahgozin.loan.retail.client.config.model.GetConfigDto;
import ir.rahgozin.loan.retail.client.creditengine.CreditEngineFeignHandler;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanEstablishmentFeignHandler;
import ir.rahgozin.loan.retail.client.loanonboarding.ProductOnboardingFeignHandler;
import ir.rahgozin.loan.retail.client.loanorigination.LoanOriginationFeignHandler;
import ir.rahgozin.loan.retail.client.party.PartyFeignHandler;
import ir.rahgozin.loan.retail.client.party.client.PartyClient;
import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO;
import ir.rahgozin.loan.retail.infrastructure.utils.*;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.HintKey;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.model.mapper.ActionButtonMapperImpl;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapperImpl;
import ir.rahgozin.loan.retail.repository.condition.ConditionTemplateSectionRepository;
import ir.rahgozin.loan.retail.repository.condition.TemplateGuaranteeJourneyRepository;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplateSection;
import ir.rahgozin.loan.retail.repository.hint.HintProfileRepository;
import ir.rahgozin.loan.retail.repository.hint.HintRepository;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.service.banneralert.BannerAlertService;
import ir.rahgozin.loan.retail.service.condition.ConditionManagementService;
import ir.rahgozin.loan.retail.service.condition.dto.GetConditionTemplateCommand;
import ir.rahgozin.loan.retail.service.condition.factory.ConditionSectionTypeFactory;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapperImpl;
import ir.rahgozin.loan.retail.service.condition.strategy.ConditionSectionStrategy;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.creditstate.impl.ProductCreditStateManagementServiceImpl;
import ir.rahgozin.loan.retail.service.hint.impl.HintManagementServiceImpl;
import ir.rahgozin.loan.retail.service.hint.impl.HintProfileServiceImpl;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapper;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.loanapplicationinquiry.impl.LoanApplicationInquiryServiceImpl;
import ir.rahgozin.loan.retail.service.loansummary.impl.LoanSummaryServiceImpl;
import ir.rahgozin.loan.retail.service.loansummary.mapper.LoanSummaryServiceMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.service.product.impl.ProductStatusServiceImpl;
import ir.rahgozin.loan.retail.service.productgraylist.ProductGrayListManagementService;
import ir.rahgozin.loan.retail.service.productgraylist.ProductGrayListService;
import ir.rahgozin.loan.retail.service.productgraylist.impl.ProductGrayListManagementServiceImpl;
import ir.rahgozin.loan.retail.utils.mockhandler.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.base.Amount;
import solutions.saman.bluebank.LoanBadgeStatus;
import solutions.saman.bluebank.services.LoanGetConditionTemplateResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
    LoanSummaryServiceImpl.class,
    ConditionManagementServiceImpl.class,
    LoanApplicationInquiryServiceImpl.class,
    ProductMockHandler.class,
    LoanApplicationAdapterImpl.class,
    AccountMockHandler.class,
    BFFConfigurationMockHandler.class,
    ImageAssetFactoryMockHandler.class,
    ProductCreditStateMapperImpl.class,
    ConditionTemplateMapperImpl.class,
    LoanApplicationMockHandler.class,
    ProductCreditStateAdapterImpl.class,
    LoanApplicationMapperImpl.class,
    ConditionTemplateAdapterImpl.class,
    LoanBannerMapperImpl.class,
    LoanAdapterImpl.class,
    ConditionSectionMockHandler.class,
    LoanMapperImpl.class,
    ConditionTemplateSectionServiceImpl.class,
    ProtoMapperUtilImpl.class,
    ImageAssetFactoryMockHandler.class,
    GetConfigDtoMockHandler.class,
    ProductCreditStateManagementServiceImpl.class,
    ProtoMathUtil.class,
    ProductStatusServiceImpl.class,
    LoanSummaryServiceMapperImpl.class,
    HintMapperImpl.class,
    ActionButtonMapperImpl.class,
    ConditionSectionStrategy.class,
    CreditEngineMockHandler.class,
    StringMapperUtilImpl.class,
    ActionComponentAdapter.class,
    MarkdownAdapter.class,
    HintProfileServiceImpl.class,
    PlaceHolderUtil.class,
    ProductCreditStateMapperImpl.class,
    OverviewAdapter.class,
    BannerAdapter.class,
    FooterActionButtonAdapter.class,
    ApplicationProcessAdapter.class,
    CreditStateAdapterImpl.class,
    LoanBannerAdapterImpl.class,
    ProductGrayListMockHandler.class,
    ConditionSectionTypeFactory.class,
    HintMockHandler.class,
    ProductGrayListManagementServiceImpl.class,
    CreditStateAdapterFactory.class,
    BlockCreditStateAdapterStrategyImpl.class,
    WaitingCreditStateAdapterStrategyImpl.class,
    InProgressCreditStateAdapterStrategyImpl.class,
    CompletedCreditStateAdapterStrategyImpl.class,
    HintManagementServiceImpl.class,
    FailureStateAdapter.class,
    GuarantorMapperImpl.class,
    GuarantorComponentAdapter.class,
    HintWrapperAdapter.class,
    ConditionTemplateServiceImpl.class,
    LoanDetailAdapter.class
})
class ConditionManagementServiceImplTest extends BaseUnitTest {
    @Autowired
    ConditionManagementService conditionManagementService;
    @Autowired
    ProductGrayListMockHandler productGrayListMockHandler;
    @Autowired
    ConditionSectionMockHandler conditionSectionMockHandler;
    @Autowired
    ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    LoanApplicationMockHandler loanApplicationMockHandler;
    @Autowired
    ProductMockHandler productMockHandler;
    @Autowired
    CreditEngineMockHandler creditEngineMockHandler;
    @Autowired
    HintMockHandler hintMockHandler;
    @Autowired
    HintMapper hintMapper;
    @MockBean
    AccountFeignHandler accountFeignHandler;
    @MockBean
    LoanEstablishmentFeignHandler loanEstablishmentFeignHandler;
    @MockBean
    CreditEngineFeignHandler creditEngineFeignHandler;
    @MockBean
    ConfigFeignHandler configFeignHandler;
    @MockBean
    ConditionTemplateSectionRepository conditionTemplateSectionRepository;
    @MockBean
    BFFConfigurationService bffConfigurationService;
    @MockBean
    ImageAssetFactory imageAssetFactory;
    @MockBean
    ProductService productService;
    @MockBean
    GlobalAppInfo globalAppInfo;
    @MockBean
    LoanOriginationFeignHandler loanOriginationFeignHandler;
    @MockBean
    BannerAlertService bannerAlertService;
    @MockBean
    ProductGrayListService productGrayListService;
    @MockBean
    ProductOnboardingFeignHandler productOnboardingFeignHandler;
    @MockBean
    HintProfileRepository hintProfileRepository;
    @MockBean
    ProductGrayListManagementService productGrayListManagementService;
    @MockBean
    PartyFeignHandler partyFeignHandler;
    @MockBean
    TemplateGuaranteeJourneyRepository templateGuaranteeJourneyRepository;
    @MockBean
    HintRepository HintRepository;
    @MockBean
    PartyClient partyClient;

    MockedStatic<SecurityUtils> securityUtilsMockedStatic;

    @BeforeEach
    void setUp() {
        securityUtilsMockedStatic = mockStatic(SecurityUtils.class);
        when(SecurityUtils.getCif())
            .thenReturn("10003333");
        when(configFeignHandler.isDigitalSignatureRequired(anyString()))
            .thenReturn(new GetConfigDto<>("DIGITAL_SIGN_REQUIRED", true));
        when(globalAppInfo.getWhiteListProductImagePath())
            .thenReturn("white-list-image-path");
        when(globalAppInfo.getLoanApplicationProcessesImagePath())
            .thenReturn("loan-application-process-image-path");
        when(loanOriginationFeignHandler.getLoanApplicationByReference(anyString()))
            .thenReturn(loanApplicationMockHandler.mockGetLoanApplicationDto().get(0));
        when(productService.getByCode(any()))
            .thenReturn(productMockHandler.mockProductForCondition(ConditionTemplate.State.WAITING_FOR_SIGN, false));
        List<String> grayList = new ArrayList<>();
        grayList.add("100");
        grayList.add("123");
        when(productGrayListService.findAllByCif(anyString()))
            .thenReturn(productGrayListMockHandler.mockProductGrayList(grayList));
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), any(List.class)))
            .thenReturn(productMockHandler.mockProductStatusDtoListForWhiteList());
        when(productOnboardingFeignHandler.getProductStatus(anyString(), any(List.class)))
            .thenReturn(productMockHandler.mockProductStatusDtoListForGrayList());
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
            .thenReturn(conditionSectionMockHandler.getSectionsForWaitingForSign());
        when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
            .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(imageAssetFactory.createAnimatedImagePath(any(String.class), any(String.class)))
            .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(imageAssetFactory.createIconPath(anyString()))
            .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(configFeignHandler.getInquiryCoolDownCuration())
            .thenReturn(new GetConfigDto("COOL_DOWN_DURATION", 14L));
        when(productService.getProductHints(anyString()))
            .thenReturn(hintMockHandler.mockHintList());
        when(productService.getProductHintsByPages(anyString(), anyList()))
            .thenReturn(hintMockHandler.mockHintList());
        when(productService.getProductHintsByHintProfileIdAndPages(anyLong(), anyList()))
            .thenReturn(hintMockHandler.mockHintList());
        when(globalAppInfo.getWhiteListProductImagePath())
            .thenReturn("white-list-path");
        when(globalAppInfo.getGrayListProductImagePath())
            .thenReturn("gray-list-path");
    }

    public CustomerInfoDTO mockCustomer(String cif) {
        CustomerInfoDTO customerInfoDTO = new CustomerInfoDTO();
        customerInfoDTO.setFirstname("firstname");
        CustomerInfoDTO.Type gender = new CustomerInfoDTO.Type();
        gender.setName("man");
        gender.setActive(true);
        gender.setId("33");
        gender.setMandatory(false);
        customerInfoDTO.setGender(gender);
        customerInfoDTO.setStaff(false);
        customerInfoDTO.setDisplayName("firstname lastname");
        customerInfoDTO.setExternalId("");
        customerInfoDTO.setActive(false);
        customerInfoDTO.setMobileNo("09120000000");
        customerInfoDTO.setLegalForm(new CustomerInfoDTO.LegalForm());
        customerInfoDTO.setSubStatus(new CustomerInfoDTO.ClientClassification());
        customerInfoDTO.setLastname("lastname");
        customerInfoDTO.setMinor(false);
        customerInfoDTO.setAccountNo(cif);
        return customerInfoDTO;
    }

    public static Stream<Arguments> mockUserBlockCreditStatesMethodSource() {
        return CreditEngineMockHandler.mockUserBlockCreditStates().stream().map(Arguments::of);
    }

    public static Stream<Arguments> mockLoanBlockCreditStatesMethodSource() {
        return CreditEngineMockHandler.mockLoanBlockCreditStates().stream().map(Arguments::of);
    }

    @Test
    void givenGetConditionTemplateCommand_whenLoanApplicationStateIsRejected_thenFooterHasTwoActionButtons() {
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
            .thenReturn(conditionSectionMockHandler.getSectionsForRejectedState());
        Product product = productMockHandler.mockProductForCondition(ConditionTemplate.State.WAITING_FOR_SIGN, false);
        product.setCancelable(false);
        when(productService.getByCode(any()))
            .thenReturn(product);
        GetConditionTemplateCommand request = new GetConditionTemplateCommand();
        request.setRequestId(UUID.randomUUID().toString());
        request.setProductCode("123");
        request.setLoanApplicationReference("100");
        request.setConditionSectionChildId("");
        LoanGetConditionTemplateResponse conditionTemplate = conditionManagementService.getConditionTemplate(request);

        assertFalse(conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().isEmpty());
        assertEquals(2, conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().size());
        assertEquals("Test Title 1", conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(0).getTitle());
        assertEquals("Test Absolute Address 1", conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(0).getActionUri().getAbsoluteString());
        assertEquals("Test Title 2", conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(1).getTitle());
        assertEquals("Test Absolute Address 2", conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(1).getActionUri().getAbsoluteString());
        assertTrue(conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(1).getDisabled());
    }

    @Test
    void givenGetConditionTemplateCommand_whenLoanApplicationStateIsWaitingForSign_thenResponseHasTwoSections() {
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
            .thenReturn(conditionSectionMockHandler.getSectionsForWaitingForSign());
        GetConditionTemplateCommand request = new GetConditionTemplateCommand();
        request.setRequestId(UUID.randomUUID().toString());
        request.setProductCode("123");
        request.setLoanApplicationReference("100");
        request.setConditionSectionChildId("");
        LoanGetConditionTemplateResponse conditionTemplate = conditionManagementService.getConditionTemplate(request);

        assertFalse(conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().isEmpty());
        assertEquals(1, conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().size());
        assertEquals(2, conditionTemplate.getLoanConditionTemplate().getSectionsCount());
        assertEquals("Test Explanation", conditionTemplate.getLoanConditionTemplate().getSections(0).getApplicationProcess().getExplanation());
        String firstStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(0).getTitle();
        assertEquals("Test Title 1", firstStepTitle);
        String secondStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(1).getTitle();
        assertEquals("Test Title 2", secondStepTitle);
        String thirdStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(2).getTitle();
        assertEquals("Test Title 3", thirdStepTitle);
        String fourthStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(3).getTitle();
        assertEquals("Test Title 4", fourthStepTitle);
        String fifthStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(4).getTitle();
        assertEquals("Test Title 5", fifthStepTitle);

    }

    @Test
    void givenGetConditionTemplateCommand_whenLoanApplicationStateIsWaitingForInquiry_thenResponseHasTwoSections() {
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
            .thenReturn(conditionSectionMockHandler.getSectionsForWaitingForInquiry());
        GetConditionTemplateCommand request = new GetConditionTemplateCommand();
        request.setRequestId(UUID.randomUUID().toString());
        request.setProductCode("123");
        request.setLoanApplicationReference("100");
        request.setConditionSectionChildId("");
        LoanGetConditionTemplateResponse conditionTemplate = conditionManagementService.getConditionTemplate(request);

        assertFalse(conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().isEmpty());
        assertEquals(2, conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().size());
        assertEquals(2, conditionTemplate.getLoanConditionTemplate().getSectionsCount());
        assertEquals("Test Explanation", conditionTemplate.getLoanConditionTemplate().getSections(0).getApplicationProcess().getExplanation());
        String firstStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(0).getTitle();
        assertEquals("Test Title 1", firstStepTitle);
        String secondStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(1).getTitle();
        assertEquals("Test Title 2", secondStepTitle);
        String thirdStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(2).getTitle();
        assertEquals("Test Title 3", thirdStepTitle);
        String fourthStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(3).getTitle();
        assertEquals("Test Title 4", fourthStepTitle);
        String fifthStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(4).getTitle();
        assertEquals("Test Title 5", fifthStepTitle);
    }

    @Test
    void givenGetConditionTemplateCommand_whenLoanApplicationStateIsWaitingForEstablished_thenResponseHasTwoSections() {
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
            .thenReturn(conditionSectionMockHandler.getSectionsForWaitingForEstablished());
        GetConditionTemplateCommand request = new GetConditionTemplateCommand();
        request.setRequestId(UUID.randomUUID().toString());
        request.setProductCode("123");
        request.setLoanApplicationReference("100");
        request.setConditionSectionChildId("");
        LoanGetConditionTemplateResponse conditionTemplate = conditionManagementService.getConditionTemplate(request);

        assertFalse(conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().isEmpty());
        assertEquals(2, conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().size());
        assertEquals(2, conditionTemplate.getLoanConditionTemplate().getSectionsCount());
        assertEquals("Test Explanation", conditionTemplate.getLoanConditionTemplate().getSections(0).getApplicationProcess().getExplanation());
    }

    @Test
    void givenGetConditionTemplateCommand_whenLoanApplicationStateIsGrayListAndTypeIsButtonSheet_thenResponseHasTwoSections() {
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
            .thenReturn(conditionSectionMockHandler.getSectionsForGrayListButtonSheet());
        GetConditionTemplateCommand request = new GetConditionTemplateCommand();
        request.setRequestId(UUID.randomUUID().toString());
        request.setProductCode("123");
        request.setLoanApplicationReference("100");
        request.setConditionSectionChildId("");
        LoanGetConditionTemplateResponse conditionTemplate = conditionManagementService.getConditionTemplate(request);

        assertFalse(conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().isEmpty());
        assertEquals(1, conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().size());
        assertEquals(1, conditionTemplate.getLoanConditionTemplate().getSectionsCount());
        assertEquals("Test Title", conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(0).getTitle());
    }

    @Test
    void givenGetConditionTemplateCommand_whenLoanApplicationStateIsGrayListAndTypeIsMain_thenVerifyResponse() {
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
            .thenReturn(conditionSectionMockHandler.getSectionsForGrayListMain());
        GetConditionTemplateCommand request = new GetConditionTemplateCommand();
        request.setRequestId(UUID.randomUUID().toString());
        request.setProductCode("123");
        request.setLoanApplicationReference("100");
        request.setConditionSectionChildId("");
        LoanGetConditionTemplateResponse conditionTemplate = conditionManagementService.getConditionTemplate(request);

        assertTrue(conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().isEmpty());
        assertEquals(4, conditionTemplate.getLoanConditionTemplate().getSectionsCount());
        assertEquals("Test Text", conditionTemplate.getLoanConditionTemplate().getSections(0).getMarkDown().getMarkdownText());
        assertEquals("Test Description", conditionTemplate.getLoanConditionTemplate().getSections(1).getActionComponent().getDescription());
    }

    @Test
    void givenGetConditionTemplateCommand_whenLoanApplicationStateIsWhiteList_thenVerifyResponse() {
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
            .thenReturn(conditionSectionMockHandler.getSectionsForWhiteList());
        GetConditionTemplateCommand request = new GetConditionTemplateCommand();
        request.setRequestId(UUID.randomUUID().toString());
        request.setProductCode("123");
        request.setLoanApplicationReference("100");
        request.setConditionSectionChildId("");
        LoanGetConditionTemplateResponse conditionTemplate = conditionManagementService.getConditionTemplate(request);
        String actionTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getActionComponent().getAction().getTitle();
        assertEquals("Test Title", actionTitle);
        String title = conditionTemplate.getLoanConditionTemplate().getSections(2).getActionComponent().getTitle();
        assertEquals("Test Title", title);
        String thirdActionTitle = conditionTemplate.getLoanConditionTemplate().getSections(3).getActionComponent().getAction().getTitle();
        assertEquals("Test Title", thirdActionTitle);
        String firstStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(4).getStateOverview().getSteps(0).getTitle();
        assertEquals("Test Title 1", firstStepTitle);
        String secondStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(4).getStateOverview().getSteps(1).getTitle();
        assertEquals("Test Title 2", secondStepTitle);
        String thirdStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(4).getStateOverview().getSteps(2).getTitle();
        assertEquals("Test Title 3", thirdStepTitle);
        String fourthStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(4).getStateOverview().getSteps(3).getTitle();
        assertEquals("Test Title 4", fourthStepTitle);
        String fifthStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(4).getStateOverview().getSteps(4).getTitle();
        assertEquals("Test Title 5", fifthStepTitle);
        assertTrue(conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().isEmpty());
        assertEquals(5, conditionTemplate.getLoanConditionTemplate().getSectionsCount());
    }

    @Test
    void givenGetConditionTemplateCommand_whenLoanApplicationStateIsInquiryExpired_thenVerifyResponse() {
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
            .thenReturn(conditionSectionMockHandler.getSectionsForInquiryExpired());
        GetConditionTemplateCommand request = new GetConditionTemplateCommand();
        request.setRequestId(UUID.randomUUID().toString());
        request.setProductCode("123");
        request.setLoanApplicationReference("100");
        request.setConditionSectionChildId("");
        LoanGetConditionTemplateResponse conditionTemplate = conditionManagementService.getConditionTemplate(request);

        assertFalse(conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().isEmpty());
        assertEquals(2, conditionTemplate.getLoanConditionTemplate().getSectionsCount());
        assertEquals(2, conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsCount());
        assertEquals("Test Title 1", conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(0).getTitle());
        assertEquals("Test Absolute Address 1", conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(0).getActionUri().getAbsoluteString());
        assertEquals("Test Title 2", conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(1).getTitle());
        assertEquals("Test Absolute Address 2", conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(1).getActionUri().getAbsoluteString());
    }

    @Test
    void givenGetConditionTemplateCommand_whenLoanApplicationStateIsWhiteListFirstStep_thenVerifyResponse() {
        when(productGrayListManagementService.isGrayList(any(Product.class), any(ProductStatusDto.class), anyString()))
            .thenReturn(false);
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
            .thenReturn(conditionSectionMockHandler.getSectionsForWhiteListFirstStep());
        CreditEngineResponseDto creditEngineResponseDto = creditEngineMockHandler.mockCompletedCreditStates(0).get(0);
        when(creditEngineFeignHandler.getConditionCreditState(anyString(), anyString()))
            .thenReturn(creditEngineResponseDto);
        when(productService.getByCode(any()))
            .thenReturn(productMockHandler.mockProductForCondition(ConditionTemplate.State.WHITE_LIST_FIRST_STEP, false));
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), any(List.class)))
            .thenReturn(productStatusDtos);
        GetConditionTemplateCommand request = new GetConditionTemplateCommand();
        request.setRequestId(UUID.randomUUID().toString());
        request.setProductCode("123");
        request.setLoanApplicationReference("");
        request.setConditionSectionChildId("");

        LoanGetConditionTemplateResponse conditionTemplate = conditionManagementService.getConditionTemplate(request);

        HintKey hintKey = hintMapper.mapToHintType(creditEngineResponseDto.getState());
        Hint hint = hintMockHandler.mockHintList().stream().filter(h -> h.getKey().equals(hintKey)).findFirst().get();
        assertEquals(5, conditionTemplate.getLoanConditionTemplate().getSectionsCount());
        assertEquals(1, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getHintsCount());
        assertEquals(hint.getMessage(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getHints(0).getMessage());
        assertEquals(hint.isHasIcon(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getHints(0).getHasIcon());
        assertEquals(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_ACTIVE), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getBadgeStatus().getText());
        assertEquals(productStatusDtos.get(0).getMaxAmount().toString(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getAvailableAmount().getValue().getRawValue());
        assertEquals(2, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getActionButtonsCount());
        assertEquals(3, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getCreditStateStepsCount());
    }

    @Test
    void givenGetConditionTemplateCommand_whenLoanApplicationStateIsWhiteListNextStep_thenVerifyResponse() {
        when(productGrayListManagementService.isGrayList(any(Product.class), any(ProductStatusDto.class), anyString()))
            .thenReturn(false);
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
            .thenReturn(conditionSectionMockHandler.getSectionsForWhiteListNextStep());
        CreditEngineResponseDto creditEngineResponseDto = creditEngineMockHandler.mockCompletedCreditStates(1).get(0);
        when(creditEngineFeignHandler.getConditionCreditState(anyString(), anyString()))
            .thenReturn(creditEngineResponseDto);
        when(productService.getByCode(any()))
            .thenReturn(productMockHandler.mockProductForCondition(ConditionTemplate.State.WHITE_LIST_NEXT_STEP, false));
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), any(List.class)))
            .thenReturn(productStatusDtos);
        GetConditionTemplateCommand request = new GetConditionTemplateCommand();
        request.setRequestId(UUID.randomUUID().toString());
        request.setProductCode("123");
        request.setLoanApplicationReference("");
        request.setConditionSectionChildId("");

        LoanGetConditionTemplateResponse conditionTemplate = conditionManagementService.getConditionTemplate(request);

        HintKey hintKey = hintMapper.mapToHintType(creditEngineResponseDto.getState());
        Hint hint = hintMockHandler.mockHintList().stream().filter(h -> h.getKey().equals(hintKey)).findFirst().get();
        assertEquals(5, conditionTemplate.getLoanConditionTemplate().getSectionsCount());
        assertEquals(1, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getHintsCount());
        assertEquals(hint.getMessage(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getHints(0).getMessage());
        assertEquals(hint.isHasIcon(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getHints(0).getHasIcon());
        assertEquals(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_ACTIVE), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getBadgeStatus().getText());
        assertEquals(productStatusDtos.get(0).getMaxAmount().toString(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getAvailableAmount().getValue().getRawValue());
        assertEquals(2, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getActionButtonsCount());
        assertEquals(0, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getCreditStateStepsCount());
    }

    @Test
    void givenGetConditionTemplateCommand_whenLoanApplicationStateIsGrayListFirstStep_thenVerifyResponse() {
        when(productGrayListManagementService.isGrayList(any(Product.class), any(ProductStatusDto.class), anyString()))
            .thenReturn(true);
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
            .thenReturn(conditionSectionMockHandler.getSectionsForGrayListFirstStep());
        CreditEngineResponseDto creditEngineResponseDto = creditEngineMockHandler.mockInProgressCreditStates().get(0);
        when(creditEngineFeignHandler.getConditionCreditState(anyString(), anyString()))
            .thenReturn(creditEngineResponseDto);
        when(productService.getProductHints(anyString()))
            .thenReturn(hintMockHandler.mockHintList());
        when(productService.getByCode(any()))
            .thenReturn(productMockHandler.mockProductForCondition(ConditionTemplate.State.GRAY_LIST_FIRST_STEP, false));
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForGrayList();
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), any(List.class)))
            .thenReturn(productStatusDtos);
        GetConditionTemplateCommand request = new GetConditionTemplateCommand();
        request.setRequestId(UUID.randomUUID().toString());
        request.setProductCode("123");
        request.setLoanApplicationReference("");
        request.setConditionSectionChildId("");

        LoanGetConditionTemplateResponse conditionTemplate = conditionManagementService.getConditionTemplate(request);

        HintKey hintKey = hintMapper.mapToHintType(creditEngineResponseDto.getState());
        Hint hint = hintMockHandler.mockHintList().stream().filter(h -> h.getKey().equals(hintKey)).findFirst().get();
        assertEquals(5, conditionTemplate.getLoanConditionTemplate().getSectionsCount());
        assertEquals(1, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getHintsCount());
        assertEquals(hint.isHasIcon(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getHints(0).getHasIcon());
        assertEquals(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_INACTIVE), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getBadgeStatus().getText());
        assertEquals(creditEngineResponseDto.getAvailableAmount().toString(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getAvailableAmount().getValue().getRawValue());
        assertEquals(1, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getActionButtonsCount());
        assertEquals(3, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getCreditStateStepsCount());
    }

    @ParameterizedTest
    @MethodSource("mockUserBlockCreditStatesMethodSource")
    void givenGetConditionTemplateCommand_whenConditionStateIsBlockUser_thenVerifyResponse(CreditEngineResponseDto creditEngineResponseDto) {
        when(productGrayListManagementService.isGrayList(any(Product.class), any(ProductStatusDto.class), anyString()))
            .thenReturn(false);
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
            .thenReturn(conditionSectionMockHandler.getSectionsForBlock());
        when(creditEngineFeignHandler.getConditionCreditState(anyString(), anyString()))
            .thenReturn(creditEngineResponseDto);
        when(productService.getProductHints(anyString()))
            .thenReturn(hintMockHandler.mockHintList());
        when(productService.getByCode(any()))
            .thenReturn(productMockHandler.mockProductForCondition(ConditionTemplate.State.BLOCK_USER, false));
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForGrayList();
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), any(List.class)))
            .thenReturn(productStatusDtos);
        GetConditionTemplateCommand request = new GetConditionTemplateCommand();
        request.setRequestId(UUID.randomUUID().toString());
        request.setProductCode("123");
        request.setLoanApplicationReference("");
        request.setConditionSectionChildId("");

        LoanGetConditionTemplateResponse conditionTemplate = conditionManagementService.getConditionTemplate(request);

        HintKey hintKey = hintMapper.mapToHintType(creditEngineResponseDto.getState());
        Hint hint = hintMockHandler.mockHintList().stream().filter(h -> h.getKey().equals(hintKey)).findFirst().get();
        assertEquals(1, conditionTemplate.getLoanConditionTemplate().getSectionsCount());
        assertEquals(1, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getHintsCount());
        assertEquals(hint.getMessage(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getHints(0).getMessage());
        assertEquals(hint.isHasIcon(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getHints(0).getHasIcon());
        assertEquals(LoanBadgeStatus.getDefaultInstance(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getBadgeStatus());
        assertEquals(Amount.getDefaultInstance(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getAvailableAmount());
        assertEquals(0, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getActionButtonsCount());
        assertEquals(0, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getCreditStateStepsCount());
    }

    @ParameterizedTest
    @MethodSource("mockLoanBlockCreditStatesMethodSource")
    void givenGetConditionTemplateCommand_whenConditionStateIsLoanUser_thenVerifyResponse(CreditEngineResponseDto creditEngineResponseDto) {
        when(productGrayListManagementService.isGrayList(any(Product.class), any(ProductStatusDto.class), anyString()))
            .thenReturn(false);
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
            .thenReturn(conditionSectionMockHandler.getSectionsForBlock());
        when(creditEngineFeignHandler.getConditionCreditState(anyString(), anyString()))
            .thenReturn(creditEngineResponseDto);
        when(productService.getProductHints(anyString()))
            .thenReturn(hintMockHandler.mockHintList());
        when(productService.getByCode(any()))
            .thenReturn(productMockHandler.mockProductForCondition(ConditionTemplate.State.BLOCK_LOAN, false));
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForGrayList();
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), any(List.class)))
            .thenReturn(productStatusDtos);
        GetConditionTemplateCommand request = new GetConditionTemplateCommand();
        request.setRequestId(UUID.randomUUID().toString());
        request.setProductCode("123");
        request.setLoanApplicationReference("");
        request.setConditionSectionChildId("");

        LoanGetConditionTemplateResponse conditionTemplate = conditionManagementService.getConditionTemplate(request);

        HintKey hintKey = hintMapper.mapToHintType(creditEngineResponseDto.getState());
        Hint hint = hintMockHandler.mockHintList().stream().filter(h -> h.getKey().equals(hintKey)).findFirst().get();
        assertEquals(1, conditionTemplate.getLoanConditionTemplate().getSectionsCount());
        assertEquals(1, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getHintsCount());
        assertEquals(hint.getMessage(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getHints(0).getMessage());
        assertEquals(hint.isHasIcon(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getHints(0).getHasIcon());
        assertEquals(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_INACTIVE), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getBadgeStatus().getText());
        assertEquals(Amount.getDefaultInstance(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getAvailableAmount());
        assertEquals(0, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getActionButtonsCount());
        assertEquals(0, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getCreditStateStepsCount());
    }

    @Test
    void givenGetConditionTemplateCommand_whenLoanApplicationStateIsVip_thenVerifyResponse() {
        when(productGrayListManagementService.isGrayList(any(Product.class), any(ProductStatusDto.class), anyString()))
            .thenReturn(false);
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
            .thenReturn(conditionSectionMockHandler.getSectionsForWhiteListNextStep());
        CreditEngineResponseDto creditEngineResponseDto = creditEngineMockHandler.mockVipCreditStates();
        when(creditEngineFeignHandler.getConditionCreditState(anyString(), anyString()))
            .thenReturn(creditEngineResponseDto);
        when(productService.getProductHints(anyString()))
            .thenReturn(hintMockHandler.mockHintList());
        when(productService.getByCode(any()))
            .thenReturn(productMockHandler.mockProductForCondition(ConditionTemplate.State.WHITE_LIST_NEXT_STEP, false));
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), any(List.class)))
            .thenReturn(productStatusDtos);
        GetConditionTemplateCommand request = new GetConditionTemplateCommand();
        request.setRequestId(UUID.randomUUID().toString());
        request.setProductCode("123");
        request.setLoanApplicationReference("");
        request.setConditionSectionChildId("");

        LoanGetConditionTemplateResponse conditionTemplate = conditionManagementService.getConditionTemplate(request);

        HintKey hintKey = hintMapper.mapToHintType(creditEngineResponseDto.getState());
        Hint hint = hintMockHandler.mockHintList().stream().filter(h -> h.getKey().equals(hintKey)).findFirst().get();
        assertEquals(5, conditionTemplate.getLoanConditionTemplate().getSectionsCount());
        assertEquals(1, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getHintsCount());
        assertEquals(hint.getMessage(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getHints(0).getMessage());
        assertEquals(hint.isHasIcon(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getHints(0).getHasIcon());
        assertEquals(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_ACTIVE), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getBadgeStatus().getText());
        assertEquals(productStatusDtos.get(0).getMaxAmount().toString(), conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getAvailableAmount().getValue().getRawValue());
        assertEquals(2, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getActionButtonsCount());
        assertEquals(0, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getCreditStateStepsCount());
    }

    @Test
    void givenGetConditionTemplateCommand_whenCreditEngineInquiryFailed_thenReturnConditionTemplateInExternalInquiryFailedState() {
        List<ConditionTemplateSection> conditionTemplateSections = conditionSectionMockHandler.mockExternalInquiryFailedTemplateSection();
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
            .thenReturn(conditionTemplateSections);
        when(creditEngineFeignHandler.getConditionCreditState(anyString(), anyString()))
            .thenThrow(new RuntimeException("credit engine is down"));
        when(productService.getProductHints(anyString()))
            .thenReturn(hintMockHandler.mockHintList());
        when(productService.getByCode(any()))
            .thenReturn(productMockHandler.mockProductForCondition(ConditionTemplate.State.EXTERNAL_INQUIRY_FAILED, true));
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForGrayList();
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), any(List.class)))
            .thenReturn(productStatusDtos);

        GetConditionTemplateCommand request = new GetConditionTemplateCommand();
        request.setRequestId(UUID.randomUUID().toString());
        request.setProductCode("123");
        request.setLoanApplicationReference("");
        request.setConditionSectionChildId("");

        LoanGetConditionTemplateResponse conditionTemplate = conditionManagementService.getConditionTemplate(request);

        assertNotNull(conditionTemplate.getLoanConditionTemplate().getSections(0).getFailureState().getTitle());
        assertNotNull(conditionTemplate.getLoanConditionTemplate().getSections(0).getFailureState().getDescription());
        assertNotNull(conditionTemplate.getLoanConditionTemplate().getSections(0).getFailureState().getAction());
        assertNotNull(conditionTemplate.getLoanConditionTemplate().getSections(0).getFailureState().getIllustrationImage());

        assertEquals(1, conditionTemplate.getLoanConditionTemplate().getSectionsCount());
        assertEquals(0, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getActionButtonsCount());
        assertEquals(0, conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().getCreditStateStepsCount());
        assertFalse(conditionTemplate.getLoanConditionTemplate().getSections(0).getCreditState().hasBadgeStatus());
    }

    @AfterEach
    void afterEach() {
        securityUtilsMockedStatic.close();
    }
}