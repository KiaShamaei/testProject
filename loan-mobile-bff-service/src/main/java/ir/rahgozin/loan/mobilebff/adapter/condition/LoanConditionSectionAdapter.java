package ir.rahgozin.loan.mobilebff.adapter.condition;

import ir.rahgozin.loan.mobilebff.adapter.condition.model.LoanConditionSectionAdapterDTO;

public interface LoanConditionSectionAdapter<T> {

    T adapt(LoanConditionSectionAdapterDTO dto);
}
