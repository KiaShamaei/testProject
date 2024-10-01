package ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy;

import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import solutions.saman.bluebank.LoanProductCreditStateAchievement;

public interface CreditStateAdapterStrategy {
    LoanProductCreditStateAchievement adapt(LoanConditionSectionAdapterDTO dto);

    CreditStateStrategyName getStrategy();
}
