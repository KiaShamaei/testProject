package ir.rahgozin.loan.retail.service.product;

import ir.rahgozin.loan.retail.model.enumuration.SectionType;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.repository.product.entity.ProductTerm;

import java.util.List;
import java.util.Optional;

public interface ProductService {

    List<Hint> getProductHints(String code);

    List<Hint> getProductHintsByPages(String code, List<Hint.Page> pages);

    List<Hint> getProductHintsByHintProfileIdAndPages(Long hintProfileId, List<Hint.Page> pages);

    List<Product> getVisibleInListProductCodes();

    List<Product> getVisibleBannerProductCodes();

    Product getByCode(String creditProductCode);

    List<Product> getAllVisibleProductsByActiveSectionTypes(List<SectionType> sectionTypes);

    String getMinSupportedVersion(String code);

    Optional<ProductTerm> getByProduct(Product product);
}
