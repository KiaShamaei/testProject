package ir.rahgozin.loan.retail.infrastructure.config.cacheconfig;

import ir.rahgozin.loan.cache.model.ConfigurableCache;
import ir.rahgozin.loan.cache.model.dto.CacheConfigDto;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@RequiredArgsConstructor
@Component
public class ProductCacheConfig implements ConfigurableCache {
    public static final String PRODUCT_LISTS = "product-lists";
    public static final String PRODUCT_WITH_TEMPLATES = "product-with-templates";

    @Override
    public List<CacheConfigDto> getConfigs() {
        return List.of(buildProductListCache(), buildProductTemplatesCache());
    }

    private CacheConfigDto buildProductListCache() {
        return CacheConfigDto.builder()
                .name(PRODUCT_LISTS)
                .isCollection(true)
                .collectionType(List.class)
                .ttl(Duration.ofDays(1))
                .ttlCleanable(Duration.ofDays(1))
                .valueType(Product.class)
                .build();
    }

    private CacheConfigDto buildProductTemplatesCache() {
        return CacheConfigDto.builder()
            .name(PRODUCT_WITH_TEMPLATES)
            .isCollection(false)
            .ttl(Duration.ofDays(1))
            .ttlCleanable(Duration.ofDays(1))
            .valueType(Product.class)
            .build();
    }
}
