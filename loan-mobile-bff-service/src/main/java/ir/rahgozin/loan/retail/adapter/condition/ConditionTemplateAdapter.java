package ir.rahgozin.loan.retail.adapter.condition;

import solutions.saman.base.ResponseContext;
import solutions.saman.bluebank.LoanConditionSection;
import solutions.saman.bluebank.LoanConditionTemplateFooter;
import solutions.saman.bluebank.LoanConditionTemplateHeader;
import solutions.saman.bluebank.services.LoanGetConditionTemplateResponse;
import solutions.saman.bluebank.services.LoanGetGuaranteeTemplateResponse;

import java.util.List;

public interface ConditionTemplateAdapter {

    LoanConditionTemplateHeader adaptConditionTemplateHeader(String title, String description);

    LoanConditionTemplateHeader adaptConditionTemplateHeader(String productName);

    LoanGetConditionTemplateResponse adaptLoanGetConditionTemplateResponse(List<LoanConditionSection> loanConditionSections, LoanConditionTemplateFooter templateFooter,
                                                                           LoanConditionTemplateHeader templateHeader, ResponseContext context);

    LoanGetGuaranteeTemplateResponse adaptGetGuaranteeTemplateResponse(List<LoanConditionSection> loanGuaranteeSections, LoanConditionTemplateFooter templateFooter,
                                                                       LoanConditionTemplateHeader templateHeader, ResponseContext context);
}