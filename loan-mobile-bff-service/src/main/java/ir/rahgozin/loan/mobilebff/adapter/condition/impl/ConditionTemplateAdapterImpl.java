package ir.rahgozin.loan.mobilebff.adapter.condition.impl;

import ir.rahgozin.loan.mobilebff.adapter.condition.ConditionTemplateAdapter;
import ir.rahgozin.loan.mobilebff.service.condition.dto.FooterActionButtonDTO;
import ir.rahgozin.loan.mobilebff.service.condition.mapper.ConditionTemplateMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.base.ResponseContext;
import solutions.saman.bluebank.*;
import solutions.saman.bluebank.services.LoanGetConditionTemplateResponse;

import java.util.List;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConditionTemplateAdapterImpl implements ConditionTemplateAdapter {

    final ConditionTemplateMapper conditionTemplateMapper;

    @Override
    public LoanConditionTemplateHeader adaptConditionTemplateHeader(String title, String description) {
        return LoanConditionTemplateHeader.newBuilder().setTitle(title)
            .setDescription(description).build();
    }

    @Override
    public LoanConditionTemplateHeader adaptConditionTemplateHeader(String productName) {
        return LoanConditionTemplateHeader.newBuilder().setTitle(productName).build();
    }

    @Override
    public LoanConditionTemplateFooter adaptConditionTemplateFooter(FooterActionButtonDTO footerActionButtonDTO) {
        LoanConditionTemplateFooter.Builder loanConditionTemplateFooterBuilder = LoanConditionTemplateFooter.newBuilder();
        return loanConditionTemplateFooterBuilder.addAllActionButtons(conditionTemplateMapper.toLoanActionButtonList(footerActionButtonDTO.getActionButtons())).build();
    }

    @Override
    public LoanGetConditionTemplateResponse adaptLoanGetConditionTemplateResponse(List<LoanConditionSection> loanConditionSections, LoanConditionTemplateFooter templateFooter,
                                                                                  LoanConditionTemplateHeader templateHeader, ResponseContext context) {
        return LoanGetConditionTemplateResponse.newBuilder().setLoanConditionTemplate(
                LoanConditionTemplate.newBuilder()
                    .setHeader(templateHeader)
                    .addAllSections(loanConditionSections)
                    .setFooter(templateFooter)
                    .build())
            .setContext(context).build();
    }
}