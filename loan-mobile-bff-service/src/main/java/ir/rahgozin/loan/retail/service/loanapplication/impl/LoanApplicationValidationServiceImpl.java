package ir.rahgozin.loan.retail.service.loanapplication.impl;

import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.service.loanapplication.LoanApplicationValidationService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LoanApplicationValidationServiceImpl implements LoanApplicationValidationService {
    @Override
    public boolean hasValidStatus(GetLoanApplicationDto loanApplicationDto) {
        return !List.of(GetLoanApplicationDto.Status.WAITING_FOR_APPROVE, GetLoanApplicationDto.Status.WAITING_FOR_COLLATERAL)
                .contains(loanApplicationDto.getLoanApplicationStatus());
    }
}
