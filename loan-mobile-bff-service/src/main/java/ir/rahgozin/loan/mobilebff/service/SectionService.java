package ir.rahgozin.loan.mobilebff.service;

import ir.rahgozin.loan.mobilebff.model.entity.Section;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionType;

import java.util.List;

public interface SectionService {

    List<Section> getActiveSectionsByType(SectionType type);

    List<Section> getActiveSections();

}
