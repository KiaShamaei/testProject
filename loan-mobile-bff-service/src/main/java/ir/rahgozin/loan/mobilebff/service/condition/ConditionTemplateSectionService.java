package ir.rahgozin.loan.mobilebff.service.condition;

import ir.rahgozin.loan.mobilebff.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.mobilebff.repository.condition.entity.ConditionTemplateSection;

import java.util.List;

public interface ConditionTemplateSectionService {

    List<ConditionTemplateSection> getTemplateSections(ConditionTemplate template);
}
