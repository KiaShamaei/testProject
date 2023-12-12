package ir.rahgozin.loan.mobilebff.service.condition;

import solutions.saman.bluebank.services.LoanGetConditionTemplateRequest;
import solutions.saman.bluebank.services.LoanGetConditionTemplateResponse;

public interface ConditionManagementService {

    LoanGetConditionTemplateResponse getConditionTemplate(String requestId, LoanGetConditionTemplateRequest command);
}
