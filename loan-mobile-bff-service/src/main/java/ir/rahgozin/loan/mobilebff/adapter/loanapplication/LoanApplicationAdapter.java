package ir.rahgozin.loan.mobilebff.adapter.loanapplication;

import ir.rahgozin.loan.mobilebff.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionType;
import solutions.saman.bluebank.LoanApplication;

public interface LoanApplicationAdapter {
    LoanApplication adaptLoanApplication(GetLoanApplicationDto loanApplicationDto, SectionType sectionType);

    boolean isInquiryAvailable(GetLoanApplicationDto loanApplicationDto);
}
