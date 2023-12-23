package ir.rahgozin.loan.mobilebff.service.loaninquiry;

import solutions.saman.bluebank.services.LoanListActiveRequest;
import solutions.saman.bluebank.services.LoanListActiveResponse;
import solutions.saman.bluebank.services.LoanListArchiveRequest;
import solutions.saman.bluebank.services.LoanListArchiveResponse;

public interface LoanInquiryService {
    LoanListActiveResponse activeLoanInquiry(LoanListActiveRequest request);
    LoanListArchiveResponse archivedLoanInquiry(LoanListArchiveRequest request);
}
