package ir.rahgozin.loan.mobilebff.utils;

import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.loaninterface.establishment.model.enumuration.AutoRepaymentChangeLevel;
import ir.rahgozin.loan.loaninterface.establishment.model.enumuration.AutomaticRepaymentStatus;
import ir.rahgozin.loan.loaninterface.establishment.model.enumuration.DisburseTypeEnum;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDate;

@Profile("test")
public class LoanSummaryDtoMockHandler {

    public LoanSummaryDto mockLoanSummaryDto(LoanSummaryDto.Status status) {
        LoanSummaryDto loanSummaryDto = new LoanSummaryDto();
        loanSummaryDto.setStatus(status);
        loanSummaryDto.setDisburseType(DisburseTypeEnum.SAVING_ACCOUNT);
        loanSummaryDto.setLoanAccountNumber("611821525000152992");
        loanSummaryDto.setTotalPaidAmount(BigDecimal.ZERO);
        loanSummaryDto.setTotalUnpaidAmount(BigDecimal.TEN);
        loanSummaryDto.setTotalPenaltyAmount(BigDecimal.ZERO);
        loanSummaryDto.setTotalPrincipalAmount(BigDecimal.valueOf(7L));
        loanSummaryDto.setHasPartialPaid(false);
        loanSummaryDto.setNumberOfInstallments(12);
        loanSummaryDto.setNumberOfPaidInstallments(0);
        loanSummaryDto.setAutomaticRepaymentStatus(AutomaticRepaymentStatus.AUTOMATIC);
        loanSummaryDto.setAutoRepaymentChangeLevel(AutoRepaymentChangeLevel.SELF);
        loanSummaryDto.setDisburseDate(LocalDate.now());
        loanSummaryDto.setNextRepaymentDate(LocalDate.now());
        loanSummaryDto.setLoanIban("IR140561611821525000145121");
        return loanSummaryDto;
    }
}
