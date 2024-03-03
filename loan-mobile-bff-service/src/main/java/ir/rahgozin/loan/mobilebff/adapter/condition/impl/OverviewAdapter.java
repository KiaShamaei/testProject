package ir.rahgozin.loan.mobilebff.adapter.condition.impl;

import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.mobilebff.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.mobilebff.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.mobilebff.infrastructure.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.mobilebff.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.mobilebff.service.condition.dto.OverviewDTO;
import ir.rahgozin.loan.mobilebff.service.condition.mapper.ConditionTemplateMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanConditionSection;

import java.util.List;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OverviewAdapter implements LoanConditionSectionAdapter<LoanConditionSection> {
    final ConditionTemplateMapper conditionTemplateMapper;

    @Override
    public LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto) {
        if (!(dto.getObject() instanceof OverviewDTO overviewDTO)) {
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_CLASS_TYPE_NOT_MATCH);
        }
        updateSectionStepsStatus(overviewDTO.getLoanConditionSteps(), (ConditionTemplate.State) dto.getBundle().get(ConditionSectionBundle.TEMPLATE_STATE));
        LoanConditionSection.Builder loanConditionSectionBuilder = LoanConditionSection.newBuilder();
        return loanConditionSectionBuilder.setId(dto.getSectionId())
            .setConditionSectionChildId(dto.getSectionChileId())
            .setStateOverview(conditionTemplateMapper.toLoanConditionStatusOverview(overviewDTO)).build();
    }

    private void updateSectionStepsStatus(List<OverviewDTO.LoanConditionStep> loanConditionSteps, ConditionTemplate.State templateState) {
        OverviewDTO.StepState stepState = conditionTemplateMapper.mapOverviewStepState(templateState);
        loanConditionSteps.forEach(loanConditionStep -> {
                if (loanConditionStep.getName().isBeforeStep(stepState)) {
                    loanConditionStep.setStatus(OverviewDTO.StepStatus.DONE);
                } else if (loanConditionStep.getName().isSameStep(stepState) && stepState.getOrder() > 1) {
                    loanConditionStep.setStatus(OverviewDTO.StepStatus.IN_PROGRESS);
                } else {
                    loanConditionStep.setStatus(OverviewDTO.StepStatus.NOT_INITIATED);
                }
            }
        );
    }


}