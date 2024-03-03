package ir.rahgozin.loan.mobilebff.service.section;

import ir.rahgozin.loan.mobilebff.repository.section.entity.Section;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionType;

import java.util.List;

public interface SectionService {

    List<Section> getActiveSectionsByType(SectionType type);

    List<Section> getActiveSections();

}
