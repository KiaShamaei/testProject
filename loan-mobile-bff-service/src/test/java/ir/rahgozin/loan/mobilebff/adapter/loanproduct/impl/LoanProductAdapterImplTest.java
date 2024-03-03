package ir.rahgozin.loan.mobilebff.adapter.loanproduct.impl;

import ir.rahgozin.loan.mobilebff.adapter.loanproduct.LoanProductAdapter;
import ir.rahgozin.loan.mobilebff.adapter.loanproduct.mapper.LoanProductMapper;
import ir.rahgozin.loan.mobilebff.adapter.loanproduct.mapper.LoanProductMapperImpl;
import ir.rahgozin.loan.mobilebff.base.BaseUnitTest;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.PlaceHolderUtil;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.ProtoMathUtil;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping.StringMapperUtil;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping.StringMapperUtilImpl;
import ir.rahgozin.loan.mobilebff.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionType;
import ir.rahgozin.loan.mobilebff.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.mobilebff.service.product.ProductService;
import ir.rahgozin.loan.mobilebff.utils.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.LoanProduct;

import static org.mockito.ArgumentMatchers.any;

@SpringJUnitConfig({
        LoanProductAdapterImpl.class,
        HintMockHandler.class,
        ProductMockHandler.class,
        ImageAssetFactoryMockHandler.class,
        BFFConfigurationMockHandler.class,
        LoanProductMapperImpl.class,
        ProtoMapperUtilImpl.class,
        ProtoMathUtil.class,
        StringMapperUtilImpl.class
})
public class LoanProductAdapterImplTest extends BaseUnitTest {
    @MockBean
    private BFFConfigurationService bffConfigurationService;
    @MockBean
    private ProductService productService;
    @MockBean
    private PlaceHolderUtil placeHolderUtil;
    @MockBean
    private ImageAssetFactory imageAssetFactory;
    @MockBean
    private GlobalAppInfo globalAppInfo;

    @Autowired
    private LoanProductAdapter loanProductAdapter;
    @Autowired
    private HintMockHandler hintMockHandler;
    @Autowired
    private ProductMockHandler productMockHandler;
    @Autowired
    private ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    private BFFConfigurationMockHandler bffConfigurationMockHandler;
    @Autowired
    private LoanProductMapper loanProductMapper;
    @Autowired
    private ProtoMapperUtil protoMapperUtil;
    @Autowired
    private ProtoMathUtil protoMathUtil;
    @Autowired
    private StringMapperUtil stringMapperUtil;

    @BeforeEach
    public void beforeEach() {
        Mockito.when(productService.getProductHints(any(String.class)))
                .thenReturn(hintMockHandler.mockHintList());
        Mockito.when(placeHolderUtil.render(any(String.class), any()))
                .thenReturn("test.com");
    }

    @Test
    void givenProduct_whenGlobalAppInfoIsForGrayListAndSectionTypeIsPrimary_thenReturnLoanProduct() {
        Mockito.when(globalAppInfo.getGrayListProductImagePath())
                .thenReturn("products/gray-list/");
        Mockito.when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        LoanProduct loanProduct = loanProductAdapter.adaptGrayListLoanProduct(productMockHandler.mockProductStatusDto(), productMockHandler.mockProduct(SectionType.PRIMARY));
        Assertions.assertEquals(Constants.LOAN_PRODUCT_HOMEPAGE_PRIMARY_GRAYLIST_TITLE, loanProduct.getAction().getTitle());
        Assertions.assertEquals(productMockHandler.mockProductStatusDto().getName(), loanProduct.getName());
        Assertions.assertEquals(productMockHandler.mockProductStatusDto().getMaxAmount().toString(), loanProduct.getMaximumAmount().getValue().getRawValue());
    }

    @Test
    void givenProduct_whenGlobalAppInfoIsForWhiteListAndSectionTypeIsPrimary_thenReturnLoanProduct() {
        Mockito.when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        Mockito.when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        LoanProduct loanProduct = loanProductAdapter.adaptWhiteListLoanProduct(productMockHandler.mockProductStatusDto(), productMockHandler.mockProduct(SectionType.PRIMARY));
        Assertions.assertEquals(Constants.LOAN_PRODUCT_HOMEPAGE_PRIMARY_WHITELIST_TITLE, loanProduct.getAction().getTitle());
        Assertions.assertEquals(productMockHandler.mockProductStatusDto().getName(), loanProduct.getName());
        Assertions.assertEquals(productMockHandler.mockProductStatusDto().getMaxAmount().toString(), loanProduct.getMaximumAmount().getValue().getRawValue());
    }

    @Test
    void givenProductForUpdate_whenGlobalAppInfoIsForGrayListAndSectionTypeIsPrimary_thenReturnLoanProduct() {
        Mockito.when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        Mockito.when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        Mockito.when(bffConfigurationService.getGeneralConfig(any(BFFConfigurationEnum.class)))
                .thenReturn(bffConfigurationMockHandler.mockBFFConfigurationForUPDATE_REQUIRED_PRODUCT_ACTION_URI());
        LoanProduct loanProduct = loanProductAdapter.adaptUpdateRequiredLoanProduct(productMockHandler.mockProductStatusDto(), productMockHandler.mockProduct(SectionType.PRIMARY));
        Assertions.assertEquals(Constants.LOAN_PRODUCT_HOMEPAGE_PRIMARY_UPDATE_REQUIRED_TITLE, loanProduct.getAction().getTitle());
        Assertions.assertEquals(Constants.PRIMARY_PRODUCT_REQUIRED_UPDATE, loanProduct.getAlert().getMessage());
        Assertions.assertEquals(productMockHandler.mockProductStatusDto().getName(), loanProduct.getName());
        Assertions.assertEquals(productMockHandler.mockProductStatusDto().getMaxAmount().toString(), loanProduct.getMaximumAmount().getValue().getRawValue());
        Assertions.assertEquals(productMockHandler.mockProductStatusDto().getMaxInstallmentCount(), loanProduct.getMaximumInstallments());
        Assertions.assertEquals(Double.valueOf(productMockHandler.mockProductStatusDto().getInterestRate().toString()), loanProduct.getInterestRate().getRawValue());
    }

    @Test
    void givenProductForUpdate_whenGlobalAppInfoIsForGrayListAndSectionTypeIsSecondary_thenReturnLoanProduct() {
        Mockito.when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        Mockito.when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        Mockito.when(bffConfigurationService.getGeneralConfig(any(BFFConfigurationEnum.class)))
                .thenReturn(bffConfigurationMockHandler.mockBFFConfigurationForUPDATE_REQUIRED_PRODUCT_ACTION_URI());
        LoanProduct loanProduct = loanProductAdapter.adaptUpdateRequiredLoanProduct(productMockHandler.mockProductStatusDto(), productMockHandler.mockProduct(SectionType.SECONDARY));
        Assertions.assertEquals(Constants.LOAN_PRODUCT_HOMEPAGE_SECONDARY_UPDATE_REQUIRED_TITLE, loanProduct.getAction().getTitle());
        Assertions.assertEquals(Constants.SECONDARY_PRODUCT_REQUIRED_UPDATE, loanProduct.getAlert().getMessage());
        Assertions.assertEquals(productMockHandler.mockProductStatusDto().getName(), loanProduct.getName());
        Assertions.assertEquals(productMockHandler.mockProductStatusDto().getMaxAmount().toString(), loanProduct.getMaximumAmount().getValue().getRawValue());
        Assertions.assertEquals(productMockHandler.mockProductStatusDto().getMaxInstallmentCount(), loanProduct.getMaximumInstallments());
        Assertions.assertEquals(Double.valueOf(productMockHandler.mockProductStatusDto().getInterestRate().toString()), loanProduct.getInterestRate().getRawValue());
    }
}
