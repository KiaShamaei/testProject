package ir.rahgozin.loan.mobilebff.adapter.condition;

import solutions.saman.bluebank.LoanConditionSection;

public interface LoanConditionSectionAdapter {
    LoanConditionSection adapt(Object dto, String id);

}
