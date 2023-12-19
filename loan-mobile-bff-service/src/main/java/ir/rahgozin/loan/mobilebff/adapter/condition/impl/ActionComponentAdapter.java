package ir.rahgozin.loan.mobilebff.adapter.condition.impl;

import ir.rahgozin.loan.mobilebff.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.mobilebff.service.condition.dto.ActionComponentDTO;
import ir.rahgozin.loan.mobilebff.service.condition.mapper.ConditionTemplateMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanConditionSection;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ActionComponentAdapter implements LoanConditionSectionAdapter<LoanConditionSection> {
    final ConditionTemplateMapper conditionTemplateMapper;
    static final String ICON_NAME = "icon";

    @Override
    public LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto) {
        LoanConditionSection.Builder loanConditionSectionBuilder = LoanConditionSection.newBuilder();
        return loanConditionSectionBuilder.setId(dto.getSectionId())
            .setConditionSectionChildId(dto.getSectionChileId())
            .setActionComponent(conditionTemplateMapper.toLoanConditionActionComponent((ActionComponentDTO) dto.getObject(), ICON_NAME)).build();
    }
}