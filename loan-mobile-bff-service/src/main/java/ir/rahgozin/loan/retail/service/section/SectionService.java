package ir.rahgozin.loan.retail.service.section;

import ir.rahgozin.loan.retail.repository.section.entity.Section;
import ir.rahgozin.loan.retail.model.enumuration.SectionType;

import java.util.List;

public interface SectionService {

    List<Section> getActiveSectionsByType(SectionType type);

    List<Section> getActiveSections();

}
