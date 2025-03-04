package ir.rahgozin.loan.retail.service.guarantee;

import solutions.saman.bluebank.services.LoanApplicationAcceptGuaranteeRequest;
import solutions.saman.bluebank.services.LoanApplicationAcceptGuaranteeResponse;
import solutions.saman.bluebank.services.LoanApplicationRejectGuaranteeRequest;
import solutions.saman.bluebank.services.LoanApplicationRejectGuaranteeResponse;

public interface GuaranteeService {
    LoanApplicationAcceptGuaranteeResponse acceptGuarantee(String requestId, LoanApplicationAcceptGuaranteeRequest request);

    LoanApplicationRejectGuaranteeResponse rejectGuarantee(String requestId, LoanApplicationRejectGuaranteeRequest request);
}