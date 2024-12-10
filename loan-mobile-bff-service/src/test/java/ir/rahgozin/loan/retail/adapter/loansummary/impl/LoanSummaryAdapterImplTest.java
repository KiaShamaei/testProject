package ir.rahgozin.loan.retail.adapter.loansummary.impl;

import com.blubank.commons.types.types.BDateTime;
import com.blubank.commons.types.util.NumberUtil;
import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.retail.adapter.loansummary.LoanSummaryAdapter;
import ir.rahgozin.loan.retail.adapter.loansummary.mapper.LoanSummaryMapper;
import ir.rahgozin.loan.retail.adapter.loansummary.mapper.LoanSummaryMapperImpl;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanEstablishmentFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.dto.PrimaryLoanSummaryDto;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.service.banneralert.BannerAlertService;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.loansummary.LoanSummaryService;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.utils.mockhandler.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.LoanSummary;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@SpringJUnitConfig({
        LoanSummaryAdapterImpl.class,
        ImageAssetFactoryMockHandler.class,
        LoanSummaryOverviewMockHandler.class,
        BannerAlertMockHandler.class,
        LoanSummaryMapperImpl.class,
        BFFConfigurationMockHandler.class,
        ProductMockHandler.class,
})
class LoanSummaryAdapterImplTest extends BaseUnitTest {
    @MockBean
    LoanEstablishmentFeignHandler loanEstablishmentFeignHandler;
    @MockBean
    ImageAssetFactory imageAssetFactory;
    @MockBean
    GlobalAppInfo globalAppInfo;
    @MockBean
    BannerAlertService bannerAlertService;
    @MockBean
    ProtoMapperUtil protoMapperUtil;
    @MockBean
    BFFConfigurationService bffConfigurationService;
    @MockBean
    LoanSummaryService loanSummaryService;
    @MockBean
    ProductService productService;

    @Autowired
    LoanSummaryMapper loanSummaryMapper;
    @Autowired
    LoanSummaryAdapter loanSummaryAdapter;
    @Autowired
    LoanSummaryOverviewMockHandler loanSummaryOverviewMockHandler;
    @Autowired
    ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    BannerAlertMockHandler bannerAlertMockHandler;
    @Autowired
    BFFConfigurationMockHandler bffConfigurationMockHandler;
    @Autowired
    ProductMockHandler productMockHandler;

    MockedStatic<SecurityUtils> securityUtilsMockedStatic;

    @BeforeEach
    void beforeEach() {
        securityUtilsMockedStatic = Mockito.mockStatic(SecurityUtils.class);
        when(SecurityUtils.getCif())
            .thenReturn("10003333");
    }

    @Test
    void givenCif_whenAdapterCalled_thenReturnLoanSummary() {
        when(loanEstablishmentFeignHandler.getLoanSummaryOverviewByCif(any(String.class)))
                .thenReturn(loanSummaryOverviewMockHandler.mockLoanSummaryOverviewDto());
        when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(bannerAlertService.generateBannerAlert(any(PrimaryLoanSummaryDto.class)))
                .thenReturn(Optional.ofNullable(bannerAlertMockHandler.mockBannerAlert()));
        when(bffConfigurationService.getGeneralConfig(any(BFFConfigurationEnum.class)))
                .thenReturn(bffConfigurationMockHandler.mockGeneralConfig(BFFConfigurationEnum.CAN_ACCESS_LOAN_SUMMARY_OVERVIEW_DATA
                        , Boolean.TRUE.toString()));
        when(loanSummaryService.generateLoanSummaryActionButton(eq(true), anyLong(), any()))
                .thenReturn(Optional.of(LoanSummaryMockHandler.mockActionButton()));
        when(productService.getVisibleInListProductCodes())
                .thenReturn(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListTrue());
        LoanSummary loanSummary = loanSummaryAdapter.adaptLoanSummary().get();
        assertEquals(String.format(MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_TITLE), NumberUtil.getFarsiNumber(String.valueOf(loanSummaryOverviewMockHandler.mockLoanSummaryOverviewDto().getInProgressLoansCount()))), loanSummary.getTitle());
        assertEquals(generateLoanSummarySubtitle(loanSummaryOverviewMockHandler.mockLoanSummaryOverviewDto().getPrimaryLoanSummaryDto()), loanSummary.getSubtitle());
        assertEquals(bannerAlertMockHandler.mockBannerAlert().getLevel(), loanSummary.getAlert().getLevel());
        assertEquals(bannerAlertMockHandler.mockBannerAlert().getMessage(), loanSummary.getAlert().getMessage());
    }

    @ParameterizedTest
    @MethodSource("loanSummaryGenerationTestCases")
    void givenCif_whenGetLoanSummaryOverviewByCif_thenReturnLoanSummary(List<PrimaryLoanSummaryDto.RepaymentParticipate> repaymentParticipates,
                                                                        List<String> creditProductCodes, List<String> visibleProductCodes,
                                                                        int inProgressLoansCount, boolean isLoanSummaryPresent) {
        when(loanEstablishmentFeignHandler.getLoanSummaryOverviewByCif(any(String.class)))
                .thenReturn(loanSummaryOverviewMockHandler.mockCustomLoanSummaryOverviewDto(repaymentParticipates, creditProductCodes));
        when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(bannerAlertService.generateBannerAlert(any(PrimaryLoanSummaryDto.class)))
                .thenReturn(Optional.ofNullable(bannerAlertMockHandler.mockBannerAlert()));
        when(bffConfigurationService.getGeneralConfig(any(BFFConfigurationEnum.class)))
                .thenReturn(bffConfigurationMockHandler.mockGeneralConfig(BFFConfigurationEnum.CAN_ACCESS_LOAN_SUMMARY_OVERVIEW_DATA
                        , Boolean.TRUE.toString()));
        when(loanSummaryService.generateLoanSummaryActionButton(eq(true), anyLong(), any()))
                .thenReturn(Optional.of(LoanSummaryMockHandler.mockActionButton()));
        when(productService.getVisibleInListProductCodes())
                .thenReturn(productMockHandler.mockCustomActiveVisibleProductListWithVisibleInLoanListTrue(visibleProductCodes));

        Optional<LoanSummary> loanSummary = loanSummaryAdapter.adaptLoanSummary();

        if (isLoanSummaryPresent) {
            assertEquals(loanSummary.get().getLoansCount(), inProgressLoansCount);
            assertEquals(loanSummary.get().getIconsCount(), inProgressLoansCount);
        } else {
            assertTrue(loanSummary.isEmpty());
        }
    }

    static Stream<Arguments> loanSummaryGenerationTestCases() {
        return Stream.of(
                Arguments.of(List.of(PrimaryLoanSummaryDto.RepaymentParticipate.SYSTEM, PrimaryLoanSummaryDto.RepaymentParticipate.SELF), // repaymentParticipates
                        List.of("10", "20"),// creditProductCodes
                        List.of("10", "20"),// visibleProductCodes
                        2, //inProgressLoansCount
                        true), //isLoanSummaryPresent
                Arguments.of(List.of(PrimaryLoanSummaryDto.RepaymentParticipate.SYSTEM, PrimaryLoanSummaryDto.RepaymentParticipate.PANEL),
                        List.of("10", "20"),
                        List.of("10", "30"),
                        1,
                        true),
                Arguments.of(List.of(PrimaryLoanSummaryDto.RepaymentParticipate.SYSTEM, PrimaryLoanSummaryDto.RepaymentParticipate.PANEL),
                        List.of("10", "20"),
                        List.of("30", "40"),
                        0,
                        false),
                Arguments.of(List.of(PrimaryLoanSummaryDto.RepaymentParticipate.SELF, PrimaryLoanSummaryDto.RepaymentParticipate.PANEL),
                        List.of("10", "20"),
                        List.of("30", "40"),
                        0,
                        false),
                Arguments.of(List.of(PrimaryLoanSummaryDto.RepaymentParticipate.SELF, PrimaryLoanSummaryDto.RepaymentParticipate.PANEL),
                        List.of("10"),
                        List.of("20"),
                        0,
                        false),
                Arguments.of(List.of(PrimaryLoanSummaryDto.RepaymentParticipate.SYSTEM),
                        List.of("10"),
                        List.of("20"),
                        0,
                        false)
        );
    }


    private String generateLoanSummarySubtitle(PrimaryLoanSummaryDto primaryLoanSummaryDto) {
        if (primaryLoanSummaryDto.getArrearsDays() == 0) {
            return String.format(MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_SUBTITLE_FOR_REMAINING_DAYS),
                    BDateTime.fromProto(protoMapperUtil.mapDateTime(primaryLoanSummaryDto.getNextRepaymentDate()), LocaleContextHolder.getLocale()).getDateFormatted().getRelativeFullFormatted());
        } else {
            return String.format(MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_SUBTITLE_FOR_ARREARS),
                    NumberUtil.getFarsiNumber(String.valueOf(primaryLoanSummaryDto.getArrearsDays())));
        }
    }

    @AfterEach
    public void afterEach() {
        securityUtilsMockedStatic.close();
    }
}
