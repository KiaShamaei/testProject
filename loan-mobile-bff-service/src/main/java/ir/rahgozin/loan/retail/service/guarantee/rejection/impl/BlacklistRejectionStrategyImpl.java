package ir.rahgozin.loan.retail.service.guarantee.rejection.impl;

import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.service.guarantee.rejection.GuaranteeTemplateRejectionStrategy;
import ir.rahgozin.loan.retail.service.guarantee.rejection.GuarantorRejectionUtil;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.List;

import static ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate.State.GUARANTEE_INQUIRY_REJECTED_GUARANTOR_BLACK_LIST;
import static ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate.State.GUARANTEE_INQUIRY_REJECTED_GUARANTOR_BLACK_LIST_AND_CUSTOMER;

@Service
@Log4j2
public class BlacklistRejectionStrategyImpl implements GuaranteeTemplateRejectionStrategy {

    @Override
    public int getPriority() {
        return 1;
    }

    @Override
    public ConditionTemplate.State getState(LoanGuaranteeDTO loanGuaranteeDTO, GuarantorDTO currentGuarantor, List<GuarantorDTO> otherGuarantors) {
        if (!GuarantorRejectionUtil.isGuarantorRejected(currentGuarantor)) {
            return null; // Not applicable.
        }

        boolean isBlackListRejected = GuarantorRejectionUtil.isBlackListRejectedGuarantor(currentGuarantor);
        boolean customerRejected = GuarantorRejectionUtil.isCustomerRejected(loanGuaranteeDTO);
        log.info("Choosing the Inquiry Reject Template based on isBlackListRejected: {}, customerRejected: {}", isBlackListRejected, customerRejected);

        if (isBlackListRejected && customerRejected) {
            return GUARANTEE_INQUIRY_REJECTED_GUARANTOR_BLACK_LIST_AND_CUSTOMER;
        } else if (isBlackListRejected) {
            return GUARANTEE_INQUIRY_REJECTED_GUARANTOR_BLACK_LIST;
        }
        return null;
    }
}
