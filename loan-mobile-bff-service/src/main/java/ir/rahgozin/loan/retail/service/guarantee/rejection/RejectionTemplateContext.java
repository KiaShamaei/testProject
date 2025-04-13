package ir.rahgozin.loan.retail.service.guarantee.rejection;

import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.infrastructure.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@Log4j2
public class RejectionTemplateContext {
    private final List<GuaranteeTemplateRejectionStrategy> strategies;

    public RejectionTemplateContext(List<GuaranteeTemplateRejectionStrategy> strategies) {
        this.strategies = strategies.stream().sorted(Comparator.comparingInt(GuaranteeTemplateRejectionStrategy::getPriority)).toList();
    }

    public ConditionTemplate.State getRejectionTemplateState(LoanGuaranteeDTO loanGuaranteeDTO,
                                                             GuarantorDTO currentGuarantor,
                                                             List<GuarantorDTO> otherGuarantors) {
        for (GuaranteeTemplateRejectionStrategy strategy : strategies) {
            ConditionTemplate.State state = strategy.getState(loanGuaranteeDTO, currentGuarantor, otherGuarantors);
            if (state != null) {
                return state;
            }
        }
        log.info("During choosing the Inquiry Reject Template could not find an appropriate template state");
        throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_NOT_FOUND_ONE_SPECIFIC_GUARANTEE_TEMPLATE);
    }
}
