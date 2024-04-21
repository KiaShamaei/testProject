package ir.rahgozin.loan.retail.adapter.creditstate;

import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import solutions.saman.bluebank.LoanProductCreditStateAchievement;
import solutions.saman.bluebank.LoanProductCreditStateInform;

public interface ProductCreditStateAdapter {
    LoanProductCreditStateAchievement buildLoanProductCreditStateAchievement(CreditEngineResponseDto responseDto, String productCode);
    LoanProductCreditStateInform buildLoanProductCreditStateInform(CreditEngineResponseDto responseDto);
}
