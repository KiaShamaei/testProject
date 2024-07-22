package ir.rahgozin.loan.retail.infrastructure.config.cacheconfig;

import ir.rahgozin.loan.cache.model.ConfigurableCache;
import ir.rahgozin.loan.cache.model.dto.CacheConfigDto;
import ir.rahgozin.loan.retail.infrastructure.utils.BffSystemConfig;
import ir.rahgozin.loan.retail.repository.calculator.entity.ProductPlan;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@RequiredArgsConstructor
@Component
public class ProductPlanCacheConfig implements ConfigurableCache {
    private final BffSystemConfig bffSystemConfig;
    public static final String PRODUCT_PLAN_CACHE = "product-plans";

    @Override
    public List<CacheConfigDto> getConfigs() {
        return List.of(buildProductPlanCache());
    }

    private CacheConfigDto buildProductPlanCache() {
        return CacheConfigDto.builder()
                .name(PRODUCT_PLAN_CACHE)
                .isCollection(true)
                .collectionType(List.class)
                .ttl(Duration.ofHours(bffSystemConfig.getProductPlanCacheTtl()))
                .ttlCleanable(Duration.ofHours(bffSystemConfig.getProductPlanCacheTtlCleanable()))
                .valueType(ProductPlan.class)
                .build();
    }
}
