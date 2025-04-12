package ir.rahgozin.loan.retail.adapter.condition.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.dto.DetailedInquiryStatus;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.model.enumuration.ActionStatusEnum;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.dto.MarkdownDTO;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanConditionMarkDown;
import solutions.saman.bluebank.LoanConditionSection;

import java.util.*;
import java.util.stream.Collectors;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MarkdownAdapter implements LoanConditionSectionAdapter<LoanConditionSection> {
    final ConditionTemplateMapper conditionTemplateMapper;

    @Override
    public LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto) {
        GetLoanApplicationDto loanApplicationDto = (GetLoanApplicationDto) dto.getBundle().get(ConditionSectionBundle.LOAN_APPLICATION);
        LoanGuaranteeDTO loanGuaranteeDTO = (LoanGuaranteeDTO) dto.getBundle().get(ConditionSectionBundle.LOAN_GUARANTEE);
        ConditionSection conditionSection = (ConditionSection) dto.getBundle().get(ConditionSectionBundle.CONDITION_SECTION);

        var markdown = (MarkdownDTO) dto.getObject();
        if (Objects.nonNull(loanGuaranteeDTO)) {
            setInquiryRejectedReasonGuarantorGuaranteeSide(loanGuaranteeDTO, markdown);
        } else if (Objects.nonNull(loanApplicationDto)) {
            setInquiryRejectedReasonCustomerBorrowerSide(loanApplicationDto, markdown);
        }
        LoanConditionSection.Builder loanConditionSectionBuilder = LoanConditionSection.newBuilder();
        LoanConditionMarkDown loanConditionMarkDown = conditionTemplateMapper.toLoanConditionMarkDown(markdown);
        return loanConditionSectionBuilder.setId(dto.getSectionId())
            .setConditionSectionChildId(dto.getSectionChileId())
            .setVisible(conditionSection.getVisibleInFrontEnd())
            .setMarkDown(loanConditionMarkDown).build();
    }

    private void setInquiryRejectedReasonCustomerBorrowerSide(GetLoanApplicationDto loanApplicationDto, MarkdownDTO markdown) {
        if (loanApplicationDto.getLoanApplicationStatus().equals(GetLoanApplicationDto.Status.INQUIRY_REJECTED)) {
            Map<String, String> messages = Map.of(
                "SAMAT", MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_BORROWER_INQUIRY_REJECTED_SAMAT),
                "BOUNCED_CHEQUE", MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_BORROWER_INQUIRY_REJECTED_BOUNCE_CHEQUE),
                "SCORE", MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_BORROWER_INQUIRY_REJECTED_SCORE),
                "BLU_BLACKLIST", MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_BORROWER_INQUIRY_REJECTED_BLU_BLACK)
            );
            String reInquiryMessage = loanApplicationDto.getInquiriesResult().entrySet().stream()
                .filter(entry -> !entry.getValue())
                .map(entry -> messages.getOrDefault(entry.getKey(), markdown.getText()))
                .collect(Collectors.joining(", "));
            markdown.setText(markdown.getText().concat(reInquiryMessage));
        }
    }

    private void setInquiryRejectedReasonGuarantorGuaranteeSide(LoanGuaranteeDTO loanGuaranteeDTO, MarkdownDTO markdown) {
        if (loanGuaranteeDTO.getLoanApplicationInfo().getStatus().equals(LoanGuaranteeDTO.LoanApplicationStatusEnum.INQUIRY_REJECTED)) {
            var customerInquiryReason = loanGuaranteeDTO.getBorrower().getInquiryDetail();
            log.info("Inquiry Rejected of customer {}", customerInquiryReason);

            var guarantorCif = SecurityUtils.getCif();
            var currentGuarantor = loanGuaranteeDTO.getGuarantorDetail().getGuarantors()
                .stream().filter(guarantorDTO -> guarantorDTO.getCif().equals(guarantorCif)).findFirst()
                .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));
            var currentGuarantorInquiryReason = currentGuarantor.getInquiryDetail();
            log.info("Inquiry Rejected of Guarantor {}", currentGuarantorInquiryReason);

            markdown.setText(generateGuarantorRejectionMessage(currentGuarantorInquiryReason));

            var hasRejectedCustomer = isCustomerRejected(loanGuaranteeDTO);
            if (currentGuarantor.getStatus().equals(GuarantorDTO.GuarantorStatus.INQUIRY_REJECTED) && Boolean.TRUE.equals(hasRejectedCustomer)) {
                markdown.setTitle(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_GUARANTOR_INQUIRY_REJECTED_AND_BORROWER_TITLE));
            } else if (currentGuarantor.getStatus().equals(GuarantorDTO.GuarantorStatus.INQUIRY_REJECTED) && Boolean.FALSE.equals(hasRejectedCustomer)) {
                markdown.setTitle(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_GUARANTOR_INQUIRY_REJECTED_TITLE));
            }
        }
    }

    private boolean isCustomerRejected(LoanGuaranteeDTO loanGuaranteeDTO) {
        var inquiryDetail = loanGuaranteeDTO.getBorrower().getInquiryDetail();
        return inquiryDetail != null && (
            Objects.equals(inquiryDetail.getSamat(), ActionStatusEnum.FAILED) ||
                Objects.equals(inquiryDetail.getScore(), ActionStatusEnum.FAILED) ||
                Objects.equals(inquiryDetail.getBlackList(), ActionStatusEnum.FAILED) ||
                Objects.equals(inquiryDetail.getBouncedCheque(), ActionStatusEnum.FAILED));
    }

    private String generateGuarantorRejectionMessage(DetailedInquiryStatus inquiryStatus) {
        List<String> reasons = new ArrayList<>();

        if (inquiryStatus.getScore() == ActionStatusEnum.FAILED) {
            return MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_GUARANTOR_INQUIRY_REJECTED_SCORE);
        }
        reasons.add(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_GUARANTOR_INQUIRY_REJECTED_BOUNCE_CHEQUE_AND_SAMAT_PREFIX));
        if (inquiryStatus.getSamat() == ActionStatusEnum.FAILED) {
            reasons.add(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_GUARANTOR_INQUIRY_REJECTED_SAMAT));
        }
        if (inquiryStatus.getBouncedCheque() == ActionStatusEnum.FAILED) {
            reasons.add(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_GUARANTOR_INQUIRY_REJECTED_BOUNCE_CHEQUE));
        }
        reasons.add(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_GUARANTOR_INQUIRY_REJECTED_BOUNCE_CHEQUE_AND_SAMAT_POSTFIX));
        return String.join(" ", reasons);
    }
}