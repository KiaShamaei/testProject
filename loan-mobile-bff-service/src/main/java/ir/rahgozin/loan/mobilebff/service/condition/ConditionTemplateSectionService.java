package ir.rahgozin.loan.mobilebff.service.condition;

import ir.rahgozin.loan.mobilebff.entity.condition.ConditionTemplate;
import ir.rahgozin.loan.mobilebff.entity.condition.ConditionTemplateSection;

import java.util.List;

public interface ConditionTemplateSectionService {

    List<ConditionTemplateSection> getTemplateSections(ConditionTemplate template);
}
