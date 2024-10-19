package ir.rahgozin.loan.retail.service.loaninquiry.impl;

import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.retail.adapter.loan.impl.LoanAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loan.mapper.LoanMapperImpl;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanEstablishmentFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.retail.model.dto.PrimaryLoanSummaryDto;
import ir.rahgozin.loan.retail.service.app.AppManagementService;
import ir.rahgozin.loan.retail.service.banneralert.BannerAlertService;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.loaninquiry.LoanInquiryService;
import ir.rahgozin.loan.retail.service.loansummary.impl.LoanSummaryServiceImpl;
import ir.rahgozin.loan.retail.service.loansummary.mapper.LoanSummaryServiceMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.utils.mockhandler.BannerAlertMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ImageAssetFactoryMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.LoanSummaryMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ProductMockHandler;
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
import solutions.saman.bluebank.AccountNumber;
import solutions.saman.bluebank.LoanQuery;
import solutions.saman.bluebank.services.LoanListActiveRequest;
import solutions.saman.bluebank.services.LoanListActiveResponse;
import solutions.saman.bluebank.services.LoanListArchiveRequest;
import solutions.saman.bluebank.services.LoanListArchiveResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        LoanSummaryServiceImpl.class,
        LoanInquiryServiceImpl.class,
        ProductMockHandler.class,
        LoanAdapterImpl.class,
        LoanMapperImpl.class,
        ProtoMapperUtilImpl.class,
        ImageAssetFactoryMockHandler.class,
        BannerAlertMockHandler.class,
        LoanSummaryMockHandler.class,
        LoanSummaryServiceMapperImpl.class
})
class LoanInquiryServiceImplTest extends BaseUnitTest {
    @Autowired
    LoanInquiryService loanInquiryService;
    @Autowired
    ProductMockHandler productMockHandler;
    @Autowired
    ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    LoanSummaryMockHandler loanSummaryMockHandler;
    @Autowired
    BannerAlertMockHandler bannerAlertMockHandler;
    @MockBean
    AppManagementService appManagementService;
    @MockBean
    LoanEstablishmentFeignHandler loanEstablishmentFeignHandler;
    @MockBean
    ProductService productService;
    @MockBean
    ImageAssetFactory imageAssetFactory;
    @MockBean
    GlobalAppInfo globalAppInfo;
    @MockBean
    BannerAlertService bannerAlertService;
    @MockBean
    BFFConfigurationService bffConfigurationService;

    MockedStatic<SecurityUtils> securityUtilsMockedStatic;


    @BeforeEach
    void setUp() {
        securityUtilsMockedStatic = Mockito.mockStatic(SecurityUtils.class);
        when(SecurityUtils.getCif())
                .thenReturn("10003333");
        when(productService.getAllVisibleProductsByActiveSectionTypes(any()))
                .thenReturn(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListFalseAndWhiteList());
        when(appManagementService.getVersionFormatted(any()))
                .thenReturn("1.1.1");
        when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        when(globalAppInfo.getGrayListProductImagePath())
                .thenReturn("products/gray-list/");
        when(bannerAlertService.generateBannerAlert(any(PrimaryLoanSummaryDto.class)))
                .thenReturn(Optional.ofNullable(bannerAlertMockHandler.mockBannerAlert()));
        when(loanEstablishmentFeignHandler.getInProgressLoanSummaryByCif(any(String.class)))
                .thenReturn(loanSummaryMockHandler.mockLoanSummaries());
        when(loanEstablishmentFeignHandler.getLoanSummary(any(String.class)))
                .thenReturn(Optional.ofNullable(loanSummaryMockHandler.mockLoanSummaries().get(0)));
    }

    @Test
    void givenEmptyLoanListActiveRequest_whenGetInProgressLoanSummaryIsNotEmpty_thenReturnNotEmptyLoanSummaryList() {
        LoanListActiveRequest request = LoanListActiveRequest.getDefaultInstance();

        Mockito.when(productService.getVisibleInListProductCodes())
                .thenReturn(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListTrue());

        LoanListActiveResponse loanListActiveResponse = loanInquiryService.activeLoanInquiry(request);

        assertFalse(loanListActiveResponse.getLoansList().isEmpty());
    }

    @Test
    void givenLoanListActiveRequestContainsIds_whenGetInProgressLoanSummaryIsNotEmpty_thenReturnNotEmptyLoanSummaryList() {
        LoanListActiveRequest request = LoanListActiveRequest.newBuilder()
                .setLoanQuery(LoanQuery.newBuilder()
                        .addIds(AccountNumber.newBuilder()
                                .setRawValue("611812341234122322")
                                .build())
                        .build())
                .build();
        Mockito.when(productService.getVisibleInListProductCodes())
                .thenReturn(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListTrue());

        LoanListActiveResponse loanListActiveResponse = loanInquiryService.activeLoanInquiry(request);

        assertFalse(loanListActiveResponse.getLoansList().isEmpty());
    }

    @Test
    void givenLoanListActiveRequest_whenGetInProgressLoanSummaryIsNotEmptyWithoutSelfRepaymentParticipateAndDifferentProductCode_thenReturnEmptyLoanSummaryList() {
        LoanListActiveRequest request = LoanListActiveRequest.getDefaultInstance();
        List<LoanSummaryDto> loanSummaryDtos = loanSummaryMockHandler.mockLoanSummaries();
        loanSummaryDtos.get(0).setRepaymentParticipates(List.of(LoanSummaryDto.RepaymentParticipate.ORGANIZATION));
        loanSummaryDtos.get(0).setCreditProductCode("123");
        when(loanEstablishmentFeignHandler.getInProgressLoanSummaryByCif(any(String.class)))
                .thenReturn(loanSummaryDtos);
        Mockito.when(productService.getVisibleInListProductCodes())
                .thenReturn(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListTrue());

        LoanListActiveResponse loanListActiveResponse = loanInquiryService.activeLoanInquiry(request);

        assertTrue(loanListActiveResponse.getLoansList().isEmpty());
    }

    @Test
    void givenLoanListActiveRequest_whenGetInProgressLoanSummaryIsNotEmptyWithSelfRepaymentParticipateAndDifferentProductCode_thenReturnEmptyLoanSummaryList() {
        LoanListActiveRequest request = LoanListActiveRequest.getDefaultInstance();
        List<LoanSummaryDto> loanSummaryDtos = loanSummaryMockHandler.mockLoanSummaries();
        loanSummaryDtos.get(0).setRepaymentParticipates(List.of(LoanSummaryDto.RepaymentParticipate.SELF));
        loanSummaryDtos.get(0).setCreditProductCode("123");
        when(loanEstablishmentFeignHandler.getInProgressLoanSummaryByCif(any(String.class)))
                .thenReturn(loanSummaryDtos);
        Mockito.when(productService.getVisibleInListProductCodes())
                .thenReturn(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListTrue());

        LoanListActiveResponse loanListActiveResponse = loanInquiryService.activeLoanInquiry(request);

        assertFalse(loanListActiveResponse.getLoansList().isEmpty());
        assertEquals(loanSummaryDtos.get(0).getCurrentUnpaidRepaymentAmount().toString(), loanListActiveResponse.getLoansList().get(0).getAmounts().getActualRepaymentAmount().getValue().getRawValue());
    }

    @Test
    void givenLoanListActiveRequest_whenGetInProgressLoanSummaryIsNotEmptyWithSelfRepaymentParticipateAndDifferentProductCodeAndNextRepaymentDateIsToday_thenReturnEmptyLoanSummaryList() {
        LoanListActiveRequest request = LoanListActiveRequest.getDefaultInstance();
        List<LoanSummaryDto> loanSummaryDtos = loanSummaryMockHandler.mockLoanSummaries();
        loanSummaryDtos.get(0).setRepaymentParticipates(List.of(LoanSummaryDto.RepaymentParticipate.SELF));
        loanSummaryDtos.get(0).setCreditProductCode("123");
        loanSummaryDtos.get(0).setTotalOverdueAmount(BigDecimal.valueOf(2_000_000));
        when(loanEstablishmentFeignHandler.getInProgressLoanSummaryByCif(any(String.class)))
                .thenReturn(loanSummaryDtos);
        Mockito.when(productService.getVisibleInListProductCodes())
                .thenReturn(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListTrue());

        LoanListActiveResponse loanListActiveResponse = loanInquiryService.activeLoanInquiry(request);

        assertFalse(loanListActiveResponse.getLoansList().isEmpty());
        assertEquals(loanSummaryDtos.get(0).getCurrentUnpaidRepaymentAmount().add(loanSummaryDtos.get(0).getTotalOverdueAmount()).toString(), loanListActiveResponse.getLoansList().get(0).getAmounts().getActualRepaymentAmount().getValue().getRawValue());
    }

    @Test
    void givenLoanListActiveRequest_whenGetArchivedLoanSummaryIsNotEmptyWithEstablishedStatus_thenReturnEmptyLoanSummaryList() {
        List<LoanSummaryDto> loanSummaryDtos = loanSummaryMockHandler.mockLoanSummaries();

        when(loanEstablishmentFeignHandler.getArchivedLoanSummaryByCif(any(String.class)))
                .thenReturn(loanSummaryDtos);

        LoanListArchiveRequest request = LoanListArchiveRequest.getDefaultInstance();
        LoanListArchiveResponse loanListArchiveResponse = loanInquiryService.archivedLoanInquiry(request);

        assertTrue(loanListArchiveResponse.getLoansList().isEmpty());
    }

    @Test
    void givenLoanListActiveRequest_whenGetArchivedLoanSummaryIsNotEmptyWithSettledStatus_thenReturnNotEmptyLoanSummaryList() {
        List<LoanSummaryDto> loanSummaryDtos = loanSummaryMockHandler.mockLoanSummaries();
        loanSummaryDtos.get(0).setStatus(LoanSummaryDto.Status.SETTLED);
        loanSummaryDtos.get(0).setNextRepaymentDate(CurrentDateUtils.getCurrentLocalDate().minusDays(1));
        loanSummaryDtos.get(0).setTotalOverdueAmount(new BigDecimal(10_000_000));
        when(loanEstablishmentFeignHandler.getArchivedLoanSummaryByCif(any(String.class)))
                .thenReturn(loanSummaryDtos);

        LoanListArchiveRequest request = LoanListArchiveRequest.getDefaultInstance();
        LoanListArchiveResponse loanListArchiveResponse = loanInquiryService.archivedLoanInquiry(request);

        assertFalse(loanListArchiveResponse.getLoansList().isEmpty());
        assertEquals(loanSummaryDtos.get(0).getTotalOverdueAmount().toString(), loanListArchiveResponse.getLoansList().get(0).getAmounts().getActualRepaymentAmount().getValue().getRawValue());
    }

    @AfterEach
    public void afterEach() {
        securityUtilsMockedStatic.close();
    }
}

