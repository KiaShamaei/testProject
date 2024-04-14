package ir.rahgozin.loan.retail.client.loanestablishment;

import ir.rahgozin.loan.retail.client.loanestablishment.client.LoanScheduleFeign;
import ir.rahgozin.loan.retail.model.dto.GetInstallmentsDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoanScheduleRepaymentFeignHandlerImpl implements LoanScheduleRepaymentFeignHandler {

    private final LoanScheduleFeign loanScheduleFeign;

    @Override
    public GetInstallmentsDto getInstallments(String loanAccountNumber) {
        return loanScheduleFeign.getInstallments(loanAccountNumber);
    }
}
