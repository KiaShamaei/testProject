package ir.rahgozin.loan.retail.utils;

import ir.rahgozin.loan.retail.model.dto.ActionButton;
import ir.rahgozin.loan.retail.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.retail.model.enumuration.AutoRepaymentChangeLevel;
import ir.rahgozin.loan.retail.model.enumuration.AutomaticRepaymentStatus;
import ir.rahgozin.loan.retail.model.enumuration.DisburseTypeEnum;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Profile("test")
public class LoanSummaryMockHandler {

    public static ActionButton mockActionButton() {
        ActionButton button = new ActionButton();
        button.setSize(ActionButton.LoanActionButtonSize.MEDIUM);
        button.setStyle(ActionButton.LoanActionButtonStyle.TEXT);
        button.setTitle("inProgressLoans");
        button.setDisabled(false);
        button.setAbsoluteAddress(UUID.randomUUID().toString());
        return button;
    }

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
