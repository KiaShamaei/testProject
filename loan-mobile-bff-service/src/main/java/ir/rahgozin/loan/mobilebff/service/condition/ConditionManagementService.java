package ir.rahgozin.loan.mobilebff.service.condition;

import ir.rahgozin.loan.mobilebff.service.condition.dto.GetConditionTemplateCommand;
import solutions.saman.bluebank.services.LoanGetConditionTemplateResponse;

public interface ConditionManagementService {

    LoanGetConditionTemplateResponse getConditionTemplate(GetConditionTemplateCommand request);
}
