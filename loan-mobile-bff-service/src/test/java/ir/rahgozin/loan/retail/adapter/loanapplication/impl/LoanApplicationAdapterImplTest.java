package ir.rahgozin.loan.retail.adapter.loanapplication.impl;

import com.blubank.commons.types.util.NumberUtil;
import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.common.dateutils.DateUtils;
import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.retail.adapter.loanapplication.mapper.LoanApplicationMapperImpl;
import ir.rahgozin.loan.retail.adapter.loanapplication.model.ReInquiryAvailabilityDto;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.client.account.AccountFeignHandler;
import ir.rahgozin.loan.retail.client.config.ConfigFeignHandler;
import ir.rahgozin.loan.retail.client.config.model.GetConfigDto;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanEstablishmentFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.ProtoMathUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.enumuration.InquiryResultErrorKeysEnum;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.model.enumuration.SectionType;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapperImpl;
import ir.rahgozin.loan.retail.repository.bffconfiguration.entity.BFFConfiguration;
import ir.rahgozin.loan.retail.repository.hint.HintProfileRepository;
import ir.rahgozin.loan.retail.repository.hint.HintRepository;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.hint.impl.HintProfileServiceImpl;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.utils.mockhandler.*;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.LoanApplicationGuarantorStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;


@SpringJUnitConfig({
        LoanApplicationMockHandler.class,
        LoanApplicationAdapterImpl.class,
        ProtoMapperUtilImpl.class,
        BFFConfigurationMockHandler.class,
        GetConfigDtoMockHandler.class,
        HintMapperImpl.class,
        HintProfileServiceImpl.class,
        ImageAssetFactoryMockHandler.class,
        ProductMockHandler.class,
        LoanApplicationMapperImpl.class,
        ProtoMathUtil.class,
        HintMockHandler.class,
        AccountMockHandler.class,
        LoanSummaryMockHandler.class,
        ProtoMockHandler.class,
        StringMapperUtilImpl.class,
        GuarantorMapperImpl.class
})
class LoanApplicationAdapterImplTest extends BaseUnitTest {

    @Autowired
    private LoanApplicationMockHandler loanApplicationMockHandler;
    @Autowired
    private LoanApplicationAdapterImpl loanApplicationAdapter;
    @MockBean
    private AccountFeignHandler accountFeignHandler;
    @MockBean
    private LoanEstablishmentFeignHandler loanEstablishmentFeignHandler;
    @MockBean
    private ConfigFeignHandler configFeignHandler;
    @Autowired
    private GetConfigDtoMockHandler getConfigDtoMockHandler;
    @MockBean
    private GlobalAppInfo globalAppInfo;
    @MockBean
    private BFFConfigurationService bffConfigurationService;
    @MockBean
    private ImageAssetFactory imageAssetFactory;
    @MockBean
    private ProductService productService;
    @Autowired
    private ProtoMathUtil protoMathUtil;
    @Autowired
    HintMockHandler hintMockHandler;
    @Autowired
    ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    ProductMockHandler productMockHandler;
    @Autowired
    AccountMockHandler accountMockHandler;
    @Autowired
    BFFConfigurationMockHandler bffConfigurationMockHandler;
    @Autowired
    LoanSummaryMockHandler loanSummaryDtoMockHandler;
    @MockBean
    ProtoMapperUtil protoMapperUtil;
    @Autowired
    ProtoMockHandler protoMockHandler;
    @MockBean
    HintProfileRepository hintProfileRepository;
    @MockBean
    HintRepository hintRepository;

    @BeforeEach
    void setUp() {
        when(configFeignHandler.getInquiryCoolDownCuration())
                .thenReturn(getConfigDtoMockHandler.mockInquiryCoolDownCuration());
        LocaleContextHolder.setDefaultLocale(new Locale("fa", "IR"));
        when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(productService.getByCode(any()))
                .thenReturn(productMockHandler.mockProductForInstallmentType());
        when(productService.getProductHints(any(String.class)))
                .thenReturn(hintMockHandler.mockHintList());
        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setValue("action://toast/display?message=test&event.action=reinquiry-disabled");
        when(bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.LOAN_APPLICATION_INQUIRY_REJECTED_DISABLED_MESSAGE))
                .thenReturn(bffConfiguration);
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.WAITING_FOR_INQUIRY);
        when(protoMapperUtil.mapDateTime(any(ZonedDateTime.class)))
                .thenReturn(protoMockHandler.mockDateTime(loanApplicationDto.getLoanApplicationDate()));
        when(protoMapperUtil.mapDateTime(any(LocalDate.class)))
                .thenReturn(protoMockHandler.mockDateTime(LocalDate.now()));
        when(protoMapperUtil.mapAmount(any(BigDecimal.class)))
                .thenReturn(protoMockHandler.mockAmount(Optional.ofNullable(loanApplicationDto.getLoanPrincipalAmount()).orElse(BigDecimal.ZERO)));
        when(protoMapperUtil.mapPercent(eq(loanApplicationDto.getInterestRate())))
                .thenReturn(protoMockHandler.mockPercent(loanApplicationDto.getInterestRate()));
        /*try (MockedStatic<ImageAssetUtil> utilities = mockStatic(ImageAssetUtil.class)) {
            utilities.when(() -> ImageAssetUtil.getMinIoUrl(anyString(), anyString(), anyString(), anyString()))
                    .thenReturn("minioPath");
        }*/

    }

    @Test
    void givenGetLoanApplicationDto_whenLastInquiryDatePlusCoolDownIsAfterCurrentDate_thenReturnIsNotAvailable() {
        GetLoanApplicationDto loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto().get(0);
        ReInquiryAvailabilityDto inquiryAvailableForYesterday = loanApplicationAdapter.isInquiryAvailable(loanApplicationDto);

        loanApplicationDto.setLastInquiryDate(CurrentDateUtils.getCurrentZonedDateTime().minusMinutes(120));
        ReInquiryAvailabilityDto inquiryAvailableForTwoHoursAgo = loanApplicationAdapter.isInquiryAvailable(loanApplicationDto);

        loanApplicationDto.setLastInquiryDate(CurrentDateUtils.getCurrentZonedDateTime().minusDays(2));
        ReInquiryAvailabilityDto inquiryAvailableForTwoDaysAgo = loanApplicationAdapter.isInquiryAvailable(loanApplicationDto);

        Assertions.assertFalse(inquiryAvailableForYesterday.isAvailable());
        Assertions.assertFalse(inquiryAvailableForTwoHoursAgo.isAvailable());
        Assertions.assertFalse(inquiryAvailableForTwoDaysAgo.isAvailable());
    }

    @Test
    void givenGetLoanApplicationDto_whenLastInquiryDatePlusCoolDownIsBeforeCurrentDate_thenReturnIsAvailable() {
        GetLoanApplicationDto loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto().get(1);
        ReInquiryAvailabilityDto inquiryAvailableForOneMonthAgo = loanApplicationAdapter.isInquiryAvailable(loanApplicationDto);

        loanApplicationDto.setLastInquiryDate(CurrentDateUtils.getCurrentZonedDateTime().minusDays(4).minusMinutes(30));
        ReInquiryAvailabilityDto inquiryAvailableForMoreThanFourDaysAgo = loanApplicationAdapter.isInquiryAvailable(loanApplicationDto);

        Assertions.assertTrue(inquiryAvailableForOneMonthAgo.isAvailable());
        Assertions.assertTrue(inquiryAvailableForMoreThanFourDaysAgo.isAvailable());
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
        when(configFeignHandler.isDigitalSignatureRequired(anyString())).thenReturn(new GetConfigDto("DIGITAL_SIGN_REQUIRED", false));
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.WAITING_FOR_SIGN);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasAgreement());
        assertEquals(MessageUtil.getMessage(MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_WAITING_FOR_SIGN_V2), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenWaitingForSignInSecondaryDigitalSignOn_thenReturnLoanApplication() {
        when(configFeignHandler.isDigitalSignatureRequired(anyString())).thenReturn(new GetConfigDto("DIGITAL_SIGN_REQUIRED", true));
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.WAITING_FOR_SIGN);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.SECONDARY);
        assertTrue(loanApplication.getCurrentStep().hasAgreementWithSign());
        assertEquals(MessageUtil.getMessage(MessageKey.SECONDARY_LOAN_APPLICATION_STATUS_WAITING_FOR_SIGN_V2), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenInquiryRejectedCoolDownDurationNotPassed_thenReturnLoanApplication() {
        when(accountFeignHandler.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        when(configFeignHandler.getInquiryCoolDownCuration()).thenReturn(new GetConfigDto("COOL_DOWN_DURATION", 1440L));
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.INQUIRY_REJECTED);
        loanApplicationDto.setLoanApplicationStatusDescList(List.of(InquiryResultErrorKeysEnum.BLU_BLACKLIST_FAILED.name()));
        loanApplicationDto.setLastInquiryDate(ZonedDateTime.now().minusMinutes(1300L));
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertFalse(loanApplication.getCurrentStep().getInquiryResult().getInquiryAvailable());
    }

    @Test
    void givenLoanApplicationDto_whenInquiryRejectedCoolDownDurationPassed_thenReturnLoanApplication() {
        when(accountFeignHandler.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        when(configFeignHandler.getInquiryCoolDownCuration()).thenReturn(new GetConfigDto("COOL_DOWN_DURATION", 1440L));
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.INQUIRY_REJECTED);
        loanApplicationDto.setLoanApplicationStatusDescList(List.of(InquiryResultErrorKeysEnum.BLU_BLACKLIST_FAILED.name()));
        loanApplicationDto.setLastInquiryDate(ZonedDateTime.now().minusMinutes(1450L));
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().getInquiryResult().getInquiryAvailable());
    }

    @Test
    void givenLoanApplicationDto_whenInquiryRejectedInPrimaryBecauseBlacklist_thenReturnLoanApplication() {
        when(accountFeignHandler.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        when(configFeignHandler.getInquiryCoolDownCuration()).thenReturn(new GetConfigDto("COOL_DOWN_DURATION", 1440L));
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
        when(accountFeignHandler.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        when(configFeignHandler.getInquiryCoolDownCuration()).thenReturn(new GetConfigDto("COOL_DOWN_DURATION", 1440L));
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
        when(accountFeignHandler.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        when(configFeignHandler.getInquiryCoolDownCuration()).thenReturn(new GetConfigDto("COOL_DOWN_DURATION", 1440L));
        when(bffConfigurationService.getGeneralConfig(eq(BFFConfigurationEnum.SCORING_DESCRIPTION_LINK))).thenReturn(bffConfigurationMockHandler.mockScoringDescriptionLink());
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.INQUIRY_REJECTED);
        loanApplicationDto.setLoanApplicationStatusDescList(List.of(InquiryResultErrorKeysEnum.SCORING_FAILED.name()));
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasInquiryResult());

        String expectedMessage = getExpectedScoringFailedMessage(loanApplicationDto);
        assertEquals(expectedMessage, loanApplication.getCurrentStep().getInquiryResult().getMessageMarkdown());
    }

    @Test
    void givenLoanApplicationDto_whenInquiryRejectedBecauseScoringWithoutScoringLink_thenReturnLoanApplication() {
        when(accountFeignHandler.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        when(configFeignHandler.getInquiryCoolDownCuration()).thenReturn(new GetConfigDto("COOL_DOWN_DURATION", 1440L));
        var scoringConfiguration = bffConfigurationMockHandler.mockScoringDescriptionLink();
        scoringConfiguration.setValue("");
        when(bffConfigurationService.getGeneralConfig(eq(BFFConfigurationEnum.SCORING_DESCRIPTION_LINK))).thenReturn(scoringConfiguration);
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.INQUIRY_REJECTED);
        loanApplicationDto.setLoanApplicationStatusDescList(List.of(InquiryResultErrorKeysEnum.SCORING_FAILED.name()));
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasInquiryResult());
        assertEquals("", loanApplication.getCurrentStep().getInquiryResult().getHelpLinkAction().getTitle());
        String expectedMessage = getExpectedScoringFailedMessage(loanApplicationDto);
        assertEquals(expectedMessage, loanApplication.getCurrentStep().getInquiryResult().getMessageMarkdown());
    }

    private String getExpectedScoringFailedMessage(GetLoanApplicationDto loanApplicationDto) {
        Long inquiryCoolDown = configFeignHandler.getInquiryCoolDownCuration().getValue();
        long daysBetweenInquiries = DateUtils.calculateDaysBetween(CurrentDateUtils.getCurrentZonedDateTime(), loanApplicationDto.getLastInquiryDate().plusMinutes(inquiryCoolDown));
        daysBetweenInquiries = BigDecimalUtils.max(BigDecimal.ONE, BigDecimal.valueOf(daysBetweenInquiries)).intValue();
        String expectedMessage = MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_SCORING_FAILED);
        expectedMessage = String.format(expectedMessage, NumberUtil.getFarsiNumber(String.valueOf(Math.toIntExact(daysBetweenInquiries))));
        return expectedMessage;
    }

    @Test
    void givenLoanApplicationDto_whenInquiryRejectedBecauseSamatAndCheque_thenReturnLoanApplication() {
        when(accountFeignHandler.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        when(configFeignHandler.getInquiryCoolDownCuration()).thenReturn(new GetConfigDto("COOL_DOWN_DURATION", 1440L));
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.INQUIRY_REJECTED);
        loanApplicationDto.setLoanApplicationStatusDescList(List.of(InquiryResultErrorKeysEnum.SAMAT_FAILED.name(), InquiryResultErrorKeysEnum.BOUNCED_CHEQUE_FAILED.name()));
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasInquiryResult());
        String expectedMainInquiryFailedMessage = getMainInquiryFailedMessage(loanApplicationDto,
                StringUtils.join(List.of(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_SAMAT_INQUIRY_FAILED), MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_BOUNCED_CHEQUE_INQUIRY_FAILED)),
                " و "));
        assertEquals(expectedMainInquiryFailedMessage,
                loanApplication.getCurrentStep().getInquiryResult().getMessageMarkdown());
    }

    private String getMainInquiryFailedMessage(GetLoanApplicationDto loanApplicationDto, String parameter) {
        Long inquiryCoolDown = configFeignHandler.getInquiryCoolDownCuration().getValue();
        long daysBetweenInquiries = DateUtils.calculateDaysBetween(CurrentDateUtils.getCurrentZonedDateTime(), loanApplicationDto.getLastInquiryDate().plusMinutes(inquiryCoolDown));
        daysBetweenInquiries = BigDecimalUtils.max(BigDecimal.ONE, BigDecimal.valueOf(daysBetweenInquiries)).intValue();
        return String.format(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_MAIN_INQUIRY_FAILED), parameter, NumberUtil.getFarsiNumber(String.valueOf(Math.toIntExact(daysBetweenInquiries))));
    }

    @Test
    void givenLoanApplicationDto_whenInquiryExpiredInPrimary_thenReturnLoanApplication() {
        when(accountFeignHandler.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.INQUIRY_EXPIRED);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasInquiryResult());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_INQUIRY_EXPIRED_MESSAGE), loanApplication.getCurrentStep().getInquiryResult().getMessage());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_INQUIRY_EXPIRED_MESSAGE), loanApplication.getCurrentStep().getInquiryResult().getMessageMarkdown());
        assertEquals(MessageUtil.getMessage(MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_INQUIRY_EXPIRED_V2), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenInquiryExpiredInSecondary_thenReturnLoanApplication() {
        when(accountFeignHandler.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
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
        when(accountFeignHandler.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.WAITING_FOR_ESTABLISH);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasDisbursementWaiting());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_STATUS_WAITING_FOR_ESTABLISH_MESSAGE), loanApplication.getCurrentStep().getDisbursementWaiting().getMessage());
        assertEquals(MessageUtil.getMessage(MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_WAITING_FOR_ESTABLISH), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenEstablishedInPrimary_thenReturnLoanApplication() {
        when(loanEstablishmentFeignHandler.getLoanSummaryByReferenceNumber(anyString())).thenReturn(Optional.of(loanSummaryDtoMockHandler.mockLoanSummaryDto(LoanSummaryDto.Status.CANCELED)));
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.ESTABLISHED);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(loanApplication.getCurrentStep().hasAlert());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_CANCEL_ALERT), loanApplication.getCurrentStep().getAlert().getMessage());
        assertEquals(MessageUtil.getMessage(MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_CANCELED_V2), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenEstablishedInSecondary_thenReturnLoanApplication() {
        when(loanEstablishmentFeignHandler.getLoanSummaryByReferenceNumber(anyString())).thenReturn(Optional.of(loanSummaryDtoMockHandler.mockLoanSummaryDto(LoanSummaryDto.Status.ESTABLISHED)));
        when(accountFeignHandler.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        when(protoMapperUtil.mapAccountNumber(anyString())).thenReturn(protoMockHandler.mockAccountNumber("1234567890"));
        when(protoMapperUtil.mapPercent(any())).thenReturn(protoMockHandler.mockPercent(BigDecimal.ONE));
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.ESTABLISHED);
        var loanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.SECONDARY);
        assertTrue(loanApplication.getCurrentStep().hasDisbursement());
        assertEquals(MessageUtil.getMessage(MessageKey.SECONDARY_LOAN_APPLICATION_ESTABLISHED_V2), loanApplication.getStatus().getLocalizedDescription());
    }

    @Test
    void givenLoanApplicationDto_whenStatusIsWaitingForGuarantorApprove_thenReturnLoanApplication() {
        when(loanEstablishmentFeignHandler.getLoanSummaryByReferenceNumber(anyString())).thenReturn(Optional.of(loanSummaryDtoMockHandler.mockLoanSummaryDto(LoanSummaryDto.Status.ESTABLISHED)));
        when(accountFeignHandler.getAccountInfo(anyString())).thenReturn(accountMockHandler.mockGetAccountInfoDto());
        when(protoMapperUtil.mapAccountNumber(anyString())).thenReturn(protoMockHandler.mockAccountNumber("1234567890"));
        when(protoMapperUtil.mapPercent(any())).thenReturn(protoMockHandler.mockPercent(BigDecimal.ONE));
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status.WAITING_FOR_GUARANTOR_APPROVE, 2, 2);
        var adaptedLoanApplication = loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, SectionType.PRIMARY);
        assertTrue(adaptedLoanApplication.getCurrentStep().hasGuarantorApproveWaiting());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_STATUS_WAITING_FOR_GUARANTOR_APPROVE), adaptedLoanApplication.getStatus().getLocalizedDescription());
        assertEquals(loanApplicationDto.getGuarantorDetail().getGuarantors().size(), adaptedLoanApplication.getCurrentStep().getGuarantorApproveWaiting().getGuarantorsCount());
        assertFalse(adaptedLoanApplication.getCurrentStep().getGuarantorApproveWaiting().getGuarantorsList().stream()
                .anyMatch(loanApplicationGuarantorInfo -> loanApplicationGuarantorInfo.getGuarantorStatus()
                        .equals(LoanApplicationGuarantorStatus.LOAN_APPLICATION_GUARANTOR_STATUS_INIT)));
    }
}