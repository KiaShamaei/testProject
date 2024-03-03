package ir.rahgozin.loan.mobilebff.infrastructure.config.cacheconfig;

import ir.rahgozin.loan.cache.model.ConfigurableCache;
import ir.rahgozin.loan.cache.model.dto.CacheConfigDto;
import ir.rahgozin.loan.mobilebff.repository.section.entity.Section;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@RequiredArgsConstructor
@Component
public class SectionCacheConfig implements ConfigurableCache {
    public static final String SECTION_LISTS = "section-lists";

    @Override
    public List<CacheConfigDto> getConfigs() {
        return List.of(buildSectionListCache());
    }

    private CacheConfigDto buildSectionListCache() {
        return CacheConfigDto.builder()
                .name(SECTION_LISTS)
                .isCollection(true)
                .collectionType(List.class)
                .ttl(Duration.ofDays(1))
                .ttlCleanable(Duration.ofDays(1))
                .valueType(Section.class)
                .build();
    }
}
