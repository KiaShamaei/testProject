package ir.rahgozin.loan.retail.utils.mockhandler;

import ir.rahgozin.loan.retail.model.dto.LoanSummaryOverviewDto;
import ir.rahgozin.loan.retail.model.dto.PrimaryLoanSummaryDto;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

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
        primaryLoanSummaryDto.setLoanAccountNumber(UUID.randomUUID().toString());
        primaryLoanSummaryDto.setRepaymentParticipates(List.of(PrimaryLoanSummaryDto.RepaymentParticipate.SELF));
        LoanSummaryOverviewDto loanSummaryOverviewDto = new LoanSummaryOverviewDto();
        loanSummaryOverviewDto.setPrimaryLoanSummaryDto(primaryLoanSummaryDto);
        loanSummaryOverviewDto.setCreditProductCodes(List.of("10", "20"));
        loanSummaryOverviewDto.setInProgressLoansCount(2);
        return loanSummaryOverviewDto;
    }

    public LoanSummaryOverviewDto mockCustomLoanSummaryOverviewDto(List<PrimaryLoanSummaryDto.RepaymentParticipate> repaymentParticipates,
                                                                   List<String> creditProductCodes) {
        PrimaryLoanSummaryDto primaryLoanSummaryDto = new PrimaryLoanSummaryDto();
        primaryLoanSummaryDto.setGracePeriod(3);
        primaryLoanSummaryDto.setArrearsDays(5L);
        primaryLoanSummaryDto.setRemainingDays(0);
        primaryLoanSummaryDto.setInGracePeriod(false);
        primaryLoanSummaryDto.setNextRepaymentDate(LocalDate.now().plusDays(28));
        primaryLoanSummaryDto.setNextRepaymentNumber(2);
        primaryLoanSummaryDto.setSettlementFullyGrantMonth(1);
        primaryLoanSummaryDto.setLoanAccountNumber(UUID.randomUUID().toString());
        primaryLoanSummaryDto.setRepaymentParticipates(repaymentParticipates);
        LoanSummaryOverviewDto loanSummaryOverviewDto = new LoanSummaryOverviewDto();
        loanSummaryOverviewDto.setPrimaryLoanSummaryDto(primaryLoanSummaryDto);
        loanSummaryOverviewDto.setCreditProductCodes(creditProductCodes);
        loanSummaryOverviewDto.setInProgressLoansCount(2);
        return loanSummaryOverviewDto;
    }
}
