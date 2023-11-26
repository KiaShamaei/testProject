package ir.rahgozin.loan.mobilebff.adapter.loansummary;

import solutions.saman.bluebank.LoanSummary;

import java.util.Optional;

public interface LoanSummaryAdapter {

    Optional<LoanSummary> adaptLoanSummary();
}
