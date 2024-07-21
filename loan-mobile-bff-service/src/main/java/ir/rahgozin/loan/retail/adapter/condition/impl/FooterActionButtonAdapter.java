package ir.rahgozin.loan.retail.adapter.condition.impl;

import ir.rahgozin.loan.retail.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.adapter.loanapplication.LoanApplicationAdapter;
import ir.rahgozin.loan.retail.adapter.loanapplication.model.ReInquiryAvailabilityDto;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.dto.FooterActionButtonDTO;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanConditionTemplateFooter;

import java.util.Optional;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FooterActionButtonAdapter implements LoanConditionSectionAdapter<LoanConditionTemplateFooter> {
    final ConditionTemplateMapper conditionTemplateMapper;
    final LoanApplicationAdapter loanApplicationAdapter;

    @Override
    public LoanConditionTemplateFooter adapt(LoanConditionSectionAdapterDTO dto) {
        Optional<GetLoanApplicationDto> loanApplicationOptional = Optional.ofNullable(dto.getBundle().get(ConditionSectionBundle.LOAN_APPLICATION))
            .map(GetLoanApplicationDto.class::cast);

        ReInquiryAvailabilityDto reInquiryAvailabilityDto = loanApplicationOptional.map(loanApplicationAdapter::isInquiryAvailable)
                .orElse(null);

        return conditionTemplateMapper.toFooterActionButton((FooterActionButtonDTO) dto.getObject(), reInquiryAvailabilityDto);
    }
}