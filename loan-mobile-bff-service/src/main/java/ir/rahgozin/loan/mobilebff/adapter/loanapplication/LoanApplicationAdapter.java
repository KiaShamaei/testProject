package ir.rahgozin.loan.mobilebff.adapter.loanapplication;

import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.GetLoanApplicationDto;
import solutions.saman.bluebank.LoanApplication;


public interface LoanApplicationAdapter {
    LoanApplication adaptLoanApplication(GetLoanApplicationDto loanApplicationDto);
}
