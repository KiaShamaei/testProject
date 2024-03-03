package ir.rahgozin.loan.mobilebff.infrastructure.config.cacheconfig;

import ir.rahgozin.loan.cache.model.ConfigurableCache;
import ir.rahgozin.loan.cache.model.dto.CacheConfigDto;
import ir.rahgozin.loan.mobilebff.repository.bffconfiguration.banner.entity.Banner;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@RequiredArgsConstructor
@Component
public class BannerCacheConfig implements ConfigurableCache {
    public static final String BANNER_LISTS = "banner-lists";

    @Override
    public List<CacheConfigDto> getConfigs() {
        return List.of(buildBannerListCache());
    }

    private CacheConfigDto buildBannerListCache() {
        return CacheConfigDto.builder()
                .name(BANNER_LISTS)
                .isCollection(true)
                .collectionType(List.class)
                .ttl(Duration.ofDays(1))
                .ttlCleanable(Duration.ofDays(1))
                .valueType(Banner.class)
                .build();
    }
}
