package ir.rahgozin.loan.retail.service.condition;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ConditionSectionBundle {
    TEMPLATE_STATE("templateSate"),
    LOAN_APPLICATION("loanApplication"),
    PRODUCT("product"),
    CONDITION_SECTION("conditionSection"),
    CREDIT_STATE("creditState"),
    CUSTOMER_PRODUCT_DETAILS("customerProductDetails");

    final String placeholderName;

}
