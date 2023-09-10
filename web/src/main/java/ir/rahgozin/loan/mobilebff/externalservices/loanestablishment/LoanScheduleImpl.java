package ir.rahgozin.loan.mobilebff.externalservices.loanestablishment;

import ir.rahgozin.loan.loaninterface.loanschedulerepayment.model.dto.GetInstallmentsDto;
import ir.rahgozin.loan.loaninterface.loanschedulerepayment.port.LoanScheduleRepaymentService;
import ir.rahgozin.loan.mobilebff.externalservices.loanestablishment.client.LoanScheduleFeign;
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
