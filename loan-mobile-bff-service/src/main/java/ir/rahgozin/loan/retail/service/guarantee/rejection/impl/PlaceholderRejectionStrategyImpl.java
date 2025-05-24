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
import static ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate.State.GUARANTEE_INQUIRY_REJECTED_GUARANTOR;

@Service
@Log4j2
public class PlaceholderRejectionStrategyImpl implements GuaranteeTemplateRejectionStrategy {

    @Override
    public int getPriority() {
        return 2;
    }

    @Override
    public ConditionTemplate.State getState(LoanGuaranteeDTO loanGuaranteeDTO, GuarantorDTO currentGuarantor, List<GuarantorDTO> otherGuarantors) {
        if (!GuarantorRejectionUtil.isGuarantorRejected(currentGuarantor)) {
            return null; // Not applicable.
        }
        boolean hasPlaceholder = GuarantorRejectionUtil.hasPlaceholder(currentGuarantor);
        boolean customerRejected = GuarantorRejectionUtil.isCustomerRejected(loanGuaranteeDTO);

        log.info("Choosing the Inquiry Reject Template based on hasPlaceholder: {}, customerRejected: {}", hasPlaceholder, customerRejected);
        if (hasPlaceholder && customerRejected) {
            return GUARANTEE_INQUIRY_REJECTED_GUARANTOR_AND_CUSTOMER_WITH_PLACEHOLDER;
        } else if (hasPlaceholder) {
            return GUARANTEE_INQUIRY_REJECTED_GUARANTOR_WITH_PLACEHOLDER;
        }


        //when current guarantor rejection has not placeholder
        log.info("Choosing the Inquiry Reject Template based on just customerRejected: {}", customerRejected);
        if (customerRejected) {
            return GUARANTEE_INQUIRY_REJECTED_GUARANTOR_AND_CUSTOMER;
        } else {
            return GUARANTEE_INQUIRY_REJECTED_GUARANTOR;
        }
    }
}
