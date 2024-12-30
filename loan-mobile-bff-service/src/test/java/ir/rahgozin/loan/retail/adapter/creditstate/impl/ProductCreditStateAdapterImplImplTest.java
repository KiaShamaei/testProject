package ir.rahgozin.loan.retail.adapter.creditstate.impl;

import ir.rahgozin.loan.retail.adapter.creditstate.ProductCreditStateAdapter;
import ir.rahgozin.loan.retail.adapter.creditstate.mapper.ProductCreditStateMapperImpl;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.infrastructure.constants.MessageConstant;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.repository.hint.HintProfileRepository;
import ir.rahgozin.loan.retail.repository.hint.HintRepository;
import ir.rahgozin.loan.retail.service.creditstate.dto.CreditMessageTemplateDto;
import ir.rahgozin.loan.retail.service.hint.impl.HintProfileServiceImpl;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.utils.mockhandler.CreditEngineMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.HintMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ImageAssetFactoryMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ProductMockHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.LoanProductCreditStateAchievement;
import solutions.saman.bluebank.LoanProductCreditStateInform;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        ProductCreditStateAdapterImpl.class,
        ImageAssetFactoryMockHandler.class,
        ProtoMapperUtilImpl.class,
        CreditEngineMockHandler.class,
        ProductCreditStateMapperImpl.class,
        ProductMockHandler.class,
        HintMapperImpl.class,
        HintProfileServiceImpl.class,
        HintMockHandler.class,
})
class ProductCreditStateAdapterImplImplTest extends BaseUnitTest {
    @Autowired
    private ProductCreditStateAdapter productCreditStateAdapter;
    @Autowired
    private ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @MockBean
    private ImageAssetFactory imageAssetFactory;
    @Autowired
    private CreditEngineMockHandler creditEngineMockHandler;
    @MockBean
    private ProductService productService;
    @MockBean
    private GlobalAppInfo globalAppInfo;
    @Autowired
    private HintMockHandler hintMockHandler;
    @MockBean
    HintProfileRepository hintProfileRepository;
    @MockBean
    HintRepository hintRepository;

    @BeforeEach
    void setUp() {
        when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        when(globalAppInfo.getGrayListProductImagePath())
                .thenReturn("products/gray-list/");
        when(globalAppInfo.getCreditStateImagePath())
                .thenReturn("credit-state/image/");
        when(productService.getProductHintsByPages(anyString(), any()))
                .thenReturn(hintMockHandler.mockHintList());
    }

    @Test
    void givenCreditEngineResponseDto_whenCreditStateScoreStatusIsInProgressAndFirstStepPassed_thenVerifyTheAchievementResponse() {
        CreditEngineResponseDto creditEngineResponseDto = creditEngineMockHandler.getConditionCreditState(CreditEngineResponseDto.CreditStateScoreStatus.INPROGRESS);
        creditEngineResponseDto.getState().setReason("0_step_passed_current_step_pass");
        LoanProductCreditStateAchievement loanProductCreditStateAchievement = productCreditStateAdapter.buildLoanProductCreditStateAchievement(creditEngineResponseDto, "123");
        String expectedDescription = MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                .status(creditEngineResponseDto.getState().getStatus().toString())
                .reason(creditEngineResponseDto.getState().getReason())
                .key(MessageConstant.DESCRIPTION)
                .build());
        String expectedBadgeStatusText = MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                .status(creditEngineResponseDto.getState().getStatus().toString())
                .reason(creditEngineResponseDto.getState().getReason())
                .key(MessageConstant.BADGE)
                .build());
        assertEquals(creditEngineResponseDto.getCheckList().get(0).getKey(), loanProductCreditStateAchievement.getCreditStateSteps(0).getTitle());
        assertEquals(creditEngineResponseDto.getCheckList().get(0).getValue(), loanProductCreditStateAchievement.getCreditStateSteps(0).getSubtitle());
        assertEquals(creditEngineResponseDto.getAvailableAmount().toString(), loanProductCreditStateAchievement.getAvailableAmount().getValue().getRawValue());
        assertEquals(expectedDescription, loanProductCreditStateAchievement.getDescription());
        assertEquals(expectedBadgeStatusText, loanProductCreditStateAchievement.getBadgeStatus().getText());
    }

    @Test
    void givenCreditEngineResponseDto_whenCreditStateScoreStatusIsCompleted_thenVerifyTheAchievementResponse() {
        CreditEngineResponseDto creditEngineResponseDto = creditEngineMockHandler.getConditionCreditState(CreditEngineResponseDto.CreditStateScoreStatus.COMPLETED);
        creditEngineResponseDto.getState().setReason("step_pass");
        LoanProductCreditStateAchievement loanProductCreditStateAchievement = productCreditStateAdapter.buildLoanProductCreditStateAchievement(creditEngineResponseDto, "123");
        String expectedDescription = MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                .status(creditEngineResponseDto.getState().getStatus().toString())
                .reason(creditEngineResponseDto.getState().getReason())
                .key(MessageConstant.DESCRIPTION)
                .build());
        String expectedBadgeStatusText = MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                .status(creditEngineResponseDto.getState().getStatus().toString())
                .reason(creditEngineResponseDto.getState().getReason())
                .key(MessageConstant.BADGE)
                .build());
        assertEquals(creditEngineResponseDto.getCheckList().get(0).getKey(), loanProductCreditStateAchievement.getCreditStateSteps(0).getTitle());
        assertEquals(creditEngineResponseDto.getCheckList().get(0).getValue(), loanProductCreditStateAchievement.getCreditStateSteps(0).getSubtitle());
        assertEquals(creditEngineResponseDto.getAvailableAmount().toString(), loanProductCreditStateAchievement.getAvailableAmount().getValue().getRawValue());
        assertEquals(expectedDescription, loanProductCreditStateAchievement.getDescription());
        assertEquals(expectedBadgeStatusText, loanProductCreditStateAchievement.getBadgeStatus().getText());
    }

    @Test
    void givenCreditEngineResponseDto_whenCreditStateScoreStatusIsInProgressAndStepTwoPassed_thenVerifyTheAchievementResponse() {
        CreditEngineResponseDto creditEngineResponseDto = creditEngineMockHandler.getConditionCreditState(CreditEngineResponseDto.CreditStateScoreStatus.INPROGRESS);
        creditEngineResponseDto.getState().setReason("2_step_passed_current_step_pass");
        LoanProductCreditStateAchievement loanProductCreditStateAchievement = productCreditStateAdapter.buildLoanProductCreditStateAchievement(creditEngineResponseDto, "123");
        String expectedDescription = MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                .status(creditEngineResponseDto.getState().getStatus().toString())
                .reason(creditEngineResponseDto.getState().getReason())
                .key(MessageConstant.DESCRIPTION)
                .build());
        String expectedBadgeStatusText = MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                .status(creditEngineResponseDto.getState().getStatus().toString())
                .reason(creditEngineResponseDto.getState().getReason())
                .key(MessageConstant.BADGE)
                .build());
        assertEquals(creditEngineResponseDto.getCheckList().get(0).getKey(), loanProductCreditStateAchievement.getCreditStateSteps(0).getTitle());
        assertEquals(creditEngineResponseDto.getCheckList().get(0).getValue(), loanProductCreditStateAchievement.getCreditStateSteps(0).getSubtitle());
        assertEquals(creditEngineResponseDto.getAvailableAmount().toString(), loanProductCreditStateAchievement.getAvailableAmount().getValue().getRawValue());
        assertEquals(expectedDescription, loanProductCreditStateAchievement.getDescription());
        assertEquals(expectedBadgeStatusText, loanProductCreditStateAchievement.getBadgeStatus().getText());
    }

    @Test
    void givenCreditEngineResponseDto_whenCreditStateScoreStatusIsBlockedAndReasonIsOpenLoan_thenVerifyTheInformResponse() {
        CreditEngineResponseDto creditEngineResponseDto = creditEngineMockHandler.getConditionCreditState(CreditEngineResponseDto.CreditStateScoreStatus.BLOCK);
        creditEngineResponseDto.getState().setReason("open_loan");
        LoanProductCreditStateInform loanProductCreditStateInform = productCreditStateAdapter.buildLoanProductCreditStateInform(creditEngineResponseDto);
        String expectedTitle = MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                .status(creditEngineResponseDto.getState().getStatus().toString())
                .reason(creditEngineResponseDto.getState().getReason())
                .key(MessageConstant.TITLE)
                .build());
        assertEquals(expectedTitle, loanProductCreditStateInform.getTitle());
        String expectedDesc = MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                .status(creditEngineResponseDto.getState().getStatus().toString())
                .reason(creditEngineResponseDto.getState().getReason())
                .key(MessageConstant.DESCRIPTION)
                .build());
        assertEquals(expectedDesc, loanProductCreditStateInform.getDescription());
    }

    @Test
    void givenCreditEngineResponseDto_whenCreditStateScoreStatusIsWaitingAndReasonIsPendingWhiteList_thenVerifyTheInformResponse() {
        CreditEngineResponseDto creditEngineResponseDto = creditEngineMockHandler.getConditionCreditState(CreditEngineResponseDto.CreditStateScoreStatus.WAITING);
        creditEngineResponseDto.getState().setReason("pending_whitelist");
        LoanProductCreditStateInform loanProductCreditStateInform = productCreditStateAdapter.buildLoanProductCreditStateInform(creditEngineResponseDto);
        String expectedTitle = MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                .status(creditEngineResponseDto.getState().getStatus().toString())
                .reason(creditEngineResponseDto.getState().getReason())
                .key(MessageConstant.TITLE)
                .build());
        assertEquals(expectedTitle, loanProductCreditStateInform.getTitle());
        String expectedDesc = MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                .status(creditEngineResponseDto.getState().getStatus().toString())
                .reason(creditEngineResponseDto.getState().getReason())
                .key(MessageConstant.DESCRIPTION)
                .build());
        assertEquals(expectedDesc, loanProductCreditStateInform.getDescription());
    }

    @Test
    void givenCreditEngineResponseDto_whenCreditStateScoreStatusIsCompletedAndReasonIsVIP_thenVerifyTheInformResponse() {
        CreditEngineResponseDto creditEngineResponseDto = creditEngineMockHandler.getConditionCreditState(CreditEngineResponseDto.CreditStateScoreStatus.COMPLETED);
        creditEngineResponseDto.getState().setReason("vip");
        LoanProductCreditStateInform loanProductCreditStateInform = productCreditStateAdapter.buildLoanProductCreditStateInform(creditEngineResponseDto);
        String expectedTitle = MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                .status(creditEngineResponseDto.getState().getStatus().toString())
                .reason(creditEngineResponseDto.getState().getReason())
                .key(MessageConstant.TITLE)
                .build());
        assertEquals(expectedTitle, loanProductCreditStateInform.getTitle());
        String expectedDesc = MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                .status(creditEngineResponseDto.getState().getStatus().toString())
                .reason(creditEngineResponseDto.getState().getReason())
                .key(MessageConstant.DESCRIPTION)
                .build());
        assertEquals(expectedDesc, loanProductCreditStateInform.getDescription());
    }
}