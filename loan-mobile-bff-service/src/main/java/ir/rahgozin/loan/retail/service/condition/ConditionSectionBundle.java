package ir.rahgozin.loan.retail.service.condition;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ConditionSectionBundle {
    TEMPLATE_STATE("templateSate"),//common
    LOAN_APPLICATION("loanApplication"),//present in get condition template
    PRODUCT("product"),//present in get condition template
    CONDITION_SECTION("conditionSection"),//common
    CREDIT_STATE("creditState"),//present in get condition template
    CUSTOMER_PRODUCT_DETAILS("customerProductDetails"),//present in get condition template
    LOAN_GUARANTEE("loanGuarantee");//present in get guarantee template

    final String placeholderName;

}
