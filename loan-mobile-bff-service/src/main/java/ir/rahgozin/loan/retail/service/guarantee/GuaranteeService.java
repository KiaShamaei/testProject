package ir.rahgozin.loan.retail.service.guarantee;

import solutions.saman.bluebank.services.*;

public interface GuaranteeService {
    LoanApplicationAcceptGuaranteeResponse acceptGuarantee(String requestId, LoanApplicationAcceptGuaranteeRequest request);

    LoanApplicationRejectGuaranteeResponse rejectGuarantee(String requestId, LoanApplicationRejectGuaranteeRequest request);

    LoanGetApplicationGuaranteeDetailsResponse getDetails(String requestId, LoanGetApplicationGuaranteeDetailsRequest request);

    LoanGetGuaranteeDetailsResponse getLoanSummaryDetails(String requestId, LoanGetGuaranteeDetailsRequest request);
}