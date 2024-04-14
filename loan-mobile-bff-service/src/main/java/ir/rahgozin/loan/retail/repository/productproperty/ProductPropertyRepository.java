package ir.rahgozin.loan.retail.repository.productproperty;

import ir.rahgozin.loan.retail.repository.productproperty.entity.ProductProperty;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductPropertyRepository  extends JpaRepository<ProductProperty, Long> {
}
