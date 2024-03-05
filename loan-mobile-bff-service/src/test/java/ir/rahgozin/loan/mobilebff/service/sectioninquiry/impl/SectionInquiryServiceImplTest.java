package ir.rahgozin.loan.mobilebff.service.sectioninquiry.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.mobilebff.adapter.loanapplication.LoanApplicationAdapter;
import ir.rahgozin.loan.mobilebff.adapter.loanapplication.impl.LoanApplicationAdapterImpl;
import ir.rahgozin.loan.mobilebff.adapter.loanapplication.mapper.LoanApplicationMapper;
import ir.rahgozin.loan.mobilebff.adapter.loanapplication.mapper.LoanApplicationMapperImpl;
import ir.rahgozin.loan.mobilebff.adapter.loanbanner.LoanBannerAdapter;
import ir.rahgozin.loan.mobilebff.adapter.loanproduct.LoanProductAdapter;
import ir.rahgozin.loan.mobilebff.adapter.loanproduct.impl.LoanProductAdapterImpl;
import ir.rahgozin.loan.mobilebff.adapter.loanproduct.mapper.LoanProductMapper;
import ir.rahgozin.loan.mobilebff.adapter.loanproduct.mapper.LoanProductMapperImpl;
import ir.rahgozin.loan.mobilebff.adapter.loansummary.LoanSummaryAdapter;
import ir.rahgozin.loan.mobilebff.base.BaseUnitTest;
import ir.rahgozin.loan.mobilebff.client.account.AccountService;
import ir.rahgozin.loan.mobilebff.client.config.ConfigService;
import ir.rahgozin.loan.mobilebff.client.loanestablishment.LoanEstablishmentService;
import ir.rahgozin.loan.mobilebff.client.loanonboarding.ProductOnboardingService;
import ir.rahgozin.loan.mobilebff.client.loanorigination.LoanOriginationService;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.PlaceHolderUtil;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.ProtoMathUtil;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping.StringMapperUtil;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping.StringMapperUtilImpl;
import ir.rahgozin.loan.mobilebff.service.app.AppManagementService;
import ir.rahgozin.loan.mobilebff.service.banner.BannerService;
import ir.rahgozin.loan.mobilebff.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.mobilebff.service.loanapplication.LoanApplicationValidationService;
import ir.rahgozin.loan.mobilebff.service.loanapplication.impl.LoanApplicationValidationServiceImpl;
import ir.rahgozin.loan.mobilebff.service.product.ProductService;
import ir.rahgozin.loan.mobilebff.service.product.ProductStatusService;
import ir.rahgozin.loan.mobilebff.service.product.impl.ProductStatusServiceImpl;
import ir.rahgozin.loan.mobilebff.service.productgraylist.ProductGrayListManagementService;
import ir.rahgozin.loan.mobilebff.service.productgraylist.ProductGrayListService;
import ir.rahgozin.loan.mobilebff.service.productgraylist.impl.ProductGrayListManagementServiceImpl;
import ir.rahgozin.loan.mobilebff.service.section.SectionService;
import ir.rahgozin.loan.mobilebff.service.sectioninquiry.SectionInquiryService;
import ir.rahgozin.loan.mobilebff.utils.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.services.GetSectionsResponse;

import static org.mockito.ArgumentMatchers.any;

@SpringJUnitConfig({
        SectionInquiryServiceImpl.class,
        SectionMockHandler.class,
        ProductMockHandler.class,
        LoanApplicationMockHandler.class,
        LoanApplicationValidationServiceImpl.class,
        LoanApplicationAdapterImpl.class,
        ProductStatusServiceImpl.class,
        ProductGrayListManagementServiceImpl.class,
        GetConfigDtoMockHandler.class,
        LoanApplicationMapperImpl.class,
        ProtoMapperUtilImpl.class,
        ProtoMathUtil.class,
        StringMapperUtilImpl.class,
        ImageAssetFactoryMockHandler.class,
        LoanProductAdapterImpl.class,
        PlaceHolderUtil.class,
        LoanProductMapperImpl.class,
        BFFConfigurationMockHandler.class,
        HintMockHandler.class
})
public class SectionInquiryServiceImplTest extends BaseUnitTest {
    @MockBean
    private AppManagementService appManagementService;
    @MockBean
    private SectionService sectionService;
    @MockBean
    private ProductService productService;
    @MockBean
    private LoanOriginationService loanOriginationService;
    @MockBean
    private ProductOnboardingService productOnboardingService;
    @MockBean
    private BannerService bannerService;
    @MockBean
    private LoanSummaryAdapter loanSummaryAdapter;
    @MockBean
    private BFFConfigurationService bffConfigurationService;
    @MockBean
    private LoanBannerAdapter loanBannerAdapter;
    @MockBean
    private AccountService accountService;
    @MockBean
    private LoanEstablishmentService loanEstablishmentService;
    @MockBean
    private ConfigService configService;
    @MockBean
    private ImageAssetFactory imageAssetFactory;
    @MockBean
    private GlobalAppInfo globalAppInfo;
    @MockBean
    private ProductGrayListService productGrayListService;

    @Autowired
    private PlaceHolderUtil placeHolderUtil;
    @Autowired
    private LoanProductMapper loanProductMapper;
    @Autowired
    private LoanProductAdapter loanProductAdapter;
    @Autowired
    private ProtoMapperUtil protoMapperUtil;
    @Autowired
    private ProtoMathUtil protoMathUtil;
    @Autowired
    private StringMapperUtil stringMapperUtil;
    @Autowired
    private LoanApplicationMapper mapper;
    @Autowired
    private ProductGrayListManagementService productGrayListManagementService;
    @Autowired
    private ProductStatusService productStatusService;
    @Autowired
    private LoanApplicationValidationService loanApplicationValidationService;
    @Autowired
    private LoanApplicationAdapter loanApplicationAdapter;
    @Autowired
    private SectionInquiryService sectionInquiryService;
    @Autowired
    private SectionMockHandler sectionMockHandler;
    @Autowired
    private ProductMockHandler productMockHandler;
    @Autowired
    private LoanApplicationMockHandler loanApplicationMockHandler;
    @Autowired
    private GetConfigDtoMockHandler getConfigDtoMockHandler;
    @Autowired
    private ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    private BFFConfigurationMockHandler bffConfigurationMockHandler;
    @Autowired
    private HintMockHandler hintMockHandler;

    MockedStatic<SecurityUtils> securityUtilsMockedStatic;

    @BeforeEach
    public void beforeEach() {
        securityUtilsMockedStatic = Mockito.mockStatic(SecurityUtils.class);
        Mockito.when(SecurityUtils.getCif())
                .thenReturn("10003333");

        Mockito.when(appManagementService.getVersionFormatted(any()))
                .thenReturn("1.1.1");
        Mockito.when(sectionService.getActiveSections())
                .thenReturn(sectionMockHandler.mockActiveSectionList());
        Mockito.when(productService.getByCode(any()))
                .thenReturn(productMockHandler.mockProductForInstallmentType());
        Mockito.when(loanOriginationService.getInProgressLoanApplicationsByCif(any(String.class)))
                .thenReturn(loanApplicationMockHandler.mockGetLoanApplicationDto());
        Mockito.when(configService.isDigitalSignatureRequired(any(String.class)))
                .thenReturn(getConfigDtoMockHandler.mockGetConfigDto());
        Mockito.when(bffConfigurationService.getGeneralConfig(any()))
                .thenReturn(bffConfigurationMockHandler.mockBFFConfigurationForDEFAULT_PRODUCT_ACTION_URI());
        Mockito.when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
    }

    @Test
    void givenRequestContext_whenSectionInquiryServiceCalled_thenReturnGetSectionsResponseForVisibleInLoanListTrue() {
        Mockito.when(productService.getAllVisibleProductsByActiveSectionTypes(any()))
                .thenReturn(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListTrue());
        Mockito.when(productOnboardingService.getProductStatus(any(String.class), any()))
                .thenReturn(productMockHandler.mockProductStatusDtoList());
        Mockito.when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");

        GetSectionsResponse getSectionsResponse = sectionInquiryService.sectionInquiry(null);

        Assertions.assertEquals(sectionMockHandler.mockActiveSectionList().get(0).getTitle(), getSectionsResponse.getSections(0).getTitle());
        Assertions.assertEquals(sectionMockHandler.mockActiveSectionList().get(0).getType().ordinal(), getSectionsResponse.getSections(0).getSectionType().ordinal());
        Assertions.assertEquals(loanApplicationMockHandler.mockGetLoanApplicationDto().get(0).getLoanApplicationReference(), getSectionsResponse.getSections(0).getItems(0).getLoanApplication().getId());
        Assertions.assertEquals(loanApplicationMockHandler.mockGetLoanApplicationDto().get(0).getCreditProductCode(), getSectionsResponse.getSections(0).getItems(0).getLoanApplication().getProduct().getId());
        Assertions.assertEquals(loanApplicationMockHandler.mockGetLoanApplicationDto().get(0).getCreditProductName(), getSectionsResponse.getSections(0).getItems(0).getLoanApplication().getProduct().getName());
        Assertions.assertEquals(loanApplicationMockHandler.mockGetLoanApplicationDto().get(0).getInterestRate().doubleValue(), getSectionsResponse.getSections(0).getItems(0).getLoanApplication().getProduct().getInterestRate().getRawValue());
        Assertions.assertEquals(Constants.PRIMARY_LOAN_APPLICATION_STATUS_WAITING_FOR_SIGN_V2, getSectionsResponse.getSections(0).getItems(0).getLoanApplication().getStatus().getLocalizedDescription());
        Assertions.assertEquals(loanApplicationMockHandler.mockGetLoanApplicationDto().get(0).getLoanPrincipalAmount().toString(), getSectionsResponse.getSections(0).getItems(0).getLoanApplication().getPrincipalAmount().getValue().getRawValue());

        Assertions.assertEquals(sectionMockHandler.mockActiveSectionList().get(1).getTitle(), getSectionsResponse.getSections(1).getTitle());
        Assertions.assertEquals(sectionMockHandler.mockActiveSectionList().get(1).getType().ordinal(), getSectionsResponse.getSections(1).getSectionType().ordinal());
        Assertions.assertEquals(loanApplicationMockHandler.mockGetLoanApplicationDto().get(1).getLoanApplicationReference(), getSectionsResponse.getSections(1).getItems(0).getLoanApplication().getId());
        Assertions.assertEquals(loanApplicationMockHandler.mockGetLoanApplicationDto().get(1).getCreditProductCode(), getSectionsResponse.getSections(1).getItems(0).getLoanApplication().getProduct().getId());
        Assertions.assertEquals(loanApplicationMockHandler.mockGetLoanApplicationDto().get(1).getCreditProductName(), getSectionsResponse.getSections(1).getItems(0).getLoanApplication().getProduct().getName());
        Assertions.assertEquals(loanApplicationMockHandler.mockGetLoanApplicationDto().get(1).getInterestRate().doubleValue(), getSectionsResponse.getSections(1).getItems(0).getLoanApplication().getProduct().getInterestRate().getRawValue());
        Assertions.assertEquals(Constants.SECONDARY_LOAN_APPLICATION_STATUS_WAITING_FOR_SIGN_V2, getSectionsResponse.getSections(1).getItems(0).getLoanApplication().getStatus().getLocalizedDescription());
        Assertions.assertEquals(loanApplicationMockHandler.mockGetLoanApplicationDto().get(1).getLoanPrincipalAmount().toString(), getSectionsResponse.getSections(1).getItems(0).getLoanApplication().getPrincipalAmount().getValue().getRawValue());
    }

    @Test
    void givenRequestContext_whenSectionInquiryServiceCalled_thenReturnGetSectionsResponseForWhiteList() {
        Mockito.when(productService.getAllVisibleProductsByActiveSectionTypes(any()))
                .thenReturn(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListFalseAndWhiteList());
        Mockito.when(productOnboardingService.getProductStatus(any(String.class), any()))
                .thenReturn(productMockHandler.mockProductStatusDtoListForWhiteList());
        Mockito.when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        Mockito.when(productService.getProductHints(any(String.class)))
                .thenReturn(hintMockHandler.mockHintList());

        GetSectionsResponse getSectionsResponse = sectionInquiryService.sectionInquiry(null);

        Assertions.assertEquals(sectionMockHandler.mockActiveSectionList().get(0).getTitle(), getSectionsResponse.getSections(0).getTitle());
        Assertions.assertEquals(sectionMockHandler.mockActiveSectionList().get(0).getType().ordinal(), getSectionsResponse.getSections(0).getSectionType().ordinal());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForWhiteList().get(0).getCode(), getSectionsResponse.getSections(0).getItems(0).getLoanProduct().getId());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForWhiteList().get(0).getName(), getSectionsResponse.getSections(0).getItems(0).getLoanProduct().getName());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForWhiteList().get(0).getMaxAmount().toString(), getSectionsResponse.getSections(0).getItems(0).getLoanProduct().getMaximumAmount().getValue().getRawValue());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForWhiteList().get(0).getMaxInstallmentCount(), getSectionsResponse.getSections(0).getItems(0).getLoanProduct().getMaximumInstallments());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForWhiteList().get(0).getInterestRate().doubleValue(), getSectionsResponse.getSections(0).getItems(0).getLoanProduct().getInterestRate().getRawValue());
        Assertions.assertEquals(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListFalseAndWhiteList().get(0).getProperties().get(0).getValue(), getSectionsResponse.getSections(0).getItems(0).getLoanProduct().getProperties(0).getValue());
        Assertions.assertEquals(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListFalseAndWhiteList().get(0).getProperties().get(0).getValueType().ordinal(), getSectionsResponse.getSections(0).getItems(0).getLoanProduct().getProperties(0).getType().ordinal());
        Assertions.assertEquals(hintMockHandler.mockHintList().get(0).getMessage(), getSectionsResponse.getSections(0).getItems(0).getLoanProduct().getHint().getMessage());

        Assertions.assertEquals(sectionMockHandler.mockActiveSectionList().get(1).getTitle(), getSectionsResponse.getSections(1).getTitle());
        Assertions.assertEquals(sectionMockHandler.mockActiveSectionList().get(1).getType().ordinal(), getSectionsResponse.getSections(1).getSectionType().ordinal());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForWhiteList().get(1).getCode(), getSectionsResponse.getSections(1).getItems(0).getLoanProduct().getId());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForWhiteList().get(1).getName(), getSectionsResponse.getSections(1).getItems(0).getLoanProduct().getName());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForWhiteList().get(1).getMaxAmount().toString(), getSectionsResponse.getSections(1).getItems(0).getLoanProduct().getMaximumAmount().getValue().getRawValue());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForWhiteList().get(1).getMaxInstallmentCount(), getSectionsResponse.getSections(1).getItems(0).getLoanProduct().getMaximumInstallments());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForWhiteList().get(1).getInterestRate().doubleValue(), getSectionsResponse.getSections(1).getItems(0).getLoanProduct().getInterestRate().getRawValue());
        Assertions.assertEquals(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListFalseAndWhiteList().get(1).getProperties().get(0).getValue(), getSectionsResponse.getSections(1).getItems(0).getLoanProduct().getProperties(0).getValue());
        Assertions.assertEquals(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListFalseAndWhiteList().get(1).getProperties().get(0).getValueType().ordinal(), getSectionsResponse.getSections(1).getItems(0).getLoanProduct().getProperties(0).getType().ordinal());
        Assertions.assertEquals(hintMockHandler.mockHintList().get(0).getMessage(), getSectionsResponse.getSections(1).getItems(0).getLoanProduct().getHint().getMessage());
    }

    @Test
    void givenRequestContext_whenSectionInquiryServiceCalled_thenReturnGetSectionsResponseForGrayList() {
        Mockito.when(productService.getAllVisibleProductsByActiveSectionTypes(any()))
                .thenReturn(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListFalseAndGrayList());
        Mockito.when(productOnboardingService.getProductStatus(any(String.class), any()))
                .thenReturn(productMockHandler.mockProductStatusDtoListForGrayList());
        Mockito.when(globalAppInfo.getGrayListProductImagePath())
                .thenReturn("products/gray-list/");
        Mockito.when(productService.getProductHints(any(String.class)))
                .thenReturn(hintMockHandler.mockHintList());

        GetSectionsResponse getSectionsResponse = sectionInquiryService.sectionInquiry(null);

        Assertions.assertEquals(sectionMockHandler.mockActiveSectionList().get(0).getTitle(), getSectionsResponse.getSections(0).getTitle());
        Assertions.assertEquals(sectionMockHandler.mockActiveSectionList().get(0).getType().ordinal(), getSectionsResponse.getSections(0).getSectionType().ordinal());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForGrayList().get(0).getCode(), getSectionsResponse.getSections(0).getItems(0).getLoanProduct().getId());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForGrayList().get(0).getName(), getSectionsResponse.getSections(0).getItems(0).getLoanProduct().getName());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForGrayList().get(0).getMaxAmount().toString(), getSectionsResponse.getSections(0).getItems(0).getLoanProduct().getMaximumAmount().getValue().getRawValue());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForGrayList().get(0).getMaxInstallmentCount(), getSectionsResponse.getSections(0).getItems(0).getLoanProduct().getMaximumInstallments());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForGrayList().get(0).getInterestRate().doubleValue(), getSectionsResponse.getSections(0).getItems(0).getLoanProduct().getInterestRate().getRawValue());
        Assertions.assertEquals(Constants.LOAN_PRODUCT_HOMEPAGE_PRIMARY_GRAYLIST_TITLE, getSectionsResponse.getSections(0).getItems(0).getLoanProduct().getAction().getTitle());
        Assertions.assertEquals(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListFalseAndWhiteList().get(0).getProperties().get(0).getValue(), getSectionsResponse.getSections(0).getItems(0).getLoanProduct().getProperties(0).getValue());
        Assertions.assertEquals(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListFalseAndWhiteList().get(0).getProperties().get(0).getValueType().ordinal(), getSectionsResponse.getSections(0).getItems(0).getLoanProduct().getProperties(0).getType().ordinal());
        Assertions.assertEquals(hintMockHandler.mockHintList().get(0).getMessage(), getSectionsResponse.getSections(0).getItems(0).getLoanProduct().getHint().getMessage());

        Assertions.assertEquals(sectionMockHandler.mockActiveSectionList().get(1).getTitle(), getSectionsResponse.getSections(1).getTitle());
        Assertions.assertEquals(sectionMockHandler.mockActiveSectionList().get(1).getType().ordinal(), getSectionsResponse.getSections(1).getSectionType().ordinal());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForGrayList().get(1).getCode(), getSectionsResponse.getSections(1).getItems(0).getLoanProduct().getId());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForGrayList().get(1).getName(), getSectionsResponse.getSections(1).getItems(0).getLoanProduct().getName());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForGrayList().get(1).getMaxAmount().toString(), getSectionsResponse.getSections(1).getItems(0).getLoanProduct().getMaximumAmount().getValue().getRawValue());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForGrayList().get(1).getMaxInstallmentCount(), getSectionsResponse.getSections(1).getItems(0).getLoanProduct().getMaximumInstallments());
        Assertions.assertEquals(productMockHandler.mockProductStatusDtoListForGrayList().get(1).getInterestRate().doubleValue(), getSectionsResponse.getSections(1).getItems(0).getLoanProduct().getInterestRate().getRawValue());
        Assertions.assertEquals(Constants.LOAN_PRODUCT_HOMEPAGE_SECONDARY_GRAYLIST_TITLE, getSectionsResponse.getSections(1).getItems(0).getLoanProduct().getAction().getTitle());
        Assertions.assertEquals(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListFalseAndWhiteList().get(1).getProperties().get(0).getValue(), getSectionsResponse.getSections(1).getItems(0).getLoanProduct().getProperties(0).getValue());
        Assertions.assertEquals(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListFalseAndWhiteList().get(1).getProperties().get(0).getValueType().ordinal(), getSectionsResponse.getSections(1).getItems(0).getLoanProduct().getProperties(0).getType().ordinal());
        Assertions.assertEquals(hintMockHandler.mockHintList().get(0).getMessage(), getSectionsResponse.getSections(1).getItems(0).getLoanProduct().getHint().getMessage());
    }

    @AfterEach
    public void afterEach() {
        securityUtilsMockedStatic.close();
    }
}
