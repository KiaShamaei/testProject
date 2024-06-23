package ir.rahgozin.loan.retail.adapter.loanapplication;

import ir.rahgozin.loan.retail.adapter.loanapplication.model.ReInquiryAvailabilityDto;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.enumuration.SectionType;
import solutions.saman.bluebank.LoanApplication;


public interface LoanApplicationAdapter {
    LoanApplication adaptLoanApplication(GetLoanApplicationDto loanApplicationDto, SectionType sectionType);

    ReInquiryAvailabilityDto isInquiryAvailable(GetLoanApplicationDto loanApplicationDto);
}
