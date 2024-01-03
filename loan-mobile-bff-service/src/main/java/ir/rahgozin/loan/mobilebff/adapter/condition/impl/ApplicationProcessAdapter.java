package ir.rahgozin.loan.mobilebff.adapter.condition.impl;

import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.mobilebff.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.mobilebff.adapter.loanapplication.LoanApplicationAdapter;
import ir.rahgozin.loan.mobilebff.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.mobilebff.service.condition.dto.ApplicationProcessDTO;
import ir.rahgozin.loan.mobilebff.service.condition.mapper.ConditionTemplateMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanApplicationProcess;
import solutions.saman.bluebank.LoanConditionSection;

import java.util.Optional;

import static ir.rahgozin.loan.mobilebff.constants.ConditionConstant.BUCKET_NAME;
import static ir.rahgozin.loan.mobilebff.model.enumuration.SectionType.PRIMARY;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ApplicationProcessAdapter implements LoanConditionSectionAdapter<LoanConditionSection> {
    final ConditionTemplateMapper conditionTemplateMapper;
    final LoanApplicationAdapter loanApplicationAdapter;

    @Override
    public LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto) {
        LoanConditionSection.Builder loanConditionSectionBuilder = LoanConditionSection.newBuilder();
        ApplicationProcessDTO processDTO = (ApplicationProcessDTO) dto.getObject();
        GetLoanApplicationDto loanApplicationDto = (GetLoanApplicationDto) Optional.ofNullable(dto.getBundle().get(ConditionSectionBundle.LOAN_APPLICATION_PROCESS))
            .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_APPLICATION_NOT_FOUND));
        processDTO.setLoanApplication(loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, PRIMARY));
        LoanApplicationProcess.Builder loanApplicationProcess = conditionTemplateMapper.toLoanApplicationProcess(processDTO, BUCKET_NAME).toBuilder();
        if (processDTO.getButtonAction() != null) {
            loanApplicationProcess.setActionButton(conditionTemplateMapper.toLoanActionButton(processDTO.getButtonAction()));
        }
        return loanConditionSectionBuilder.setId(dto.getSectionId())
            .setConditionSectionChildId(dto.getSectionChileId())
            .setApplicationProcess(loanApplicationProcess.build()).build();
    }
}