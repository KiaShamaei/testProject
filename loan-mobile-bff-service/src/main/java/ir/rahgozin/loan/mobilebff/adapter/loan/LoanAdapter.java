package ir.rahgozin.loan.mobilebff.adapter.loan;

import ir.rahgozin.loan.loaninterface.config.model.enumuration.LoanLayoutType;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryDto;
import solutions.saman.bluebank.Loan;

public interface LoanAdapter {
    Loan buildEstablishedLoan(LoanSummaryDto loanSummaryDto, LoanLayoutType loanLayoutType);

    Loan buildArchivedLoan(LoanSummaryDto loanSummaryDto, LoanLayoutType loanLayoutType);
}
