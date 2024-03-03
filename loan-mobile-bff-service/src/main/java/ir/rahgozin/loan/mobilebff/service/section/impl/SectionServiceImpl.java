package ir.rahgozin.loan.mobilebff.service.section.impl;

import ir.rahgozin.loan.mobilebff.infrastructure.config.cacheconfig.SectionCacheConfig;
import ir.rahgozin.loan.mobilebff.repository.section.entity.Section;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionStatus;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionType;
import ir.rahgozin.loan.mobilebff.repository.section.SectionRepository;
import ir.rahgozin.loan.mobilebff.service.section.SectionService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SectionServiceImpl implements SectionService {

    final SectionRepository repository;

    @Override
    public List<Section> getActiveSectionsByType(SectionType type) {
        return repository.findAllByStatusAndTypeOrderByPriority(SectionStatus.ACTIVE, type);
    }

    @Override
    @Cacheable(value = SectionCacheConfig.SECTION_LISTS, key = "#root.methodName")
    public List<Section> getActiveSections() {
        return repository.findAllByStatusOrderByPriorityAsc(SectionStatus.ACTIVE);
    }
}
