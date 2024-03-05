package ir.rahgozin.loan.mobilebff.client.loanestablishment;

import ir.rahgozin.loan.mobilebff.model.dto.GetInstallmentsDto;

public interface LoanScheduleRepaymentService {
    GetInstallmentsDto getInstallments(String loanAccountNumber);
}
