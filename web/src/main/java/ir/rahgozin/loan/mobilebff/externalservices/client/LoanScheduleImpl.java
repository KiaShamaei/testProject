package ir.rahgozin.loan.mobilebff.externalservices.client;

import ir.rahgozin.loan.loaninterface.loanschedulerepayment.model.dto.GetInstallmentsDto;
import ir.rahgozin.loan.loaninterface.loanschedulerepayment.port.LoanScheduleRepaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoanScheduleImpl implements LoanScheduleRepaymentService {
    private final LoanScheduleFeign loanScheduleFeign;

    @Override
    public GetInstallmentsDto getInstallments(String loanAccountNumber) {
        return loanScheduleFeign.getInstallments(loanAccountNumber);
    }
}
