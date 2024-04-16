package ir.rahgozin.loan.retail.utils;

import ir.rahgozin.loan.retail.model.dto.LoanSummaryOverviewDto;
import ir.rahgozin.loan.retail.model.dto.PrimaryLoanSummaryDto;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;
import java.util.List;

@Profile("test")
public class LoanSummaryOverviewMockHandler {
    public LoanSummaryOverviewDto mockLoanSummaryOverviewDto() {
        PrimaryLoanSummaryDto primaryLoanSummaryDto = new PrimaryLoanSummaryDto();
        primaryLoanSummaryDto.setGracePeriod(3);
        primaryLoanSummaryDto.setArrearsDays(5L);
        primaryLoanSummaryDto.setRemainingDays(0);
        primaryLoanSummaryDto.setInGracePeriod(false);
        primaryLoanSummaryDto.setNextRepaymentDate(LocalDate.now().plusDays(28));
        primaryLoanSummaryDto.setNextRepaymentNumber(2);
        primaryLoanSummaryDto.setSettlementFullyGrantMonth(1);
        primaryLoanSummaryDto.setRepaymentParticipates(List.of(PrimaryLoanSummaryDto.RepaymentParticipate.SELF));
        LoanSummaryOverviewDto loanSummaryOverviewDto = new LoanSummaryOverviewDto();
        loanSummaryOverviewDto.setPrimaryLoanSummaryDto(primaryLoanSummaryDto);
        loanSummaryOverviewDto.setCreditProductCodes(List.of("10", "20"));
        loanSummaryOverviewDto.setInProgressLoansCount(2);
        loanSummaryOverviewDto.setInProgressLoansCount(2);
        return loanSummaryOverviewDto;
    }
}
