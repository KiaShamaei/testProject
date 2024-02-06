package ir.rahgozin.loan.mobilebff.adapter.condition.impl;

import ir.rahgozin.loan.mobilebff.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.mobilebff.service.condition.dto.FooterActionButtonDTO;
import ir.rahgozin.loan.mobilebff.service.condition.mapper.ConditionTemplateMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanConditionTemplateFooter;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FooterActionButtonAdapter implements LoanConditionSectionAdapter<LoanConditionTemplateFooter> {
    final ConditionTemplateMapper conditionTemplateMapper;

    @Override
    public LoanConditionTemplateFooter adapt(LoanConditionSectionAdapterDTO dto) {
        return conditionTemplateMapper.toFooterActionButton((FooterActionButtonDTO) dto.getObject());
    }
}