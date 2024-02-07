package ir.rahgozin.loan.mobilebff.utils;

import org.springframework.context.annotation.Profile;
import solutions.saman.bluebank.LoanAlertLevel;
import solutions.saman.bluebank.LoanHint;

@Profile("test")
public class LoanHintMockHandler {
    public LoanHint mockLoanHint() {
        LoanHint.Builder loanHint = LoanHint.newBuilder();
        loanHint.setMessage("test");
        loanHint.setLevel(LoanAlertLevel.LOAN_ALERT_LEVEL_INFO);
        return loanHint.build();
    }
}
