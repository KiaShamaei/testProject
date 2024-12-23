package ir.rahgozin.loan.retail.service.loanapplicationinquiry.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.retail.adapter.loan.impl.LoanAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loan.mapper.LoanMapperImpl;
import ir.rahgozin.loan.retail.adapter.loanapplication.impl.LoanApplicationAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loanapplication.mapper.LoanApplicationMapperImpl;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.client.account.AccountFeignHandler;
import ir.rahgozin.loan.retail.client.config.ConfigFeignHandler;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanEstablishmentFeignHandler;
import ir.rahgozin.loan.retail.client.loanorigination.LoanOriginationFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.ProtoMathUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.PrimaryLoanSummaryDto;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.enumuration.SectionType;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapperImpl;
import ir.rahgozin.loan.retail.repository.hint.HintProfileRepository;
import ir.rahgozin.loan.retail.repository.hint.HintRepository;
import ir.rahgozin.loan.retail.service.banneralert.BannerAlertService;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.hint.impl.HintProfileServiceImpl;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.loanapplicationinquiry.LoanApplicationInquiryService;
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
import solutions.saman.bluebank.LoanApplicationStatus;
import solutions.saman.bluebank.services.LoanApplicationListArchiveRequest;
import solutions.saman.bluebank.services.LoanApplicationListArchiveResponse;

import java.util.List;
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
        HintMapperImpl.class,
        HintProfileServiceImpl.class,
        AccountMockHandler.class,
        BFFConfigurationMockHandler.class,
        ImageAssetFactoryMockHandler.class,
        LoanApplicationMockHandler.class,
        LoanApplicationMapperImpl.class,
        LoanAdapterImpl.class,
        LoanMapperImpl.class,
        ProtoMapperUtilImpl.class,
        ImageAssetFactoryMockHandler.class,
        BannerAlertMockHandler.class,
        LoanSummaryMockHandler.class,
        GetConfigDtoMockHandler.class,
        ProtoMathUtil.class,
        StringMapperUtilImpl.class,
        LoanSummaryServiceMapperImpl.class,
        GuarantorMapperImpl.class
})
class LoanApplicationInquiryServiceImplTest extends BaseUnitTest {
    @Autowired
    LoanApplicationInquiryService loanApplicationInquiryService;
    @Autowired
    AccountMockHandler accountMockHandler;
    @Autowired
    LoanSummaryMockHandler loanSummaryMockHandler;
    @MockBean
    AccountFeignHandler accountFeignHandler;
    @MockBean
    LoanEstablishmentFeignHandler loanEstablishmentFeignHandler;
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
        when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        Mockito.when(loanOriginationFeignHandler.getInProgressLoanApplicationsByCif(any(String.class)))
                .thenReturn(loanApplicationMockHandler.mockGetLoanApplicationDto());
        when(bannerAlertService.generateBannerAlert(any(PrimaryLoanSummaryDto.class)))
                .thenReturn(Optional.ofNullable(bannerAlertMockHandler.mockBannerAlert()));
        when(loanOriginationFeignHandler.getArchivedLoanApplicationsByCif(anyString()))
                .thenReturn(loanApplicationMockHandler.mockGetLoanApplicationDto());
    }

    @Test
    void givenLoanApplicationListArchiveRequest_whenLoanApplicationListArchiveStatusAreWaitingForSign_thenReturnEmptyLoanApplicationList() {
        LoanApplicationListArchiveRequest request = LoanApplicationListArchiveRequest.getDefaultInstance();

        LoanApplicationListArchiveResponse loanApplicationListArchiveResponse = loanApplicationInquiryService.archiveLoanApplicationInquiry(request);

        assertTrue(loanApplicationListArchiveResponse.getLoansList().isEmpty());
    }

    @Test
    void givenLoanApplicationListArchiveRequest_whenLoanApplicationListArchiveStatusAreInquiryExpired_thenReturnEmptyLoanApplicationList() {
        LoanApplicationListArchiveRequest request = LoanApplicationListArchiveRequest.getDefaultInstance();
        List<GetLoanApplicationDto> loanApplicationDtos = loanApplicationMockHandler.mockGetLoanApplicationDto();
        loanApplicationDtos.get(0).setLoanApplicationStatus(GetLoanApplicationDto.Status.APPLICATION_EXPIRED);
        when(loanOriginationFeignHandler.getArchivedLoanApplicationsByCif(anyString()))
                .thenReturn(loanApplicationDtos);
        when(productService.getByCode(any()))
                .thenReturn(productMockHandler.mockProduct(SectionType.PRIMARY));
        LoanApplicationListArchiveResponse loanApplicationListArchiveResponse = loanApplicationInquiryService.archiveLoanApplicationInquiry(request);
        assertFalse(loanApplicationListArchiveResponse.getLoansList().isEmpty());
        assertEquals(LoanApplicationStatus.LOAN_APPLICATION_STATUS_EXPIRED, loanApplicationListArchiveResponse.getLoansList().get(0).getStatus().getRawValue());
    }

    @Test
    void givenLoanApplicationListArchiveRequest_whenLoanApplicationListArchiveStatusAreInquiryCanceled_thenReturnEmptyLoanApplicationList() {
        LoanApplicationListArchiveRequest request = LoanApplicationListArchiveRequest.getDefaultInstance();
        List<GetLoanApplicationDto> loanApplicationDtos = loanApplicationMockHandler.mockGetLoanApplicationDto();
        loanApplicationDtos.get(0).setLoanApplicationStatus(GetLoanApplicationDto.Status.APPLICATION_CANCELED);
        when(loanOriginationFeignHandler.getArchivedLoanApplicationsByCif(anyString()))
                .thenReturn(loanApplicationDtos);
        when(productService.getByCode(any()))
                .thenReturn(productMockHandler.mockProduct(SectionType.PRIMARY));
        LoanApplicationListArchiveResponse loanApplicationListArchiveResponse = loanApplicationInquiryService.archiveLoanApplicationInquiry(request);
        assertFalse(loanApplicationListArchiveResponse.getLoansList().isEmpty());
        assertEquals(LoanApplicationStatus.LOAN_APPLICATION_STATUS_WITHDRAWN, loanApplicationListArchiveResponse.getLoansList().get(0).getStatus().getRawValue());
    }

    @AfterEach
    public void afterEach() {
        securityUtilsMockedStatic.close();
    }
}