package ir.rahgozin.loan.retail.service.guarantee.impl;

import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.repository.condition.TemplateGuaranteeJourneyRepository;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplateGuaranteeJourney;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapper;
import ir.rahgozin.loan.retail.service.guarantee.GuaranteeTemplateService;
import ir.rahgozin.loan.retail.service.guarantee.rejection.GuarantorRejectionUtil;
import ir.rahgozin.loan.retail.service.guarantee.rejection.RejectionTemplateContext;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import java.util.List;
import static ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate.State.*;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GuaranteeTemplateServiceImpl implements GuaranteeTemplateService {
    TemplateGuaranteeJourneyRepository templateGuaranteeJourneyRepository;
    ConditionTemplateMapper conditionTemplateMapper;
    RejectionTemplateContext rejectionTemplateContext;

    @Override
    public List<ConditionTemplate> getTemplateByJourneyId(Long journeyId) {
        return templateGuaranteeJourneyRepository.findByJourneyId(journeyId)
                .stream().map(ConditionTemplateGuaranteeJourney::getTemplate)
                .toList();
    }

    @Override
    public ConditionTemplate.State getGuaranteeTemplateState(List<GuarantorDTO> guarantors, String cif, LoanGuaranteeDTO loanGuaranteeDTO) {
        var currentGuarantor = guarantors.stream()
                .filter(guarantor -> cif.equals(guarantor.getCif()))
                .findFirst()
                .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));

        List<GuarantorDTO> otherGuarantors = guarantors.stream()
                .filter(guarantorDTO -> !guarantorDTO.getCif().equals(cif))
                .toList();

        if (GuarantorRejectionUtil.isCurrentGuarantorApprovedWithDifferentStatus(guarantors, currentGuarantor)) {
            if (currentGuarantor.getPreviousStatus() != null) {
                if (GuarantorDTO.getAfterInquiryStatuses().contains(currentGuarantor.getPreviousStatus())) {
                    return GUARANTEE_ROLLED_BACK_BECAUSE_GUARANTOR_CHANGED_AFTER_INQUIRY;
                }
            }
            return GUARANTEE_WAITING_FOR_OTHER_APPROVE;
        }
        var loanStatus = loanGuaranteeDTO.getLoanApplicationInfo().getStatus();
        if (loanStatus == LoanGuaranteeDTO.LoanApplicationStatusEnum.WAITING_FOR_INQUIRY) {
            log.info("Waiting for Inquiry Template Selection");
            return GUARANTEE_WAITING_FOR_INQUIRY;
        } else if (loanStatus == LoanGuaranteeDTO.LoanApplicationStatusEnum.INQUIRY_EXPIRED) {
            log.info("Inquiry expired Template Selection");
            return GUARANTEE_INQUIRY_EXPIRED;
        }

        if (loanStatus == LoanGuaranteeDTO.LoanApplicationStatusEnum.INQUIRY_REJECTED) {
            log.info("Inquiry Rejected Template Selection");
            return rejectionTemplateContext.getRejectionTemplateState(loanGuaranteeDTO, currentGuarantor, otherGuarantors);
        }
        var guaranteeWaitingForSignGuarantor = determineSignStatus(loanGuaranteeDTO, currentGuarantor);
        if (guaranteeWaitingForSignGuarantor != null) return guaranteeWaitingForSignGuarantor;
        return conditionTemplateMapper.toTemplateState(currentGuarantor.getStatus());
    }


    private static ConditionTemplate.State determineSignStatus(LoanGuaranteeDTO loanGuaranteeDTO, GuarantorDTO currentGuarantor) {
        if (loanGuaranteeDTO.getLoanApplicationInfo().getStatus().equals(LoanGuaranteeDTO.LoanApplicationStatusEnum.WAITING_FOR_SIGN)) {
            if (Boolean.TRUE.equals(loanGuaranteeDTO.getBorrower().getSigned())) {
                if (currentGuarantor.getStatus().equals(GuarantorDTO.GuarantorStatus.WAITING_FOR_SIGN)) {
                    return GUARANTEE_WAITING_FOR_SIGN_GUARANTOR;
                }
                return GUARANTEE_WAITING_FOR_ESTABLISH;
            } else {
                return GUARANTEE_WAITING_FOR_SIGN_GUARANTOR_AND_CUSTOMER;
            }
        }
        return null;
    }
}
