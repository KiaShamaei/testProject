package ir.rahgozin.loan.retail.adapter.loanproduct.impl;

import ir.rahgozin.loan.retail.adapter.loanproduct.LoanProductAdapter;
import ir.rahgozin.loan.retail.adapter.loanproduct.mapper.LoanProductMapper;
import ir.rahgozin.loan.retail.adapter.loanproduct.mapper.LoanProductMapperImpl;
import ir.rahgozin.loan.retail.adapter.loanproduct.template.LoanProductTemplate;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.infrastructure.constants.MessageConstant;
import ir.rahgozin.loan.retail.infrastructure.utils.*;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtilImpl;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.model.enumuration.SectionType;
import ir.rahgozin.loan.retail.repository.hint.HintProfileRepository;
import ir.rahgozin.loan.retail.repository.hint.HintRepository;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.hint.impl.HintProfileServiceImpl;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.utils.mockhandler.BFFConfigurationMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.HintMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ImageAssetFactoryMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ProductMockHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.LoanProduct;

import static org.mockito.ArgumentMatchers.any;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        LoanProductAdapterImpl.class,
        HintMockHandler.class,
        ProductMockHandler.class,
        ImageAssetFactoryMockHandler.class,
        BFFConfigurationMockHandler.class,
        LoanProductMapperImpl.class,
        ProtoMapperUtilImpl.class,
        HintMapperImpl.class,
        HintProfileServiceImpl.class,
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
    @MockBean
    HintProfileRepository hintProfileRepository;
    @MockBean
    HintRepository hintRepository;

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
        Assertions.assertEquals(MessageUtil.getMessage(LoanProductTemplate.builder()
                .type(SectionType.PRIMARY.name())
                .status(MessageConstant.GRAY_LIST)
                .key(MessageConstant.TITLE)
                .build()), loanProduct.getAction().getTitle());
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
        Assertions.assertEquals(MessageUtil.getMessage(LoanProductTemplate.builder()
                .type(SectionType.PRIMARY.name())
                .status(MessageConstant.WHITE_LIST)
                .key(MessageConstant.TITLE)
                .build()), loanProduct.getAction().getTitle());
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
        Assertions.assertEquals(MessageUtil.getMessage(LoanProductTemplate.builder()
                .type(SectionType.PRIMARY.name())
                .status(MessageConstant.UPDATE_REQUIRED)
                .key(MessageConstant.TITLE)
                .build()), loanProduct.getAction().getTitle());
        Assertions.assertEquals(MessageUtil.getMessage(MessageKey.PRIMARY_PRODUCT_REQUIRED_UPDATE), loanProduct.getAlert().getMessage());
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
        Assertions.assertEquals(MessageUtil.getMessage(LoanProductTemplate.builder()
                .type(SectionType.PRIMARY.name())
                .status(MessageConstant.UPDATE_REQUIRED)
                .key(MessageConstant.TITLE)
                .build()), loanProduct.getAction().getTitle());
        Assertions.assertEquals(MessageUtil.getMessage(MessageKey.SECONDARY_PRODUCT_REQUIRED_UPDATE), loanProduct.getAlert().getMessage());
        Assertions.assertEquals(productMockHandler.mockProductStatusDto().getName(), loanProduct.getName());
        Assertions.assertEquals(productMockHandler.mockProductStatusDto().getMaxAmount().toString(), loanProduct.getMaximumAmount().getValue().getRawValue());
        Assertions.assertEquals(productMockHandler.mockProductStatusDto().getMaxInstallmentCount(), loanProduct.getMaximumInstallments());
        Assertions.assertEquals(Double.valueOf(productMockHandler.mockProductStatusDto().getInterestRate().toString()), loanProduct.getInterestRate().getRawValue());
    }
}
