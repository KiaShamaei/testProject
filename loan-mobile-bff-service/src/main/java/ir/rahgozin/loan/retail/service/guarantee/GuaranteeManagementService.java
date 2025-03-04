package ir.rahgozin.loan.retail.service.guarantee;

import solutions.saman.bluebank.services.LoanGetGuaranteeTemplateRequest;
import solutions.saman.bluebank.services.LoanGetGuaranteeTemplateResponse;

public interface GuaranteeManagementService {
    LoanGetGuaranteeTemplateResponse getGuaranteeTemplate(String requestId, LoanGetGuaranteeTemplateRequest request);
}
