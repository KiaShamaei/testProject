package ir.rahgozin.loan.mobilebff.loanproductadapter.impl;

import ir.rahgozin.loan.loaninterface.onboarding.dto.ProductStatusDto;
import ir.rahgozin.loan.mobilebff.adapter.loanproduct.LoanProductAdapter;
import ir.rahgozin.loan.mobilebff.adapter.loanproduct.impl.LoanProductAdapterImpl;
import ir.rahgozin.loan.mobilebff.adapter.loanproduct.mapper.LoanProductMapper;
import ir.rahgozin.loan.mobilebff.base.BaseUnitTest;
import ir.rahgozin.loan.mobilebff.entity.Hint;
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

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;

@SpringJUnitConfig({
        LoanProductAdapterImpl.class,
        LoanProductMockHandler.class,
        HintMockHandler.class,
        ProductMockHandler.class,
        LoanHintMockHandler.class,
        ImageAssetFactoryMockHandler.class,
        BFFConfigurationMockHandler.class
})
public class LoanProductAdapterImplTest extends BaseUnitTest {
    @MockBean
    private LoanProductMapper loanProductMapper;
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
    private LoanProductMockHandler loanProductMockHandler;
    @Autowired
    private HintMockHandler hintMockHandler;
    @Autowired
    private ProductMockHandler productMockHandler;
    @Autowired
    private LoanHintMockHandler loanHintMockHandler;
    @Autowired
    private ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    private BFFConfigurationMockHandler bffConfigurationMockHandler;

    @BeforeEach
    public void beforeEach() {
        Mockito.when(loanProductMapper.toLoanProduct(any(ProductStatusDto.class), any(BigDecimal.class)))
                .thenReturn(loanProductMockHandler.mockLoanProduct());
        Mockito.when(productService.getProductHints(any(String.class)))
                .thenReturn(hintMockHandler.mockHintList());
        Mockito.when(loanProductMapper.mapLoanHint(any(Hint.class)))
                .thenReturn(loanHintMockHandler.mockLoanHint());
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
        Assertions.assertEquals("راهنما", loanProduct.getAction().getTitle());
        Assertions.assertEquals(loanProductMockHandler.mockLoanProduct().getName(), loanProduct.getName());
        Assertions.assertEquals(loanProductMockHandler.mockLoanProduct().getMaximumAmount().getValue().getRawValue(), loanProduct.getMaximumAmount().getValue().getRawValue());
    }

    @Test
    void givenProduct_whenGlobalAppInfoIsForWhiteListAndSectionTypeIsPrimary_thenReturnLoanProduct() {
        Mockito.when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        Mockito.when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        LoanProduct loanProduct = loanProductAdapter.adaptWhiteListLoanProduct(productMockHandler.mockProductStatusDto(), productMockHandler.mockProduct(SectionType.PRIMARY));
        Assertions.assertEquals("درخواست", loanProduct.getAction().getTitle());
        Assertions.assertEquals(loanProductMockHandler.mockLoanProduct().getName(), loanProduct.getName());
        Assertions.assertEquals(loanProductMockHandler.mockLoanProduct().getMaximumAmount().getValue().getRawValue(), loanProduct.getMaximumAmount().getValue().getRawValue());
    }

    @Test
    void givenProductForUpdate_whenGlobalAppInfoIsForGrayListAndSectionTypeIsPrimary_thenReturnLoanProduct() {
        Mockito.when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        Mockito.when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        Mockito.when(bffConfigurationService.getGeneralConfig(any(BFFConfigurationEnum.class)))
                .thenReturn(bffConfigurationMockHandler.mockBFFConfiguration());
        LoanProduct loanProduct = loanProductAdapter.adaptUpdateRequiredLoanProduct(productMockHandler.mockProductStatusDto(), productMockHandler.mockProduct(SectionType.PRIMARY));
        Assertions.assertEquals("به\u200Cروزرسانی", loanProduct.getAction().getTitle());
        Assertions.assertEquals("باید اپلیکیشن خود را به\u200Cروزرسانی کنید", loanProduct.getAlert().getMessage());
        Assertions.assertEquals(loanProductMockHandler.mockLoanProduct().getName(), loanProduct.getName());
        Assertions.assertEquals(loanProductMockHandler.mockLoanProduct().getMaximumAmount().getValue().getRawValue(), loanProduct.getMaximumAmount().getValue().getRawValue());
        Assertions.assertEquals(loanProductMockHandler.mockLoanProduct().getMaximumInstallments(), loanProduct.getMaximumInstallments());
        Assertions.assertEquals(loanProductMockHandler.mockLoanProduct().getInterestRate().getRawValue(), loanProduct.getInterestRate().getRawValue());
    }

    @Test
    void givenProductForUpdate_whenGlobalAppInfoIsForGrayListAndSectionTypeIsSecondary_thenReturnLoanProduct() {
        Mockito.when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        Mockito.when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        Mockito.when(bffConfigurationService.getGeneralConfig(any(BFFConfigurationEnum.class)))
                .thenReturn(bffConfigurationMockHandler.mockBFFConfiguration());
        LoanProduct loanProduct = loanProductAdapter.adaptUpdateRequiredLoanProduct(productMockHandler.mockProductStatusDto(), productMockHandler.mockProduct(SectionType.SECONDARY));
        Assertions.assertEquals("به\u200Cروزرسانی", loanProduct.getAction().getTitle());
        Assertions.assertEquals("باید اپلیکیشن خود را به\u200Cروزرسانی کنید", loanProduct.getAlert().getMessage());
        Assertions.assertEquals(loanProductMockHandler.mockLoanProduct().getName(), loanProduct.getName());
        Assertions.assertEquals(loanProductMockHandler.mockLoanProduct().getMaximumAmount().getValue().getRawValue(), loanProduct.getMaximumAmount().getValue().getRawValue());
        Assertions.assertEquals(loanProductMockHandler.mockLoanProduct().getMaximumInstallments(), loanProduct.getMaximumInstallments());
        Assertions.assertEquals(loanProductMockHandler.mockLoanProduct().getInterestRate().getRawValue(), loanProduct.getInterestRate().getRawValue());
    }
}
