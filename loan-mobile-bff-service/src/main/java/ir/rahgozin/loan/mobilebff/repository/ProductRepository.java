package ir.rahgozin.loan.mobilebff.repository;

import ir.rahgozin.loan.mobilebff.model.entity.Product;
import ir.rahgozin.loan.mobilebff.model.entity.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByCode(String code);

    List<Product> findAllByVisibleInLoanListIsTrue();

    List<Product> findAllByVisibleBannerIsTrue();

    @Query("from Product p where p.sectionItem.section = :section and p.sectionItem.visible = true order by p.sectionItem.priority")
    List<Product> findAllVisibleBySection(Section section);

}
