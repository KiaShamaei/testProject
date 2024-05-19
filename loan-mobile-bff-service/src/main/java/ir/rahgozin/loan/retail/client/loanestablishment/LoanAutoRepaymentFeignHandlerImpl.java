package ir.rahgozin.loan.retail.client.loanestablishment;

import ir.rahgozin.loan.retail.client.loanestablishment.client.LoanAutoRepaymentFeign;
import ir.rahgozin.loan.retail.model.command.AutoRepaymentChangeStatusCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoanAutoRepaymentFeignHandlerImpl implements LoanAutoRepaymentFeignHandler {
    private final LoanAutoRepaymentFeign loanAutoRepaymentFeign;

    @Override
    public void updateAutoRepaymentStatus(String requestId, String accountNumber, AutoRepaymentChangeStatusCommand command) {
        loanAutoRepaymentFeign.updateAutoRepaymentStatus(requestId, accountNumber, command);
    }
}
