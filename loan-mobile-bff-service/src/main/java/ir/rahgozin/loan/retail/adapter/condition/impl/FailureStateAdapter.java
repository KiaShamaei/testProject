package ir.rahgozin.loan.retail.adapter.condition.impl;

import ir.rahgozin.loan.retail.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.service.condition.dto.FailureStateDTO;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanConditionFailureState;
import solutions.saman.bluebank.LoanConditionSection;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FailureStateAdapter implements LoanConditionSectionAdapter<LoanConditionSection> {
    final ConditionTemplateMapper conditionTemplateMapper;

    @Override
    public LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto) {
        log.info("adapting failure state, sectionId: {}", dto.getSectionId());
        LoanConditionFailureState conditionFailureState = conditionTemplateMapper.toLoanConditionFailureState((FailureStateDTO) dto.getObject());
        return LoanConditionSection.newBuilder()
                .setFailureState(conditionFailureState)
                .setId(dto.getSectionId())
                .build();
    }
}
