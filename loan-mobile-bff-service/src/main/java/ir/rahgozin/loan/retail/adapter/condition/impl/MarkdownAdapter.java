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
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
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
        ConditionTemplate.State templateState = (ConditionTemplate.State) dto.getBundle().get(ConditionSectionBundle.TEMPLATE_STATE);

        var markdown = (MarkdownDTO) dto.getObject();
        if (Objects.nonNull(loanGuaranteeDTO)) {
            setInquiryRejectedReasonGuarantorGuaranteeSide(loanGuaranteeDTO, markdown, templateState);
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

    private void setInquiryRejectedReasonGuarantorGuaranteeSide(LoanGuaranteeDTO loanGuaranteeDTO, MarkdownDTO markdown, ConditionTemplate.State templateState) {
        List<ConditionTemplate.State> withPlaceholderStates = List.of(
                ConditionTemplate.State.GUARANTEE_INQUIRY_REJECTED_GUARANTOR_AND_CUSTOMER_WITH_PLACEHOLDER,
                ConditionTemplate.State.GUARANTEE_INQUIRY_REJECTED_GUARANTOR_WITH_PLACEHOLDER
        );
        if (withPlaceholderStates.contains(templateState) && markdown.getText().contains("%s")) {
            GuarantorDTO guarantorDTO = loanGuaranteeDTO.getGuarantorDetail().getGuarantors().stream()
                    .filter(guarantor -> SecurityUtils.getCif().equals(guarantor.getCif()))
                    .findFirst()
                    .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));
            markdown.setText(markdown.getText().formatted(generateGuarantorRejectionPlaceholders(guarantorDTO.getInquiryDetail())));
        }
    }

    private String generateGuarantorRejectionPlaceholders(DetailedInquiryStatus inquiryStatus) {
        List<String> reasons = new ArrayList<>();
        if (inquiryStatus.getSamat() == ActionStatusEnum.FAILED) {
            reasons.add(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_GUARANTOR_INQUIRY_REJECTED_SAMAT));
        }
        if (inquiryStatus.getBouncedCheque() == ActionStatusEnum.FAILED) {
            reasons.add(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_GUARANTOR_INQUIRY_REJECTED_BOUNCE_CHEQUE));
        }
        return String.join(" و ", reasons);
    }
}