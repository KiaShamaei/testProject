package ir.rahgozin.loan.retail.repository.calculator;

import ir.rahgozin.loan.retail.infrastructure.config.cacheconfig.ProductPlanCacheConfig;
import ir.rahgozin.loan.retail.repository.calculator.entity.ProductPlan;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductPlanRepository extends JpaRepository<ProductPlan, Long> {

    @Cacheable(value = ProductPlanCacheConfig.PRODUCT_PLAN_CACHE, key = "{#productCode, #enabled}")
    List<ProductPlan> findAllByProduct_CodeAndEnabledOrderByFromAmount(@Param("productCode") String productCode, @Param("enabled") boolean enabled);

    @Cacheable(value = ProductPlanCacheConfig.PRODUCT_PLAN_CACHE, key = "{#ids, #enabled}")
    List<ProductPlan> findAllByIdInAndEnabledOrderByFromAmount(List<Long> ids, boolean enabled);
}

