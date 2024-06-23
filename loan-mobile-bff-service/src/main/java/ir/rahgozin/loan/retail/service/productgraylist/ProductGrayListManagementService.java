package ir.rahgozin.loan.retail.service.productgraylist;

import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.repository.product.entity.Product;

import java.util.List;

public interface ProductGrayListManagementService {
    List<String> getGrayListedProductCodesByCif(String cif);

    boolean isGrayList(Product visibleProduct, ProductStatusDto availableVisibleProduct, String cif);
}
