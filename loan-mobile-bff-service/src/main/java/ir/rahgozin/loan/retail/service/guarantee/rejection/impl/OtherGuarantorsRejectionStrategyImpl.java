package ir.rahgozin.loan.retail.service.guarantee.rejection.impl;

import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.service.guarantee.rejection.GuaranteeTemplateRejectionStrategy;
import ir.rahgozin.loan.retail.service.guarantee.rejection.GuarantorRejectionUtil;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.List;

import static ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate.State.*;

@Service
@Log4j2
public class OtherGuarantorsRejectionStrategyImpl implements GuaranteeTemplateRejectionStrategy {

    @Override
    public int getPriority() {
        return 3;
    }

    @Override
    public ConditionTemplate.State getState(LoanGuaranteeDTO loanGuaranteeDTO, GuarantorDTO currentGuarantor, List<GuarantorDTO> otherGuarantors) {
        boolean otherGuarantorRejected = otherGuarantors.stream().anyMatch(GuarantorRejectionUtil::isGuarantorRejected);
        boolean customerRejected = GuarantorRejectionUtil.isCustomerRejected(loanGuaranteeDTO);

        log.info("Choosing the Inquiry Reject Template based on customerRejected: {} and otherGuarantorRejected: {}", customerRejected, otherGuarantorRejected);
        if (customerRejected && otherGuarantorRejected) {
            return GUARANTEE_INQUIRY_REJECTED_OTHER_GUARANTOR_AND_CUSTOMER;
        } else if (customerRejected) {
            return GUARANTEE_INQUIRY_REJECTED_CUSTOMER;
        } else if (otherGuarantorRejected) {
            return GUARANTEE_INQUIRY_REJECTED_OTHER_GUARANTOR;
        }
        return null;
    }
}
