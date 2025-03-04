package ir.rahgozin.loan.retail.adapter.condition.impl;

import ir.rahgozin.loan.retail.adapter.condition.ConditionTemplateAdapter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.base.ResponseContext;
import solutions.saman.bluebank.*;
import solutions.saman.bluebank.services.LoanGetConditionTemplateResponse;
import solutions.saman.bluebank.services.LoanGetGuaranteeTemplateResponse;

import java.util.List;
import java.util.Optional;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConditionTemplateAdapterImpl implements ConditionTemplateAdapter {

    @Override
    public LoanConditionTemplateHeader adaptConditionTemplateHeader(String title, String description) {
        LoanConditionTemplateHeader.Builder builder = LoanConditionTemplateHeader.newBuilder();
        Optional.ofNullable(title).ifPresent(builder::setTitle);
        Optional.ofNullable(description).ifPresent(builder::setDescription);
        return builder.build();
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

    @Override
    public LoanGetGuaranteeTemplateResponse adaptGetGuaranteeTemplateResponse(List<LoanConditionSection> loanGuaranteeSections, LoanConditionTemplateFooter templateFooter,
                                                                              LoanConditionTemplateHeader templateHeader, ResponseContext context) {
        return LoanGetGuaranteeTemplateResponse.newBuilder().setLoanGuaranteeTemplate(
                LoanGuaranteeTemplate.newBuilder()
                    .setHeader(templateHeader)
                    .addAllSections(loanGuaranteeSections)
                    .setFooter(templateFooter)
                    .build())
            .setContext(context).build();
    }
}