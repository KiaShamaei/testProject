package ir.rahgozin.loan.mobilebff.adapter.condition;

import ir.rahgozin.loan.mobilebff.service.condition.dto.FooterActionButtonDTO;
import solutions.saman.base.ResponseContext;
import solutions.saman.bluebank.*;
import solutions.saman.bluebank.services.LoanGetConditionTemplateResponse;

import java.util.List;

public interface ConditionTemplateAdapter {

    LoanConditionTemplateHeader adaptConditionTemplateHeader(String title, String description);

    LoanConditionTemplateHeader adaptConditionTemplateHeader(String productName);

    LoanConditionTemplateFooter adaptConditionTemplateFooter(FooterActionButtonDTO footerActionButtonDTO);

    LoanGetConditionTemplateResponse adaptLoanGetConditionTemplateResponse(List<LoanConditionSection> loanConditionSections, LoanConditionTemplateFooter templateFooter,
                                                                           LoanConditionTemplateHeader templateHeader, ResponseContext context);
}