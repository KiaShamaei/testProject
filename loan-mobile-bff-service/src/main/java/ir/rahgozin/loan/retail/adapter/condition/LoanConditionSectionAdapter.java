package ir.rahgozin.loan.retail.adapter.condition;

import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;

public interface LoanConditionSectionAdapter<T> {

    T adapt(LoanConditionSectionAdapterDTO dto);
}
