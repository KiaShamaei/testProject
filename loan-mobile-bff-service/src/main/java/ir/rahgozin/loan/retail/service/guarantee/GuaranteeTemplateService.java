package ir.rahgozin.loan.retail.service.guarantee;

import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;

import java.util.List;

public interface GuaranteeTemplateService {
    List<ConditionTemplate> getTemplateByJourneyId(Long journeyId);

    ConditionTemplate.State getGuaranteeTemplateState(List<GuarantorDTO> guarantors, String cif, LoanGuaranteeDTO guaranteeInfo);
}
