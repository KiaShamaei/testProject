package ir.rahgozin.loan.retail.service.loanapplication;

import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;

public interface LoanApplicationValidationService {

    boolean hasValidStatus(GetLoanApplicationDto loanApplicationDto);

}
