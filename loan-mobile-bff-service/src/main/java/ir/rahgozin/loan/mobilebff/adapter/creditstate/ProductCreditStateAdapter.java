package ir.rahgozin.loan.mobilebff.adapter.creditstate;

import com.google.protobuf.ByteString;
import ir.rahgozin.loan.loaninterface.externalservice.creditengine.model.CreditEngineResponseDto;
import solutions.saman.base.ResponseContext;
import solutions.saman.bluebank.LoanProductCreditStateAchievement;
import solutions.saman.bluebank.LoanProductCreditStateInform;

import javax.annotation.Nullable;

public interface ProductCreditStateAdapter {
    ResponseContext buildResponseContext(@Nullable ByteString requestId);
    LoanProductCreditStateAchievement buildLoanProductCreditStateAchievement(CreditEngineResponseDto responseDto, String productCode);
    LoanProductCreditStateInform buildLoanProductCreditStateInform(CreditEngineResponseDto responseDto);
}
