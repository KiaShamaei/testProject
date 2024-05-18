package ir.rahgozin.loan.retail.service.productgraylist.impl;

import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.model.enumuration.GrayListCheckingType;
import ir.rahgozin.loan.retail.model.enumuration.ProductAvailabilityStatus;
import ir.rahgozin.loan.retail.model.enumuration.SectionType;
import ir.rahgozin.loan.retail.service.productgraylist.ProductGrayListManagementService;
import ir.rahgozin.loan.retail.service.productgraylist.ProductGrayListService;
import ir.rahgozin.loan.retail.utils.ProductGrayListMockHandler;
import ir.rahgozin.loan.retail.utils.ProductMockHandler;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.mockito.ArgumentMatchers.any;

@SpringJUnitConfig({
        ProductGrayListManagementServiceImpl.class,
        ProductGrayListMockHandler.class,
        ProductMockHandler.class
})
public class ProductGrayListManagementServiceImplTest extends BaseUnitTest {
    @MockBean
    private ProductGrayListService productGrayListService;

    @Autowired
    private ProductGrayListManagementService productGrayListManagementService;
    @Autowired
    private ProductMockHandler productMockHandler;
    @Autowired
    private ProductGrayListMockHandler productGrayListMockHandler;
    @BeforeEach
    public void beforeEach() {
        LocaleContextHolder.setLocale(new Locale("en", "US"));
    }
    @Test
    void givenProductGrayList_whenSectionTypeIsPrimaryAndProductAvailabilityStatusIsAvailable_thenReturnFalse() {
        boolean isGray = productGrayListManagementService.isGrayList(productMockHandler.mockProduct(SectionType.PRIMARY), productMockHandler.mockProductStatusDto(ProductAvailabilityStatus.AVAILABLE, BigDecimal.valueOf(1_000_000), false), "10001234");
        Assertions.assertFalse(isGray);
    }

    @Test
    void givenProductGrayList_whenSectionTypeIsSecondaryAndProductAvailabilityStatusIsNotAvailable_thenReturnFalse() {
        boolean isGray = productGrayListManagementService.isGrayList(productMockHandler.mockProduct(SectionType.SECONDARY), productMockHandler.mockProductStatusDto(ProductAvailabilityStatus.NOT_AVAILABLE, BigDecimal.ZERO, true), "10001234");
        Assertions.assertFalse(isGray);
    }

    @Test
    void givenProductGrayList_whenSectionTypeIsPrimaryAndProductAvailabilityStatusIsNotAvailableAndGrayListCheckingTypeIsNone_thenReturnTrue() {
        boolean isGray = productGrayListManagementService.isGrayList(productMockHandler.mockProduct(SectionType.PRIMARY, GrayListCheckingType.NONE), productMockHandler.mockProductStatusDto(ProductAvailabilityStatus.NOT_AVAILABLE, null, true), "10001234");
        Assertions.assertTrue(isGray);
    }

    @Test
    void givenProductGrayList_whenGrayListCheckingTypeIsInternalListAndContainsProduct_thenReturnTrue() {
        List<String> grayList = new ArrayList<>();
        grayList.add("123");
        Mockito.when(productGrayListService.findAllByCif(any(String.class)))
                .thenReturn(productGrayListMockHandler.mockProductGrayList(grayList));
        boolean isGray = productGrayListManagementService.isGrayList(productMockHandler.mockProduct(SectionType.PRIMARY, GrayListCheckingType.INTERNAL_LIST), productMockHandler.mockProductStatusDto(), "10001234");
        Assertions.assertTrue(isGray);
    }

    @Test
    void givenProductGrayList_whenGrayListCheckingTypeIsInternalListAndNotContainsProduct_thenReturnFalse() {
        List<String> grayList = new ArrayList<>();
        grayList.add("100");
        Mockito.when(productGrayListService.findAllByCif(any(String.class)))
                .thenReturn(productGrayListMockHandler.mockProductGrayList(grayList));
        boolean isGray = productGrayListManagementService.isGrayList(productMockHandler.mockProduct(SectionType.PRIMARY, GrayListCheckingType.INTERNAL_LIST), productMockHandler.mockProductStatusDto(), "10001234");
        Assertions.assertFalse(isGray);
    }
}
