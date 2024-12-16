package ir.rahgozin.loan.retail.utils.mockhandler;

import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplateGuaranteeJourney;
import org.springframework.context.annotation.Profile;

import java.util.LinkedList;
import java.util.List;

@Profile("test")
public class ConditionTemplateMockHandler {
    public static ConditionTemplate mockConditionTemplate(ConditionTemplate.State state) {
        ConditionTemplate conditionTemplate = new ConditionTemplate();
        conditionTemplate.setId(0L);
        conditionTemplate.setCode("1");
        conditionTemplate.setTitle("first condition template test");
        conditionTemplate.setDescription("it's a test for condition template");
        conditionTemplate.setType(ConditionTemplate.Type.MAIN);
        conditionTemplate.setState(state);
        return conditionTemplate;
    }

    public static List<ConditionTemplateGuaranteeJourney> mockTemplateJourney() {
        List<ConditionTemplateGuaranteeJourney> templates = new LinkedList<>();
        for (ConditionTemplate.State state : ConditionTemplate.State.values()) {
            ConditionTemplateGuaranteeJourney conditionTemplateGuaranteeJourney = new ConditionTemplateGuaranteeJourney();
            conditionTemplateGuaranteeJourney.setId(0L);
            conditionTemplateGuaranteeJourney.setJourneyId(0L);
            conditionTemplateGuaranteeJourney.setTemplate(mockConditionTemplate(state));
            templates.add(conditionTemplateGuaranteeJourney);
        }
        return templates;
    }
}
