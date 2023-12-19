package ir.rahgozin.loan.mobilebff.adapter.condition.impl;

import ir.rahgozin.loan.mobilebff.adapter.condition.ConditionTemplateAdapter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.base.ResponseContext;
import solutions.saman.bluebank.LoanConditionSection;
import solutions.saman.bluebank.LoanConditionTemplate;
import solutions.saman.bluebank.LoanConditionTemplateFooter;
import solutions.saman.bluebank.LoanConditionTemplateHeader;
import solutions.saman.bluebank.services.LoanGetConditionTemplateResponse;

import java.util.List;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConditionTemplateAdapterImpl implements ConditionTemplateAdapter {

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