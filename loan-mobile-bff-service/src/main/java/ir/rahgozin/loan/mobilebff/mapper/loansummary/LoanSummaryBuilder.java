package ir.rahgozin.loan.mobilebff.mapper.loansummary;

import solutions.saman.bluebank.LoanSummary;

import java.util.Optional;

public interface LoanSummaryBuilder {

    Optional<LoanSummary> buildLoanSummary();
}
