package ir.rahgozin.loan.mobilebff.adapter.condition.impl;

import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.mobilebff.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.mobilebff.exception.MobileExceptionErrorCodeEnum;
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
import java.util.Objects;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OverviewAdapter implements LoanConditionSectionAdapter<LoanConditionSection> {
    final ConditionTemplateMapper conditionTemplateMapper;

    @Override
    public LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto) {
        if (!(dto.getObject() instanceof OverviewDTO)) {
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_CLASS_TYPE_NOT_MATCH);
        }
        OverviewDTO overviewDTO = (OverviewDTO) dto.getObject();
        updateSectionStepsStatus(overviewDTO.getLoanConditionSteps(), Objects.toString(dto.getBundle().get(ConditionSectionBundle.TEMPLATE_STATE)));
        LoanConditionSection.Builder loanConditionSectionBuilder = LoanConditionSection.newBuilder();
        return loanConditionSectionBuilder.setId(dto.getSectionId())
            .setConditionSectionChildId(dto.getSectionChileId())
            .setStateOverview(conditionTemplateMapper.toLoanConditionStatusOverview(overviewDTO)).build();
    }

    private void updateSectionStepsStatus(List<OverviewDTO.LoanConditionStep> loanConditionSteps, String templateStateName) {
        loanConditionSteps.forEach(loanConditionStep -> {
                if (loanConditionStep.getName().isBeforeStep(templateStateName)) {
                    loanConditionStep.setStatus(OverviewDTO.StepStatus.DONE);
                }
                if (loanConditionStep.getName().isSameStep(templateStateName)) {
                    loanConditionStep.setStatus(OverviewDTO.StepStatus.IN_PROGRESS);
                }
                if (loanConditionStep.getName().isAfterStep(templateStateName)) {
                    loanConditionStep.setStatus(OverviewDTO.StepStatus.NOT_INITIATED);
                }
            }
        );
    }


}