package ir.rahgozin.loan.mobilebff.service.product;

import ir.rahgozin.loan.mobilebff.repository.hint.entity.Hint;
import ir.rahgozin.loan.mobilebff.repository.product.entity.Product;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionType;

import java.util.List;

public interface ProductService {

    List<Hint> getProductHints(String code);

    List<Product> getVisibleInListProductCodes();

    List<Product> getVisibleBannerProductCodes();

    Product getByCode(String creditProductCode);

    List<Product> getAllVisibleProductsByActiveSectionTypes(List<SectionType> sectionTypes);

    String getMinSupportedVersion(String code);
}
