package ir.rahgozin.loan.mobilebff.service.loaninquiry;

import solutions.saman.bluebank.services.LoanListActiveRequest;
import solutions.saman.bluebank.services.LoanListActiveResponse;

public interface LoanInquiryService {
    LoanListActiveResponse activeLoanInquiry(LoanListActiveRequest request);
}
