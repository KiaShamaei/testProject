package ir.rahgozin.loan.retail.client.loanestablishment;

import ir.rahgozin.loan.retail.model.dto.GetInstallmentsDto;
import ir.rahgozin.loan.retail.model.dto.InstallmentRepaymentDetailsDto;

public interface LoanScheduleRepaymentFeignHandler {
    GetInstallmentsDto getInstallments(String loanAccountNumber);

    InstallmentRepaymentDetailsDto getInstallmentRepaymentDetail(String loanAccountNumber, Integer repaymentNumber);
}
