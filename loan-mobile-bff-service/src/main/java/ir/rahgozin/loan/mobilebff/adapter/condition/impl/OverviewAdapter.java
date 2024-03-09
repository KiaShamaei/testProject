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

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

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
        boolean foundInProgress = false;
        boolean firstStep = true;

        for (OverviewDTO.LoanConditionStep step : loanConditionSteps) {
            if (step.getName().equals(stepState)) {
                step.setStatus(firstStep ? OverviewDTO.StepStatus.NOT_INITIATED : OverviewDTO.StepStatus.IN_PROGRESS);
                foundInProgress = true;
            } else if (foundInProgress) {
                step.setStatus(OverviewDTO.StepStatus.NOT_INITIATED);
            } else {
                step.setStatus(OverviewDTO.StepStatus.DONE);
            }
            firstStep = false;
        }
    }
}