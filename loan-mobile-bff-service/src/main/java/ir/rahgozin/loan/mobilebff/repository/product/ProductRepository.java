package ir.rahgozin.loan.mobilebff.repository.product;

import ir.rahgozin.loan.mobilebff.model.enumuration.SectionType;
import ir.rahgozin.loan.mobilebff.repository.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByCode(String code);

    List<Product> findAllByVisibleInLoanListIsTrue();

    List<Product> findAllByVisibleBannerIsTrue();

    @Query("select product from Product product where product.sectionItem.section.type in :sectionTypes and " +
        " product.sectionItem.section.status ='ACTIVE' and" +
        " product.sectionItem.visible is true order by product.sectionItem.priority asc")
    List<Product> findAllVisibleProductsByActiveSectionTypes(@Param("sectionTypes") List<SectionType> sectionTypes);

}
