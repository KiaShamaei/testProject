package ir.rahgozin.loan.retail.adapter.loan;

import ir.rahgozin.loan.retail.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.retail.model.enumuration.LoanLayoutType;
import solutions.saman.bluebank.Loan;

public interface LoanAdapter {
    Loan buildEstablishedLoan(LoanSummaryDto loanSummaryDto, LoanLayoutType loanLayoutType, boolean downloadableContract);

    Loan buildArchivedLoan(LoanSummaryDto loanSummaryDto, LoanLayoutType loanLayoutType, boolean downloadableContract);
}
