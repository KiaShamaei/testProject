package ir.rahgozin.loan.mobilebff.adapter.condition;

import ir.rahgozin.loan.mobilebff.adapter.condition.model.LoanConditionSectionAdapterDTO;
import solutions.saman.bluebank.LoanConditionSection;

public interface LoanConditionSectionAdapter {

    LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto);
}
