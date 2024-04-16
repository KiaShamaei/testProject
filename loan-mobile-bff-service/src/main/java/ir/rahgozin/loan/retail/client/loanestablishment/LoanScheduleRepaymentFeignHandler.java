package ir.rahgozin.loan.retail.client.loanestablishment;

import ir.rahgozin.loan.retail.model.dto.GetInstallmentsDto;

public interface LoanScheduleRepaymentFeignHandler {
    GetInstallmentsDto getInstallments(String loanAccountNumber);
}
