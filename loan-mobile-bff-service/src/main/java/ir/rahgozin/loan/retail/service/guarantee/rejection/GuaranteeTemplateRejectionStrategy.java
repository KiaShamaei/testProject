package ir.rahgozin.loan.retail.service.guarantee.rejection;

import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;

import java.util.List;

public interface GuaranteeTemplateRejectionStrategy {
    ConditionTemplate.State getState(LoanGuaranteeDTO loanGuaranteeDTO, GuarantorDTO currentGuarantor, List<GuarantorDTO> otherGuarantors);

    // In some cases, if we don't consider priority of checking, it chose a wrong template state
    int getPriority();
}
