package ir.rahgozin.loan.retail.repository.product;

import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.repository.product.entity.ProductTerm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductTermRepository extends JpaRepository<ProductTerm, Long> {

    Optional<ProductTerm> findByProduct(Product product);
}