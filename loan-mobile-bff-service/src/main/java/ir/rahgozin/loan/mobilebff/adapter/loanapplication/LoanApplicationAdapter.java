package ir.rahgozin.loan.mobilebff.adapter.loanapplication;

import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionType;
import solutions.saman.bluebank.LoanApplication;

import javax.annotation.Nullable;


public interface LoanApplicationAdapter {
    LoanApplication adaptLoanApplication(GetLoanApplicationDto loanApplicationDto, SectionType sectionType);

    boolean isInquiryAvailable(GetLoanApplicationDto loanApplicationDto);
}
