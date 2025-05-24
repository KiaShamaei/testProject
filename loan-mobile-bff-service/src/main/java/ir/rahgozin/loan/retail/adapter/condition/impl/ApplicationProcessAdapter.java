package ir.rahgozin.loan.retail.adapter.condition.impl;

import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.adapter.loanapplication.LoanApplicationAdapter;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.mapper.ActionButtonMapper;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.dto.ApplicationProcessDTO;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanApplicationProcess;
import solutions.saman.bluebank.LoanConditionSection;

import java.util.Optional;

import static ir.rahgozin.loan.retail.model.enumuration.SectionType.PRIMARY;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ApplicationProcessAdapter implements LoanConditionSectionAdapter<LoanConditionSection> {
    final ConditionTemplateMapper conditionTemplateMapper;
    final ActionButtonMapper actionButtonMapper;
    final LoanApplicationAdapter loanApplicationAdapter;
    @Override
    public LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto) {
        LoanConditionSection.Builder loanConditionSectionBuilder = LoanConditionSection.newBuilder();
        ApplicationProcessDTO processDTO = (ApplicationProcessDTO) dto.getObject();
        ConditionSection conditionSection = (ConditionSection) dto.getBundle().get(ConditionSectionBundle.CONDITION_SECTION);
        GetLoanApplicationDto loanApplicationDto = (GetLoanApplicationDto) Optional.ofNullable(dto.getBundle().get(ConditionSectionBundle.LOAN_APPLICATION))
            .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_APPLICATION_NOT_FOUND));
        processDTO.setLoanApplication(loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, PRIMARY));
        LoanApplicationProcess.Builder loanApplicationProcess = conditionTemplateMapper.toLoanApplicationProcess(processDTO).toBuilder();
        if (processDTO.getButtonAction() != null) {
            loanApplicationProcess.setActionButton(actionButtonMapper.toActionButton(processDTO.getButtonAction()));
        }
        return loanConditionSectionBuilder.setId(dto.getSectionId())
            .setConditionSectionChildId(dto.getSectionChileId())
            .setVisible(conditionSection.getVisibleInFrontEnd())
            .setApplicationProcess(loanApplicationProcess.build()).build();
    }
}