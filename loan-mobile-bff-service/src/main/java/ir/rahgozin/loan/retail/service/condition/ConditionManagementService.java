package ir.rahgozin.loan.retail.service.condition;

import ir.rahgozin.loan.retail.service.condition.dto.GetConditionTemplateCommand;
import solutions.saman.bluebank.services.LoanGetConditionTemplateResponse;

public interface ConditionManagementService {

    LoanGetConditionTemplateResponse getConditionTemplate(GetConditionTemplateCommand request);
}
