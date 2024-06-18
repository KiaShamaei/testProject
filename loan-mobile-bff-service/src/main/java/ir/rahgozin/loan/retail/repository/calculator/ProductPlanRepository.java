package ir.rahgozin.loan.retail.repository.calculator;

import ir.rahgozin.loan.retail.repository.calculator.entity.ProductPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductPlanRepository extends JpaRepository<ProductPlan, Long> {
    List<ProductPlan> findByEnabledAndProduct_CodeAndFromAmountGreaterThanEqualAndToAmountLessThanEqualOrderByFromAmountAsc(
            @Param("enabled") boolean enabled,
            @Param("productCode") String productCode,
            @Param("fromAmount") BigDecimal fromAmount,
            @Param("toAmount") BigDecimal toAmount);
}
