package ir.rahgozin.loan.mobilebff.service.loaninquiry.adapter;

import com.google.protobuf.ByteString;
import ir.rahgozin.loan.loaninterface.config.model.enumuration.LoanLayoutType;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryDto;
import solutions.saman.base.ResponseContext;
import solutions.saman.bluebank.Loan;

import javax.annotation.Nullable;

public interface LoanInquiryAdapter {
    ResponseContext buildResponseContext(@Nullable ByteString requestId);

    Loan buildEstablishedLoan(LoanSummaryDto loanSummaryDto, LoanLayoutType loanLayoutType);
}
