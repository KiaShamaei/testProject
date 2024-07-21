package ir.rahgozin.loan.retail.repository.calculator;

import ir.rahgozin.loan.retail.repository.calculator.entity.ProductPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductPlanRepository extends JpaRepository<ProductPlan, Long> {
    List<ProductPlan> findAllByProduct_CodeAndEnabledOrderByFromAmount(@Param("productCode") String productCode, @Param("enabled") boolean enabled);

    List<ProductPlan> findAllByIdInOrderById(List<Long> ids);
}

