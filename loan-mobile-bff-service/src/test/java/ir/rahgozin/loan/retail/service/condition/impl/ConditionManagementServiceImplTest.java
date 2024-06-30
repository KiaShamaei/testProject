package ir.rahgozin.loan.retail.service.condition.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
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
import ir.rahgozin.loan.retail.client.loanestablishment.LoanEstablishmentFeignHandler;
import ir.rahgozin.loan.retail.client.loanonboarding.ProductOnboardingFeignHandler;
import ir.rahgozin.loan.retail.client.loanorigination.LoanOriginationFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.utils.*;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtilImpl;
import ir.rahgozin.loan.retail.repository.condition.ConditionTemplateSectionRepository;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.service.banneralert.BannerAlertService;
import ir.rahgozin.loan.retail.service.condition.ConditionManagementService;
import ir.rahgozin.loan.retail.service.condition.dto.GetConditionTemplateCommand;
import ir.rahgozin.loan.retail.service.condition.factory.ConditionSectionTypeFactory;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapperImpl;
import ir.rahgozin.loan.retail.service.condition.strategy.ConditionSectionStrategy;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.creditstate.impl.ProductCreditStateManagementServiceImpl;
import ir.rahgozin.loan.retail.service.loanapplicationinquiry.impl.LoanApplicationInquiryServiceImpl;
import ir.rahgozin.loan.retail.service.loansummary.impl.LoanSummaryServiceImpl;
import ir.rahgozin.loan.retail.service.loansummary.mapper.LoanSummaryServiceMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.service.product.impl.ProductStatusServiceImpl;
import ir.rahgozin.loan.retail.service.productgraylist.ProductGrayListService;
import ir.rahgozin.loan.retail.service.productgraylist.impl.ProductGrayListManagementServiceImpl;
import ir.rahgozin.loan.retail.utils.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.services.LoanGetConditionTemplateResponse;

import java.util.*;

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
        ConditionSectionStrategy.class,
        StringMapperUtilImpl.class,
        ActionComponentAdapter.class,
        MarkdownAdapter.class,
        PlaceHolderUtil.class,
        ProductCreditStateMapperImpl.class,
        OverviewAdapter.class,
        BannerAdapter.class,
        FooterActionButtonAdapter.class,
        ApplicationProcessAdapter.class,
        LoanBannerAdapterImpl.class,
        ProductGrayListMockHandler.class,
        ConditionSectionTypeFactory.class,
        HintMockHandler.class,
        ProductGrayListManagementServiceImpl.class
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
                .thenReturn(productMockHandler.mockProductForCondition());
        List<String> grayList = new ArrayList<>();
        grayList.add("100");
        when(productGrayListService.findAllByCif(anyString()))
                .thenReturn(productGrayListMockHandler.mockProductGrayList(grayList));
        when(productOnboardingFeignHandler.getProductStatus(anyString(), any(List.class)))
                .thenReturn(productMockHandler.mockProductStatusDtoListForWhiteList());
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
                .thenReturn(conditionSectionMockHandler.getSectionsForWaitingForSign());
        when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(configFeignHandler.getInquiryCoolDownCuration())
                .thenReturn(new GetConfigDto("COOL_DOWN_DURATION", 14L));

    }

    @Test
    void givenGetConditionTemplateCommand_whenLoanApplicationStateIsRejected_thenFooterHasTwoActionButtons() {
        when(conditionTemplateSectionRepository.findByConditionTemplate(any(ConditionTemplate.class)))
                .thenReturn(conditionSectionMockHandler.getSectionsForRejectedState());
        GetConditionTemplateCommand request = new GetConditionTemplateCommand();
        request.setRequestId(UUID.randomUUID().toString());
        request.setProductCode("123");
        request.setLoanApplicationReference("100");
        request.setConditionSectionChildId("");
        LoanGetConditionTemplateResponse conditionTemplate = conditionManagementService.getConditionTemplate(request);

        assertFalse(conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().isEmpty());
        assertEquals(2, conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().size());
        assertEquals(Constants.CONDITION_INQUIRY_EXPIRED_RE_INQUIRY_TITLE, conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(0).getTitle());
        assertEquals(Constants.CONDITION_INQUIRY_EXPIRED_RE_INQUIRY_URI, conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(0).getActionUri().getAbsoluteString());
        assertEquals(Constants.CONDITION_INQUIRY_EXPIRED_CANCEL_TITLE, conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(1).getTitle());
        assertEquals(Constants.CONDITION_INQUIRY_EXPIRED_CANCEL_URI, conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(1).getActionUri().getAbsoluteString());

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
        assertEquals(Constants.CONDITION_WAITING_FOR_SIGN_STATE_LOAN_APPLICATION_PROCESS_EXPLANATION, conditionTemplate.getLoanConditionTemplate().getSections(0).getApplicationProcess().getExplanation());
        String firstStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(0).getTitle();
        assertEquals(Constants.CONDITION_STEPS_OVERVIEW_FIRST_STEP_TITLE, firstStepTitle);
        String secondStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(1).getTitle();
        assertEquals(Constants.CONDITION_STEPS_OVERVIEW_SECOND_STEP_TITLE, secondStepTitle);
        String thirdStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(2).getTitle();
        assertEquals(Constants.CONDITION_STEPS_OVERVIEW_THIRD_STEP_TITLE, thirdStepTitle);
        String fourthStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(3).getTitle();
        assertEquals(Constants.CONDITION_STEPS_OVERVIEW_FOURTH_STEP_TITLE, fourthStepTitle);
        String fifthStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(4).getTitle();
        assertEquals(Constants.CONDITION_STEPS_OVERVIEW_FIFTH_STEP_TITLE, fifthStepTitle);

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
        assertEquals(Constants.CONDITION_WAITING_FOR_INQUIRY_STATE_LOAN_APPLICATION_PROCESS_EXPLANATION, conditionTemplate.getLoanConditionTemplate().getSections(0).getApplicationProcess().getExplanation());
        String firstStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(0).getTitle();
        assertEquals(Constants.CONDITION_STEPS_OVERVIEW_FIRST_STEP_TITLE, firstStepTitle);
        String secondStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(1).getTitle();
        assertEquals(Constants.CONDITION_STEPS_OVERVIEW_SECOND_STEP_TITLE, secondStepTitle);
        String thirdStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(2).getTitle();
        assertEquals(Constants.CONDITION_STEPS_OVERVIEW_THIRD_STEP_TITLE, thirdStepTitle);
        String fourthStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(3).getTitle();
        assertEquals(Constants.CONDITION_STEPS_OVERVIEW_FOURTH_STEP_TITLE, fourthStepTitle);
        String fifthStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(1).getStateOverview().getSteps(4).getTitle();
        assertEquals(Constants.CONDITION_STEPS_OVERVIEW_FIFTH_STEP_TITLE, fifthStepTitle);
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
        assertEquals(Constants.CONDITION_WAITING_FOR_ESTABLISHED_STATE_LOAN_APPLICATION_PROCESS_EXPLANATION, conditionTemplate.getLoanConditionTemplate().getSections(0).getApplicationProcess().getExplanation());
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
        assertEquals(Constants.CONDITION_GRAY_LIST_STATE_ACTION_BUTTON_TITLE, conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(0).getTitle());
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
        assertEquals(Constants.CONDITION_GRAY_LIST_STATE_MARKDOWN_TEXT, conditionTemplate.getLoanConditionTemplate().getSections(0).getMarkDown().getMarkdownText());
        assertEquals(Constants.CONDITION_GRAY_LIST_STATE_ACTION_COMPONENT_CREDIT_STATUS_DESC, conditionTemplate.getLoanConditionTemplate().getSections(1).getActionComponent().getDescription());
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
        assertEquals(Constants.CONDITION_WHITE_LIST_STATE_REQUEST_LOAN_ACTION_COMPONENT, actionTitle);
        String title = conditionTemplate.getLoanConditionTemplate().getSections(2).getActionComponent().getTitle();
        assertEquals(Constants.CONDITION_WHITE_LIST_STATE_LOAN_STATUS_ACTION_COMPONENT, title);
        String thirdActionTitle = conditionTemplate.getLoanConditionTemplate().getSections(3).getActionComponent().getAction().getTitle();
        assertEquals(Constants.CONDITION_WHITE_LIST_STATE_LOAN_CALCULATOR_ACTION_COMPONENT, thirdActionTitle);
        String firstStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(4).getStateOverview().getSteps(0).getTitle();
        assertEquals(Constants.CONDITION_STEPS_OVERVIEW_FIRST_STEP_TITLE, firstStepTitle);
        String secondStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(4).getStateOverview().getSteps(1).getTitle();
        assertEquals(Constants.CONDITION_STEPS_OVERVIEW_SECOND_STEP_TITLE, secondStepTitle);
        String thirdStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(4).getStateOverview().getSteps(2).getTitle();
        assertEquals(Constants.CONDITION_STEPS_OVERVIEW_THIRD_STEP_TITLE, thirdStepTitle);
        String fourthStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(4).getStateOverview().getSteps(3).getTitle();
        assertEquals(Constants.CONDITION_STEPS_OVERVIEW_FOURTH_STEP_TITLE, fourthStepTitle);
        String fifthStepTitle = conditionTemplate.getLoanConditionTemplate().getSections(4).getStateOverview().getSteps(4).getTitle();
        assertEquals(Constants.CONDITION_STEPS_OVERVIEW_FIFTH_STEP_TITLE, fifthStepTitle);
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
        assertEquals(Constants.CONDITION_INQUIRY_EXPIRED_RE_INQUIRY_TITLE, conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(0).getTitle());
        assertEquals(Constants.CONDITION_INQUIRY_EXPIRED_RE_INQUIRY_URI, conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(0).getActionUri().getAbsoluteString());
        assertEquals(Constants.CONDITION_INQUIRY_EXPIRED_CANCEL_TITLE, conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(1).getTitle());
        assertEquals(Constants.CONDITION_INQUIRY_EXPIRED_CANCEL_URI, conditionTemplate.getLoanConditionTemplate().getFooter().getActionButtonsList().get(1).getActionUri().getAbsoluteString());
    }

    @AfterEach
    public void afterEach() {
        securityUtilsMockedStatic.close();
    }
}