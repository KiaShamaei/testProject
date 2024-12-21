package ir.rahgozin.loan.retail.adapter.loanguarantee;

import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeRequestDTO;
import solutions.saman.bluebank.LoanGuarantee;

public interface LoanGuaranteeAdapter {
    LoanGuarantee adaptLoanGuaranteeRequest(LoanGuaranteeRequestDTO loanGuaranteeRequestDTO);
}
