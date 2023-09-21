package ir.rahgozin.loan.mobilebff.service.section.impl;

import ir.rahgozin.loan.mobilebff.model.section.Section;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionStatus;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionType;
import ir.rahgozin.loan.mobilebff.model.section.repository.SectionRepository;
import ir.rahgozin.loan.mobilebff.service.section.SectionService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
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
    public List<Section> getActiveSections() {
        return repository.findAllByStatusOrderByPriorityAsc(SectionStatus.ACTIVE);
    }
}
