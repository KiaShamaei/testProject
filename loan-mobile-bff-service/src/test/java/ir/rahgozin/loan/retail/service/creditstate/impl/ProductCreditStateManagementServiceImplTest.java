package ir.rahgozin.loan.retail.service.creditstate.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.retail.adapter.creditstate.impl.ProductCreditStateAdapterImpl;
import ir.rahgozin.loan.retail.adapter.creditstate.mapper.ProductCreditStateMapperImpl;
import ir.rahgozin.loan.retail.adapter.loan.impl.LoanAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loan.mapper.LoanMapperImpl;
import ir.rahgozin.loan.retail.adapter.loanapplication.impl.LoanApplicationAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loanapplication.mapper.LoanApplicationMapperImpl;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.client.account.AccountFeignHandler;
import ir.rahgozin.loan.retail.client.config.ConfigFeignHandler;
import ir.rahgozin.loan.retail.client.creditengine.CreditEngineFeignHandler;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanEstablishmentFeignHandler;
import ir.rahgozin.loan.retail.client.loanorigination.LoanOriginationFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.constants.MessageConstant;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.ProtoMathUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.PrimaryLoanSummaryDto;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapperImpl;
import ir.rahgozin.loan.retail.repository.hint.HintProfileRepository;
import ir.rahgozin.loan.retail.repository.hint.HintRepository;
import ir.rahgozin.loan.retail.service.banneralert.BannerAlertService;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.creditstate.ProductCreditStateManagementService;
import ir.rahgozin.loan.retail.service.creditstate.dto.CreditMessageTemplateDto;
import ir.rahgozin.loan.retail.service.hint.impl.HintProfileServiceImpl;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.loanapplicationinquiry.impl.LoanApplicationInquiryServiceImpl;
import ir.rahgozin.loan.retail.service.loansummary.impl.LoanSummaryServiceImpl;
import ir.rahgozin.loan.retail.service.loansummary.mapper.LoanSummaryServiceMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.utils.mockhandler.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.services.GetLoanProductCreditStateRequest;
import solutions.saman.bluebank.services.GetLoanProductCreditStateResponse;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        LoanSummaryServiceImpl.class,
        LoanApplicationInquiryServiceImpl.class,
        ProductMockHandler.class,
        LoanApplicationAdapterImpl.class,
        AccountMockHandler.class,
        BFFConfigurationMockHandler.class,
        ImageAssetFactoryMockHandler.class,
        LoanApplicationMockHandler.class,
        ProductCreditStateAdapterImpl.class,
        LoanApplicationMapperImpl.class,
        LoanAdapterImpl.class,
        LoanMapperImpl.class,
        ProtoMapperUtilImpl.class,
        ImageAssetFactoryMockHandler.class,
        CreditEngineMockHandler.class,
        ProductCreditStateMapperImpl.class,
        BannerAlertMockHandler.class,
        LoanSummaryMockHandler.class,
        GetConfigDtoMockHandler.class,
        ProductCreditStateManagementServiceImpl.class,
        ProtoMathUtil.class,
        StringMapperUtilImpl.class,
        HintMapperImpl.class,
        HintProfileServiceImpl.class,
        HintMockHandler.class,
        LoanSummaryServiceMapperImpl.class,
        GuarantorMapperImpl.class
})
class ProductCreditStateManagementServiceImplTest extends BaseUnitTest {
    @Autowired
    ProductCreditStateManagementService productCreditStateManagementService;
    @Autowired
    AccountMockHandler accountMockHandler;
    @MockBean
    AccountFeignHandler accountFeignHandler;
    @MockBean
    LoanEstablishmentFeignHandler loanEstablishmentFeignHandler;
    @MockBean
    CreditEngineFeignHandler creditEngineFeignHandler;
    @Autowired
    LoanSummaryMockHandler loanSummaryMockHandler;
    @MockBean
    ConfigFeignHandler configFeignHandler;
    @Autowired
    GetConfigDtoMockHandler getConfigDtoMockHandler;
    @MockBean
    BFFConfigurationService bffConfigurationService;
    @Autowired
    BFFConfigurationMockHandler bffConfigurationMockHandler;
    @MockBean
    ImageAssetFactory imageAssetFactory;
    @Autowired
    ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @MockBean
    ProductService productService;
    @Autowired
    ProductMockHandler productMockHandler;
    @MockBean
    GlobalAppInfo globalAppInfo;
    @MockBean
    LoanOriginationFeignHandler loanOriginationFeignHandler;
    @Autowired
    LoanApplicationMockHandler loanApplicationMockHandler;
    @MockBean
    BannerAlertService bannerAlertService;
    @Autowired
    BannerAlertMockHandler bannerAlertMockHandler;
    @Autowired
    HintMockHandler hintMockHandler;
    @Autowired
    CreditEngineMockHandler creditEngineMockHandler;
    @MockBean
    HintProfileRepository hintProfileRepository;
    @MockBean
    HintRepository hintRepository;

    MockedStatic<SecurityUtils> securityUtilsMockedStatic;

    @BeforeEach
    void setUp() {
        securityUtilsMockedStatic = Mockito.mockStatic(SecurityUtils.class);
        when(SecurityUtils.getCif())
                .thenReturn("10003333");
        when(accountFeignHandler.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        when(loanEstablishmentFeignHandler.getInProgressLoanSummaryByCif(any(String.class)))
                .thenReturn(loanSummaryMockHandler.mockLoanSummaries());
        when(configFeignHandler.isDigitalSignatureRequired(any(String.class)))
                .thenReturn(getConfigDtoMockHandler.mockGetConfigDto());
        when(bffConfigurationService.getGeneralConfig(any(BFFConfigurationEnum.class)))
                .thenReturn(bffConfigurationMockHandler.mockBFFConfigurationForUPDATE_REQUIRED_PRODUCT_ACTION_URI());
        when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(productService.getAllVisibleProductsByActiveSectionTypes(any()))
                .thenReturn(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListFalseAndWhiteList());
        when(globalAppInfo.getCreditStateImagePath())
                .thenReturn("credit-state/image/");
        Mockito.when(loanOriginationFeignHandler.getInProgressLoanApplicationsByCif(any(String.class)))
                .thenReturn(loanApplicationMockHandler.mockGetLoanApplicationDto());
        when(bannerAlertService.generateBannerAlert(any(PrimaryLoanSummaryDto.class)))
                .thenReturn(Optional.ofNullable(bannerAlertMockHandler.mockBannerAlert()));
        when(loanOriginationFeignHandler.getArchivedLoanApplicationsByCif(anyString()))
                .thenReturn(loanApplicationMockHandler.mockGetLoanApplicationDto());
        when(creditEngineFeignHandler.getConditionCreditState(anyString(), anyString()))
                .thenReturn(creditEngineMockHandler.getConditionCreditState(CreditEngineResponseDto.CreditStateScoreStatus.COMPLETED));
        when(productService.getProductHintsByPages(anyString(),any()))
                .thenReturn(hintMockHandler.mockHintList());
    }

    @Test
    void givenGetLoanProductCreditStateRequest_whenCreditStatusIsCompletedAndReasonIsVip_returnHasInformResponse() {
        GetLoanProductCreditStateRequest request = GetLoanProductCreditStateRequest.getDefaultInstance();
        GetLoanProductCreditStateResponse conditionCreditState = productCreditStateManagementService.getConditionCreditState(request);
        assertTrue(conditionCreditState.getLoanProductCreditState().hasInform());
        assertFalse(conditionCreditState.getLoanProductCreditState().hasAchievement());
    }

    @Test
    void givenGetLoanProductCreditStateRequest_whenCreditStatusIsCompletedAndReasonIsBlacklist_returnHasAchievementResponse() {
        CreditEngineResponseDto conditionCreditState1 = creditEngineMockHandler.getConditionCreditState(CreditEngineResponseDto.CreditStateScoreStatus.BLOCK);
        conditionCreditState1.getState().setReason("black_list");
        conditionCreditState1.setAvailableAmount(BigDecimal.ZERO);
        when(creditEngineFeignHandler.getConditionCreditState(anyString(), anyString()))
                .thenReturn(conditionCreditState1);

        GetLoanProductCreditStateRequest request = GetLoanProductCreditStateRequest.getDefaultInstance();
        GetLoanProductCreditStateResponse conditionCreditState = productCreditStateManagementService.getConditionCreditState(request);
        assertTrue(conditionCreditState.getLoanProductCreditState().hasInform());
        assertFalse(conditionCreditState.getLoanProductCreditState().hasAchievement());
        String title = MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                .status(conditionCreditState1.getState().getStatus().toString())
                .reason(conditionCreditState1.getState().getReason())
                .key(MessageConstant.TITLE)
                .build());
        assertEquals(conditionCreditState.getLoanProductCreditState().getInform().getTitle(), title);
    }

    @Test
    void givenGetLoanProductCreditStateRequest_whenCreditStatusIsInProgressAndReasonIsVip_returnHasAchievementResponse() {
        CreditEngineResponseDto conditionCreditState1 = creditEngineMockHandler.getConditionCreditState(CreditEngineResponseDto.CreditStateScoreStatus.INPROGRESS);
        conditionCreditState1.getState().setReason("0_step_passed_current_step_pass");
        when(creditEngineFeignHandler.getConditionCreditState(anyString(), anyString()))
                .thenReturn(conditionCreditState1);

        GetLoanProductCreditStateRequest request = GetLoanProductCreditStateRequest.getDefaultInstance();
        GetLoanProductCreditStateResponse conditionCreditState = productCreditStateManagementService.getConditionCreditState(request);
        assertFalse(conditionCreditState.getLoanProductCreditState().hasInform());
        assertTrue(conditionCreditState.getLoanProductCreditState().hasAchievement());
    }

    @Test
    void givenGetLoanProductCreditStateRequest_whenCreditStatusReasonIsWrong_throwsIllegalStateException() {
        CreditEngineResponseDto conditionCreditState1 = creditEngineMockHandler.getConditionCreditState(CreditEngineResponseDto.CreditStateScoreStatus.INPROGRESS);
        conditionCreditState1.getState().setReason("vip");// a wrong reason for in progress state
        when(creditEngineFeignHandler.getConditionCreditState(anyString(), anyString()))
                .thenReturn(conditionCreditState1);

        GetLoanProductCreditStateRequest request = GetLoanProductCreditStateRequest.getDefaultInstance();
        assertThrows(IllegalStateException.class, () -> productCreditStateManagementService.getConditionCreditState(request));
    }

    @AfterEach
    public void afterEach() {
        securityUtilsMockedStatic.close();
    }
}