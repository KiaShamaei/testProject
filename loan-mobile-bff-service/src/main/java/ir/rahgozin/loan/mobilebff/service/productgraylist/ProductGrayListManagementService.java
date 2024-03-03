package ir.rahgozin.loan.mobilebff.service.productgraylist;

import ir.rahgozin.loan.loaninterface.onboarding.dto.ProductStatusDto;
import ir.rahgozin.loan.mobilebff.repository.product.entity.Product;

import java.util.List;

public interface ProductGrayListManagementService {
    List<String> getGrayListedProductCodesByCif(String cif);

    boolean isGrayList(Product visibleProduct, ProductStatusDto availableVisibleProduct, String cif);
}
