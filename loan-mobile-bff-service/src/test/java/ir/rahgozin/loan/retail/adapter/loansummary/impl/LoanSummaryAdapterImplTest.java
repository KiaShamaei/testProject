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
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.dto.PrimaryLoanSummaryDto;
import ir.rahgozin.loan.retail.service.banneralert.BannerAlertService;
import ir.rahgozin.loan.retail.utils.BannerAlertMockHandler;
import ir.rahgozin.loan.retail.utils.Constants;
import ir.rahgozin.loan.retail.utils.ImageAssetFactoryMockHandler;
import ir.rahgozin.loan.retail.utils.LoanSummaryOverviewMockHandler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.LoanSummary;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;

@SpringJUnitConfig({
    LoanSummaryAdapterImpl.class,
    ImageAssetFactoryMockHandler.class,
    LoanSummaryOverviewMockHandler.class,
    BannerAlertMockHandler.class,
    LoanSummaryMapperImpl.class
})
public class LoanSummaryAdapterImplTest extends BaseUnitTest {
    @MockBean
    private LoanEstablishmentFeignHandler loanEstablishmentFeignHandler;
    @MockBean
    private ImageAssetFactory imageAssetFactory;
    @MockBean
    private GlobalAppInfo globalAppInfo;
    @MockBean
    private BannerAlertService bannerAlertService;
    @MockBean
    private ProtoMapperUtil protoMapperUtil;

    @Autowired
    private LoanSummaryMapper loanSummaryMapper;
    @Autowired
    private LoanSummaryAdapter loanSummaryAdapter;
    @Autowired
    private LoanSummaryOverviewMockHandler loanSummaryOverviewMockHandler;
    @Autowired
    private ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    private BannerAlertMockHandler bannerAlertMockHandler;

    MockedStatic<SecurityUtils> securityUtilsMockedStatic;

    @BeforeEach
    public void beforeEach() {
        securityUtilsMockedStatic = Mockito.mockStatic(SecurityUtils.class);
        Mockito.when(SecurityUtils.getCif())
            .thenReturn("10003333");
    }

    @Test
    void givenCif_whenAdapterCalled_thenReturnLoanSummary() {
        Mockito.when(loanEstablishmentFeignHandler.getLoanSummaryOverviewByCif(any(String.class)))
            .thenReturn(loanSummaryOverviewMockHandler.mockLoanSummaryOverviewDto());
        Mockito.when(globalAppInfo.getWhiteListProductImagePath())
            .thenReturn("products/white-list/");
        Mockito.when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
            .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        Mockito.when(bannerAlertService.generateBannerAlert(any(PrimaryLoanSummaryDto.class)))
            .thenReturn(Optional.ofNullable(bannerAlertMockHandler.mockBannerAlert()));
        LoanSummary loanSummary = loanSummaryAdapter.adaptLoanSummary().get();
        Assertions.assertEquals(String.format(Constants.LOAN_SUMMARY_TITLE, NumberUtil.getFarsiNumber(String.valueOf(loanSummaryOverviewMockHandler.mockLoanSummaryOverviewDto().getInProgressLoansCount()))), loanSummary.getTitle());
        Assertions.assertEquals(generateLoanSummarySubtitle(loanSummaryOverviewMockHandler.mockLoanSummaryOverviewDto().getPrimaryLoanSummaryDto()), loanSummary.getSubtitle());
        Assertions.assertEquals(bannerAlertMockHandler.mockBannerAlert().getLevel(), loanSummary.getAlert().getLevel());
        Assertions.assertEquals(bannerAlertMockHandler.mockBannerAlert().getMessage(), loanSummary.getAlert().getMessage());
    }

    private String generateLoanSummarySubtitle(PrimaryLoanSummaryDto primaryLoanSummaryDto) {
        if (primaryLoanSummaryDto.getArrearsDays() == 0) {
            return String.format(Constants.LOAN_SUMMARY_SUBTITLE_FOR_REMAINING_DAYS,
                BDateTime.fromProto(protoMapperUtil.mapDateTime(primaryLoanSummaryDto.getNextRepaymentDate()), LocaleContextHolder.getLocale()).getDateFormatted().getRelativeFullFormatted());
        } else {
            return String.format(Constants.LOAN_SUMMARY_SUBTITLE_FOR_ARREARS,
                NumberUtil.getFarsiNumber(String.valueOf(primaryLoanSummaryDto.getArrearsDays())));
        }
    }

    @AfterEach
    public void afterEach() {
        securityUtilsMockedStatic.close();
    }
}
