package ir.rahgozin.loan.retail.service.product.impl;

import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.ProductAvailabilityStatus;
import ir.rahgozin.loan.retail.service.product.ProductStatusService;
import ir.rahgozin.loan.retail.utils.mockhandler.ProductMockHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        ProductStatusServiceImpl.class,
        ProductMockHandler.class
})
class ProductStatusServiceImplTest extends BaseUnitTest {
    @Autowired
    ProductStatusService productStatusService;
    @Autowired
    ProductMockHandler productMockHandler;

    @Test
    void givenProductStatus_whenAvailableAndMaxAmountGreaterThanZero_thenReturnTrue() {
        ProductStatusDto productStatusDto = productMockHandler.mockProductStatusDto(
                ProductAvailabilityStatus.AVAILABLE,
                BigDecimal.TEN, true);

        boolean assignedProductIsWhiteList = productStatusService.isWhiteList(productStatusDto);
        productStatusDto.setIsAssigned(false);
        boolean notAssignedProductIsWhiteList = productStatusService.isWhiteList(productStatusDto);

        assertTrue(assignedProductIsWhiteList);
        assertTrue(notAssignedProductIsWhiteList);
    }

    @Test
    void givenProductStatus_whenAvailableAndMaxAmountIsZero_thenReturnFalse() {
        ProductStatusDto productStatusDto = productMockHandler.mockProductStatusDto(
                ProductAvailabilityStatus.AVAILABLE,
                BigDecimal.ZERO, true);

        boolean productWithZeroAmountIsWhiteList = productStatusService.isWhiteList(productStatusDto);

        assertFalse(productWithZeroAmountIsWhiteList);
    }

    @Test
    void givenProductStatus_whenNotAvailableAndMaxAmountIsGreaterThanZero_thenReturnFalse() {
        ProductStatusDto productStatusDto = productMockHandler.mockProductStatusDto(
                ProductAvailabilityStatus.NOT_AVAILABLE,
                BigDecimal.TEN, true);

        boolean notAvailableProductIsWhiteList = productStatusService.isWhiteList(productStatusDto);

        assertFalse(notAvailableProductIsWhiteList);
    }
}
