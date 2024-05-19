package ir.rahgozin.loan.retail.client.loanestablishment;

import ir.rahgozin.loan.retail.model.command.AutoRepaymentChangeStatusCommand;

public interface LoanAutoRepaymentFeignHandler {
    void updateAutoRepaymentStatus(String requestId, String accountNumber, AutoRepaymentChangeStatusCommand command);
}
