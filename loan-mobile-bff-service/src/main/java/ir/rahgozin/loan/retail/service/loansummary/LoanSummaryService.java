package ir.rahgozin.loan.retail.service.loansummary;

import ir.rahgozin.loan.retail.model.dto.ActionButton;

import java.util.Optional;

public interface LoanSummaryService {
    Optional<ActionButton> generateLoanSummaryActionButton(boolean canAccessLoanSummaryOverviewData, long inProgressLoansCount,
                                                           Optional<String> loanAccountNumber);
}
