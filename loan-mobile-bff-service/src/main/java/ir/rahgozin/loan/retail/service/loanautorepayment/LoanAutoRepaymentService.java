package ir.rahgozin.loan.retail.service.loanautorepayment;

import solutions.saman.bluebank.services.LoanAutoRepaymentStatusUpdateRequest;
import solutions.saman.bluebank.services.LoanAutoRepaymentStatusUpdateResponse;

public interface LoanAutoRepaymentService {
    LoanAutoRepaymentStatusUpdateResponse updateAutoRepaymentStatus(String requestId, LoanAutoRepaymentStatusUpdateRequest request);
}
