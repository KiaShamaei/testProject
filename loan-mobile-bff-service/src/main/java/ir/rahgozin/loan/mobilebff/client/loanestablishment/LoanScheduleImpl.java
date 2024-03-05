package ir.rahgozin.loan.mobilebff.client.loanestablishment;

import ir.rahgozin.loan.mobilebff.client.loanestablishment.client.LoanScheduleFeign;
import ir.rahgozin.loan.mobilebff.model.dto.GetInstallmentsDto;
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
