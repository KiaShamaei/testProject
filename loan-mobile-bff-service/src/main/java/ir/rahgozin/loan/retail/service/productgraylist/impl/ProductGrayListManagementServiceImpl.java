package ir.rahgozin.loan.retail.service.productgraylist.impl;

import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.ProductAvailabilityStatus;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.repository.productgraylist.entity.ProductGrayList;
import ir.rahgozin.loan.retail.model.enumuration.GrayListCheckingType;
import ir.rahgozin.loan.retail.model.enumuration.SectionType;
import ir.rahgozin.loan.retail.service.productgraylist.ProductGrayListManagementService;
import ir.rahgozin.loan.retail.service.productgraylist.ProductGrayListService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductGrayListManagementServiceImpl implements ProductGrayListManagementService {
    final ProductGrayListService productGrayListService;

    @Override
    public List<String> getGrayListedProductCodesByCif(String cif) {
        ProductGrayList productGrayList = productGrayListService.findAllByCif(cif);
        return Objects.nonNull(productGrayList) ? productGrayList.getProductGrayList() : List.of();
    }

    public boolean isGrayList(Product visibleProduct, ProductStatusDto availableVisibleProduct, String cif) {
        if (ProductAvailabilityStatus.AVAILABLE.equals(availableVisibleProduct.getProductStatus())
                && BigDecimalUtils.isGreaterThan(availableVisibleProduct.getMaxAmount(), BigDecimal.ZERO)) {
            return false;
        }

        if (visibleProduct.getSectionItem().getSection().getType() == SectionType.PRIMARY
            && availableVisibleProduct.getProductStatus() == ProductAvailabilityStatus.AVAILABLE
            && BigDecimalUtils.isGreaterThan(availableVisibleProduct.getMaxAmount(), BigDecimal.ZERO)) {
            return false;
        }

        if (visibleProduct.getSectionItem().getSection().getType() == SectionType.SECONDARY
            && Objects.nonNull(availableVisibleProduct.getMaxAmount())
            && BigDecimalUtils.isZero(availableVisibleProduct.getMaxAmount())
            && availableVisibleProduct.getIsAssigned()) {
            return false;
        }

        return visibleProduct.getGrayListCheckingType().equals(GrayListCheckingType.NONE)
            || (visibleProduct.getGrayListCheckingType().equals(GrayListCheckingType.INTERNAL_LIST)
            && this.getGrayListedProductCodesByCif(cif).contains(visibleProduct.getCode()));
    }
}
