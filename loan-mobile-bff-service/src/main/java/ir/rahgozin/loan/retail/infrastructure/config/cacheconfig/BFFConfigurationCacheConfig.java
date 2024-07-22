package ir.rahgozin.loan.retail.infrastructure.config.cacheconfig;

import ir.rahgozin.loan.cache.model.ConfigurableCache;
import ir.rahgozin.loan.cache.model.dto.CacheConfigDto;
import ir.rahgozin.loan.retail.infrastructure.utils.BffSystemConfig;
import ir.rahgozin.loan.retail.repository.bffconfiguration.entity.BFFConfiguration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@RequiredArgsConstructor
@Component
public class BFFConfigurationCacheConfig implements ConfigurableCache {
    private final BffSystemConfig bffSystemConfig;
    public static final String BFF_CONFIGURATION_CACHE = "bff-configuration";

    @Override
    public List<CacheConfigDto> getConfigs() {
        return List.of(buildBFFConfigurationCache());
    }


    private CacheConfigDto buildBFFConfigurationCache() {
        return CacheConfigDto.builder()
                .name(BFF_CONFIGURATION_CACHE)
                .isCollection(false)
                .ttl(Duration.ofHours(bffSystemConfig.getBffConfigurationCacheTtl()))
                .ttlCleanable(Duration.ofHours(bffSystemConfig.getBffConfigurationCacheTtlCleanable()))
                .valueType(BFFConfiguration.class)
                .build();
    }
}
