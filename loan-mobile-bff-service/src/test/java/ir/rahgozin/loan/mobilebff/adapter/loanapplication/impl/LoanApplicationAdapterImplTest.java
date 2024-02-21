package ir.rahgozin.loan.mobilebff.adapter.loanapplication.impl;

import com.blubank.commons.types.types.util.ImageAssetUtil;
import ir.rahgozin.loan.loaninterface.config.model.dto.GetConfigDto;
import ir.rahgozin.loan.loaninterface.config.port.ConfigService;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.loaninterface.establishment.port.LoanEstablishmentService;
import ir.rahgozin.loan.loaninterface.externalservice.account.port.AccountPort;
import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.mobilebff.adapter.loanapplication.LoanApplicationAdapter;
import ir.rahgozin.loan.mobilebff.adapter.loanapplication.mapper.LoanApplicationMapper;
import ir.rahgozin.loan.mobilebff.adapter.loanapplication.mapper.LoanApplicationMapperImpl;
import ir.rahgozin.loan.mobilebff.base.BaseUnitTest;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.ProtoMathUtil;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping.StringMapperUtilImpl;
import ir.rahgozin.loan.mobilebff.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.InquiryResultErrorKeysEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.MessageKey;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionType;
import ir.rahgozin.loan.mobilebff.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.mobilebff.service.product.ProductService;
import ir.rahgozin.loan.mobilebff.utils.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

@SpringJUnitConfig({
    LoanApplicationAdapterImpl.class,
    HintMockHandler.class,
    ProductMockHandler.class,
    ImageAssetFactoryMockHandler.class,
    BFFConfigurationMockHandler.class,
    LoanApplicationMapperImpl.class,
    ProtoMathUtil.class,
    StringMapperUtilImpl.class,
    LoanApplicationMockHandler.class,
    LoanSummaryDtoMockHandler.class,
    AccountMockHandler.class,
    BFFConfigurationMockHandler.class,
    ProtoMockHandler.class
})
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanApplicationAdapterImplTest extends BaseUnitTest {

    @Autowired
    LoanApplicationAdapter loanApplicationAdapter;
    @Autowired
    LoanApplicationMapper mapper;
    @Autowired
    ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    LoanApplicationMockHandler loanApplicationMockHandler;
    @Autowired
    HintMockHandler hintMockHandler;
    @Autowired
    ProductMockHandler productMockHandler;
    @Autowired
    LoanSummaryDtoMockHandler loanSummaryDtoMockHandler;
    @Autowired
    AccountMockHandler accountMockHandler;
    @Autowired
    BFFConfigurationMockHandler bffConfigurationMockHandler;
    @Autowired
    ProtoMockHandler protoMockHandler;

    @MockBean
    ProtoMapperUtil protoMapperUtil;
    @MockBean
    AccountPort accountPort;
    @MockBean
    LoanEstablishmentService loanEstablishmentService;
    @MockBean
    ConfigService configService;
    @MockBean
    BFFConfigurationService bFFConfigurationService;
    @MockBean
    ImageAssetFactory imageAssetFactory;
    @MockBean
    ProductService productService;
    @MockBean
    GlobalAppInfo globalAppInfo;
    @MockBean
    ImageAssetUtil imageAssetUtil;

    @BeforeEach
    public void beforeEach() {
        LocaleContextHolder.setDefaultLocale(new Locale("fa", "IR"));
        Mockito.when(globalAppInfo.getWhiteListProductImagePath())
            .thenReturn("products/white-list/");
        Mockito.when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
            .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        Mockito.when(productService.getByCode(any()))
            .thenReturn(productMockHandler.mockProductForInstallmentType());
        Mockito.when(productService.getProductHints(any(String.class)))
            .thenReturn(hintMockHandler.mockHintList());

        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.WAITING_FOR_INQUIRY);
        Mockito.when(protoMapperUtil.mapDateTime(any(ZonedDateTime.class)))
            .thenReturn(protoMockHandler.mockDateTime(loanApplicationDto.getLoanApplicationDate()));
        Mockito.when(protoMapperUtil.mapDateTime(any(LocalDate.class)))
            .thenReturn(protoMockHandler.mockDateTime(LocalDate.now()));
        Mockito.when(protoMapperUtil.mapAmount(any(BigDecimal.class)))
            .thenReturn(protoMockHandler.mockAmount(Optional.ofNullable(loanApplicationDto.getLoanPrincipalAmount()).orElse(BigDecimal.ZERO)));
        Mockito.when(protoMapperUtil.mapPercent(eq(loanApplicationDto.getInterestRate())))
            .thenReturn(protoMockHandler.mockPercent(loanApplicationDto.getInterestRate()));
        try (MockedStatic<ImageAssetUtil> utilities = Mockito.mockStatic(ImageAssetUtil.class)) {
            utilities.when(ImageAssetUtil::getMinioBaseUrl).thenReturn("sit.dl.sdb247.com");
        }
        try (MockedStatic<ImageAssetUtil> utilities = Mockito.mockStatic(ImageAssetUtil.class)) {
            utilities.when(() -> ImageAssetUtil.getMinIoUrl(anyString(), anyString(), anyString(), anyString()))
                .thenReturn("minioPath");
        }

    }

    @Test
    void givenLoanApplicationDto_whenWaitingForInquiryInPrimary_thenReturnLoanApplication() {
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.WAITING_FOR_INQUIRY);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasInquiryWaiting());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_INQUIRY_WAITING), loanApplication.getCurrentStep().getInquiryWaiting().getMessage());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_INQUIRY_WAITING), loanApplication.getCurrentStep().getInquiryWaiting().getMessageMarkdown());
        assertEquals(MessageUtil.getMessage(MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_WAITING_FOR_INQUIRY_V2), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenWaitingForInquiryInSecondary_thenReturnLoanApplication() {
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.WAITING_FOR_INQUIRY);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.SECONDARY);
        assertTrue(loanApplication.getCurrentStep().hasInquiryWaiting());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_INQUIRY_WAITING), loanApplication.getCurrentStep().getInquiryWaiting().getMessage());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_INQUIRY_WAITING), loanApplication.getCurrentStep().getInquiryWaiting().getMessageMarkdown());
        assertEquals(MessageUtil.getMessage(MessageKey.SECONDARY_LOAN_APPLICATION_STATUS_WAITING_FOR_INQUIRY_V2), loanApplication.getStatus().getLocalizedDescription());
    }


    @Test
    void givenLoanApplicationDto_whenWaitingForSignInPrimaryAndDigitalSignOff_thenReturnLoanApplication() {
        Mockito.when(configService.isDigitalSignatureRequired(anyString())).thenReturn(new GetConfigDto("DIGITAL_SIGN_REQUIRED", false));
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.WAITING_FOR_SIGN);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasAgreement());
        assertEquals(MessageUtil.getMessage(MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_WAITING_FOR_SIGN_V2), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenWaitingForSignInSecondaryDigitalSignOn_thenReturnLoanApplication() {
        Mockito.when(configService.isDigitalSignatureRequired(anyString())).thenReturn(new GetConfigDto("DIGITAL_SIGN_REQUIRED", true));
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.WAITING_FOR_SIGN);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.SECONDARY);
        assertTrue(loanApplication.getCurrentStep().hasAgreementWithSign());
        assertEquals(MessageUtil.getMessage(MessageKey.SECONDARY_LOAN_APPLICATION_STATUS_WAITING_FOR_SIGN_V2), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenInquiryRejectedCoolDownDurationNotPassed_thenReturnLoanApplication() {
        Mockito.when(accountPort.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        Mockito.when(configService.getInquiryCoolDownCuration()).thenReturn(new GetConfigDto("COOL_DOWN_DURATION", 1440L));
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.INQUIRY_REJECTED);
        loanApplicationDto.setLoanApplicationStatusDescList(List.of(InquiryResultErrorKeysEnum.BLU_BLACKLIST_FAILED.name()));
        loanApplicationDto.setLastInquiryDate(ZonedDateTime.now().minusMinutes(1300L));
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertFalse(loanApplication.getCurrentStep().getInquiryResult().getInquiryAvailable());
    }

    @Test
    void givenLoanApplicationDto_whenInquiryRejectedCoolDownDurationPassed_thenReturnLoanApplication() {
        Mockito.when(accountPort.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        Mockito.when(configService.getInquiryCoolDownCuration()).thenReturn(new GetConfigDto("COOL_DOWN_DURATION", 1440L));
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.INQUIRY_REJECTED);
        loanApplicationDto.setLoanApplicationStatusDescList(List.of(InquiryResultErrorKeysEnum.BLU_BLACKLIST_FAILED.name()));
        loanApplicationDto.setLastInquiryDate(ZonedDateTime.now().minusMinutes(1450L));
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().getInquiryResult().getInquiryAvailable());
    }

    @Test
    void givenLoanApplicationDto_whenInquiryRejectedInPrimaryBecauseBlacklist_thenReturnLoanApplication() {
        Mockito.when(accountPort.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        Mockito.when(configService.getInquiryCoolDownCuration()).thenReturn(new GetConfigDto("COOL_DOWN_DURATION", 1440L));
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.INQUIRY_REJECTED);
        loanApplicationDto.setLoanApplicationStatusDescList(List.of(InquiryResultErrorKeysEnum.BLU_BLACKLIST_FAILED.name()));
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasInquiryResult());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_BLU_BLACKLIST_FAILED), loanApplication.getCurrentStep().getInquiryResult().getMessage());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_BLU_BLACKLIST_FAILED), loanApplication.getCurrentStep().getInquiryResult().getMessageMarkdown());
        assertEquals(MessageUtil.getMessage(MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_INQUIRY_REJECTED_V2), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenInquiryRejectedInSecondaryBecauseBlacklist_thenReturnLoanApplication() {
        Mockito.when(accountPort.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        Mockito.when(configService.getInquiryCoolDownCuration()).thenReturn(new GetConfigDto("COOL_DOWN_DURATION", 1440L));
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.INQUIRY_REJECTED);
        loanApplicationDto.setLoanApplicationStatusDescList(List.of(InquiryResultErrorKeysEnum.BLU_BLACKLIST_FAILED.name()));
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.SECONDARY);
        assertTrue(loanApplication.getCurrentStep().hasInquiryResult());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_BLU_BLACKLIST_FAILED), loanApplication.getCurrentStep().getInquiryResult().getMessage());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_BLU_BLACKLIST_FAILED), loanApplication.getCurrentStep().getInquiryResult().getMessageMarkdown());
        assertEquals(MessageUtil.getMessage(MessageKey.SECONDARY_LOAN_APPLICATION_STATUS_INQUIRY_REJECTED_V2), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenInquiryRejectedBecauseScoringWithScoringLink_thenReturnLoanApplication() {
        Mockito.when(accountPort.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        Mockito.when(configService.getInquiryCoolDownCuration()).thenReturn(new GetConfigDto("COOL_DOWN_DURATION", 1440L));
        Mockito.when(bFFConfigurationService.getGeneralConfig(eq(BFFConfigurationEnum.SCORING_DESCRIPTION_LINK))).thenReturn(bffConfigurationMockHandler.mockScoringDescriptionLink());
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.INQUIRY_REJECTED);
        loanApplicationDto.setLoanApplicationStatusDescList(List.of(InquiryResultErrorKeysEnum.SCORING_FAILED.name()));
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasInquiryResult());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_WHAT_IS_CREDIT_SCORE_ACTION_BUTTON_TITLE), loanApplication.getCurrentStep().getInquiryResult().getHelpLinkAction().getTitle());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_SCORING_FAILED), loanApplication.getCurrentStep().getInquiryResult().getMessageMarkdown());
    }

    @Test
    void givenLoanApplicationDto_whenInquiryRejectedBecauseScoringWithoutScoringLink_thenReturnLoanApplication() {
        Mockito.when(accountPort.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        Mockito.when(configService.getInquiryCoolDownCuration()).thenReturn(new GetConfigDto("COOL_DOWN_DURATION", 1440L));
        var scoringConfiguration = bffConfigurationMockHandler.mockScoringDescriptionLink();
        scoringConfiguration.setValue("");
        Mockito.when(bFFConfigurationService.getGeneralConfig(eq(BFFConfigurationEnum.SCORING_DESCRIPTION_LINK))).thenReturn(scoringConfiguration);
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.INQUIRY_REJECTED);
        loanApplicationDto.setLoanApplicationStatusDescList(List.of(InquiryResultErrorKeysEnum.SCORING_FAILED.name()));
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasInquiryResult());
        assertEquals("", loanApplication.getCurrentStep().getInquiryResult().getHelpLinkAction().getTitle());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_SCORING_FAILED), loanApplication.getCurrentStep().getInquiryResult().getMessageMarkdown());
    }

    @Test
    void givenLoanApplicationDto_whenInquiryRejectedBecauseSamatAndCheque_thenReturnLoanApplication() {
        Mockito.when(accountPort.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        Mockito.when(configService.getInquiryCoolDownCuration()).thenReturn(new GetConfigDto("COOL_DOWN_DURATION", 1440L));
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.INQUIRY_REJECTED);
        loanApplicationDto.setLoanApplicationStatusDescList(List.of(InquiryResultErrorKeysEnum.SAMAT_FAILED.name(), InquiryResultErrorKeysEnum.BOUNCED_CHEQUE_FAILED.name()));
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasInquiryResult());
        assertEquals(String.format(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_MAIN_INQUIRY_FAILED),
                StringUtils.join(List.of(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_SAMAT_INQUIRY_FAILED), MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_BOUNCED_CHEQUE_INQUIRY_FAILED)),
                    " و ")),
            loanApplication.getCurrentStep().getInquiryResult().getMessageMarkdown());
    }

    @Test
    void givenLoanApplicationDto_whenInquiryExpiredInPrimary_thenReturnLoanApplication() {
        Mockito.when(accountPort.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.INQUIRY_EXPIRED);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasInquiryResult());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_INQUIRY_EXPIRED_MESSAGE), loanApplication.getCurrentStep().getInquiryResult().getMessage());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_INQUIRY_EXPIRED_MESSAGE), loanApplication.getCurrentStep().getInquiryResult().getMessageMarkdown());
        assertEquals(MessageUtil.getMessage(MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_INQUIRY_EXPIRED_V2), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenInquiryExpiredInSecondary_thenReturnLoanApplication() {
        Mockito.when(accountPort.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.INQUIRY_EXPIRED);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.SECONDARY);
        assertTrue(loanApplication.getCurrentStep().hasInquiryResult());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_INQUIRY_EXPIRED_MESSAGE), loanApplication.getCurrentStep().getInquiryResult().getMessage());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_INQUIRY_EXPIRED_MESSAGE), loanApplication.getCurrentStep().getInquiryResult().getMessageMarkdown());
        assertEquals(MessageUtil.getMessage(MessageKey.SECONDARY_LOAN_APPLICATION_STATUS_INQUIRY_EXPIRED_V2), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenApplicationExpiredWithoutSectionType_thenReturnLoanApplication() {
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.APPLICATION_EXPIRED);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, null);
        assertTrue(loanApplication.getCurrentStep().hasAlert());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_EXPIRED_ALERT), loanApplication.getCurrentStep().getAlert().getMessage());
        assertEquals(MessageUtil.getMessage(MessageKey.ARCHIVED_LOAN_APPLICATION_STATUS_EXPIRED), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenApplicationExpiredInPrimary_thenReturnLoanApplication() {
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.APPLICATION_EXPIRED);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasAlert());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_EXPIRED_ALERT), loanApplication.getCurrentStep().getAlert().getMessage());
        assertEquals(MessageUtil.getMessage(MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_EXPIRED_V2), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenApplicationExpiredInSecondary_thenReturnLoanApplication() {
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.APPLICATION_EXPIRED);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.SECONDARY);
        assertTrue(loanApplication.getCurrentStep().hasAlert());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_EXPIRED_ALERT), loanApplication.getCurrentStep().getAlert().getMessage());
        assertEquals(MessageUtil.getMessage(MessageKey.SECONDARY_LOAN_APPLICATION_STATUS_EXPIRED_V2), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenApplicationCanceledWithoutSectionType_thenReturnLoanApplication() {
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.APPLICATION_CANCELED);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, null);
        assertTrue(loanApplication.getCurrentStep().hasAlert());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_CANCEL_ALERT), loanApplication.getCurrentStep().getAlert().getMessage());
        assertEquals(MessageUtil.getMessage(MessageKey.ARCHIVED_LOAN_APPLICATION_STATUS_CANCELED), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenApplicationCanceledInPrimary_thenReturnLoanApplication() {
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.APPLICATION_CANCELED);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasAlert());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_CANCEL_ALERT), loanApplication.getCurrentStep().getAlert().getMessage());
        assertEquals(MessageUtil.getMessage(MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_CANCELED_V2), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenApplicationCanceledInSecondary_thenReturnLoanApplication() {
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.APPLICATION_CANCELED);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.SECONDARY);
        assertTrue(loanApplication.getCurrentStep().hasAlert());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_CANCEL_ALERT), loanApplication.getCurrentStep().getAlert().getMessage());
        assertEquals(MessageUtil.getMessage(MessageKey.SECONDARY_LOAN_APPLICATION_STATUS_CANCELED_V2), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenWaitingForEstablishInPrimary_thenReturnLoanApplication() {
        Mockito.when(accountPort.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.WAITING_FOR_ESTABLISH);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasDisbursementWaiting());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_STATUS_WAITING_FOR_ESTABLISH_MESSAGE), loanApplication.getCurrentStep().getDisbursementWaiting().getMessage());
        assertEquals(MessageUtil.getMessage(MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_WAITING_FOR_ESTABLISH), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenEstablishedInPrimary_thenReturnLoanApplication() {
        Mockito.when(loanEstablishmentService.getLoanSummaryByReferenceNumber(anyString())).thenReturn(Optional.of(loanSummaryDtoMockHandler.mockLoanSummaryDto(LoanSummaryDto.Status.CANCELED)));
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.ESTABLISHED);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasAlert());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_CANCEL_ALERT), loanApplication.getCurrentStep().getAlert().getMessage());
        assertEquals(MessageUtil.getMessage(MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_CANCELED_V2), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenEstablishedInSecondary_thenReturnLoanApplication() {
        Mockito.when(loanEstablishmentService.getLoanSummaryByReferenceNumber(anyString())).thenReturn(Optional.of(loanSummaryDtoMockHandler.mockLoanSummaryDto(LoanSummaryDto.Status.ESTABLISHED)));
        Mockito.when(accountPort.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        Mockito.when(protoMapperUtil.mapAccountNumber(anyString())).thenReturn(protoMockHandler.mockAccountNumber("1234567890"));
        Mockito.when(protoMapperUtil.mapPercent(any())).thenReturn(protoMockHandler.mockPercent(BigDecimal.ONE));
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.ESTABLISHED);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.SECONDARY);
        assertTrue(loanApplication.getCurrentStep().hasDisbursement());
        assertEquals(MessageUtil.getMessage(MessageKey.SECONDARY_LOAN_APPLICATION_ESTABLISHED_V2), loanApplication.getStatus().getLocalizedDescription());
    }
}
