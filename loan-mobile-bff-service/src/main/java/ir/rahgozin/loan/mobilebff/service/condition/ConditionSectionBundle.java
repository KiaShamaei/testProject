package ir.rahgozin.loan.mobilebff.service.condition;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ConditionSectionBundle {
    TEMPLATE_STATE("templateSate"),
    LOAN_APPLICATION("loanApplication"),
    PRODUCT("product"),
    CONDITION_SECTION("conditionSection")
    ;

    final String placeholderName;

}
