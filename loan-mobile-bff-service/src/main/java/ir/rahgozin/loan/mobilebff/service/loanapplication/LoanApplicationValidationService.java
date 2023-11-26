package ir.rahgozin.loan.mobilebff.service.loanapplication;

import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.GetLoanApplicationDto;

public interface LoanApplicationValidationService {

    boolean hasValidStatus(GetLoanApplicationDto loanApplicationDto);

}
