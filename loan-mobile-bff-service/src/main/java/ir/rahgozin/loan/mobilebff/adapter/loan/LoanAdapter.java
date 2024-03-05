package ir.rahgozin.loan.mobilebff.adapter.loan;

import ir.rahgozin.loan.mobilebff.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.mobilebff.model.enumuration.LoanLayoutType;
import solutions.saman.bluebank.Loan;

public interface LoanAdapter {
    Loan buildEstablishedLoan(LoanSummaryDto loanSummaryDto, LoanLayoutType loanLayoutType);

    Loan buildArchivedLoan(LoanSummaryDto loanSummaryDto, LoanLayoutType loanLayoutType);
}
