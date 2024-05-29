package ir.rahgozin.loan.retail.service.condition;

import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplateSection;

import java.util.List;

public interface ConditionTemplateSectionService {

    List<ConditionTemplateSection> getTemplateSections(ConditionTemplate template);
}
