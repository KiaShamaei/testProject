package ir.rahgozin.loan.mobilebff.service.loanapplicationinquiry;

import solutions.saman.bluebank.services.LoanApplicationListArchiveRequest;
import solutions.saman.bluebank.services.LoanApplicationListArchiveResponse;

public interface LoanApplicationInquiryService {
    LoanApplicationListArchiveResponse archiveLoanApplicationInquiry(LoanApplicationListArchiveRequest request);
}
