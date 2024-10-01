package ir.rahgozin.loan.retail.adapter.condition.impl;

import ir.rahgozin.loan.retail.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.service.condition.dto.MarkdownDTO;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanConditionMarkDown;
import solutions.saman.bluebank.LoanConditionSection;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MarkdownAdapter implements LoanConditionSectionAdapter<LoanConditionSection> {
    final ConditionTemplateMapper conditionTemplateMapper;

    @Override
    public LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto) {
        LoanConditionSection.Builder loanConditionSectionBuilder = LoanConditionSection.newBuilder();
        LoanConditionMarkDown loanConditionMarkDown = conditionTemplateMapper.toLoanConditionMarkDown((MarkdownDTO) dto.getObject());
        return loanConditionSectionBuilder.setId(dto.getSectionId())
            .setConditionSectionChildId(dto.getSectionChileId())
            .setMarkDown(loanConditionMarkDown).build();
    }
}