package ir.rahgozin.loan.retail.service.condition.factory;

import ir.rahgozin.loan.retail.infrastructure.utils.PlaceHolderUtil;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConditionSectionTypeFactory {

    final PlaceHolderUtil placeHolderUtil;

    public Object createDTO(ConditionSection conditionSection, Map<ConditionSectionBundle, Object> bundle) {
        String content = conditionSection.getContent();
        if (Boolean.TRUE.equals(conditionSection.getHasPlaceHolder())) {
            Map<String, Object> context = bundle.keySet().stream().collect(Collectors.toMap(ConditionSectionBundle::getPlaceholderName, bundle::get));
            content = placeHolderUtil.render(conditionSection.getContent(), context);
        }
        // Use the enum's createDTO method
        return conditionSection.getType().createDTO(content);
    }
}
