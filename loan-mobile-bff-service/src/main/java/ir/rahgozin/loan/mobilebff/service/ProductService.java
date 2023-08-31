package ir.rahgozin.loan.mobilebff.service;

import ir.rahgozin.loan.mobilebff.model.entity.Hint;
import ir.rahgozin.loan.mobilebff.model.entity.Product;
import ir.rahgozin.loan.mobilebff.model.entity.Section;

import java.util.List;

public interface ProductService {

    List<Hint> getProductHints(String code);

    List<Product> getVisibleInListProductCodes();

    List<Product> getVisibleBannerProductCodes();

    Product getByCode(String creditProductCode);

    List<Product> getVisibleProductsCodesByOrder(Section section);
}
