package ir.rahgozin.loan.mobilebff.mapper.loanapplication;

import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.GetLoanApplicationDto;
import solutions.saman.bluebank.LoanApplication;


public interface LoanApplicationBuilder {
    LoanApplication buildLoanApplication(GetLoanApplicationDto loanApplicationDto);
}
