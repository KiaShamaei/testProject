package ir.rahgozin.loan.mobilebff.utils;

import ir.rahgozin.loan.loaninterface.establishment.model.dto.InstallmentSummaryDto;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryOverviewDto;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;
import java.util.List;

@Profile("test")
public class LoanSummaryOverviewMockHandler {
    public LoanSummaryOverviewDto mockLoanSummaryOverviewDto() {
        InstallmentSummaryDto installmentSummaryDto = new InstallmentSummaryDto();
        installmentSummaryDto.setGracePeriod(3);
        installmentSummaryDto.setArrearsDays(5L);
        installmentSummaryDto.setRemainingDays(0);
        installmentSummaryDto.setInGracePeriod(false);
        installmentSummaryDto.setNextRepaymentDate(LocalDate.now().plusDays(28));
        installmentSummaryDto.setNextRepaymentNumber(2);
        installmentSummaryDto.setSettlementFullyGrantMonth(1);
        LoanSummaryOverviewDto loanSummaryOverviewDto = new LoanSummaryOverviewDto();
        loanSummaryOverviewDto.setInstallmentSummaryDto(installmentSummaryDto);
        loanSummaryOverviewDto.setCreditProductCodes(List.of("10", "20"));
        loanSummaryOverviewDto.setInProgressLoansCount(2);
        return loanSummaryOverviewDto;
    }
}
