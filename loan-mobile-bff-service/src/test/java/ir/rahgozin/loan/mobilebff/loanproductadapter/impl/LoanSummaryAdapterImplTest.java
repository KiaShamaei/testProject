package ir.rahgozin.loan.mobilebff.loanproductadapter.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.InstallmentSummaryDto;
import ir.rahgozin.loan.loaninterface.establishment.port.LoanEstablishmentService;
import ir.rahgozin.loan.mobilebff.adapter.loansummary.LoanSummaryAdapter;
import ir.rahgozin.loan.mobilebff.adapter.loansummary.impl.LoanSummaryAdapterImpl;
import ir.rahgozin.loan.mobilebff.adapter.loansummary.mapper.LoanSummaryMapper;
import ir.rahgozin.loan.mobilebff.adapter.loansummary.mapper.LoanSummaryMapperImpl;
import ir.rahgozin.loan.mobilebff.base.BaseUnitTest;
import ir.rahgozin.loan.mobilebff.service.banneralert.BannerAlertService;
import ir.rahgozin.loan.mobilebff.utils.*;
import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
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
    private LoanEstablishmentService loanEstablishmentService;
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
        Mockito.when(loanEstablishmentService.getLoanSummaryOverviewByCif(any(String.class)))
                .thenReturn(loanSummaryOverviewMockHandler.mockLoanSummaryOverviewDto());
        Mockito.when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        Mockito.when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        Mockito.when(bannerAlertService.generateBannerAlert(any(InstallmentSummaryDto.class)))
                .thenReturn(Optional.ofNullable(bannerAlertMockHandler.mockBannerAlert()));
        LoanSummary loanSummary = loanSummaryAdapter.adaptLoanSummary().get();
        Assertions.assertEquals("شما ۲ وام در جریان دارید", loanSummary.getTitle());
        Assertions.assertEquals("روز های تاخیر: ۵ روز", loanSummary.getSubtitle());
        Assertions.assertEquals(bannerAlertMockHandler.mockBannerAlert().getLevel(), loanSummary.getAlert().getLevel());
        Assertions.assertEquals(bannerAlertMockHandler.mockBannerAlert().getMessage(), loanSummary.getAlert().getMessage());
    }

    @AfterEach
    public void afterEach() {
        securityUtilsMockedStatic.close();
    }
}
