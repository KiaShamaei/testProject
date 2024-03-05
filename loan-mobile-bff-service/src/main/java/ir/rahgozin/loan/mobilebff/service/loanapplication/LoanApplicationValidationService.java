package ir.rahgozin.loan.mobilebff.service.loanapplication;

import ir.rahgozin.loan.mobilebff.model.dto.GetLoanApplicationDto;

public interface LoanApplicationValidationService {

    boolean hasValidStatus(GetLoanApplicationDto loanApplicationDto);

}
