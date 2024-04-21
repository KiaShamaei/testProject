package ir.rahgozin.loan.retail.client.loanestablishment;

import ir.rahgozin.loan.retail.client.loanestablishment.model.GetLoanDto;
import ir.rahgozin.loan.retail.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.retail.model.dto.LoanSummaryOverviewDto;

import java.util.List;
import java.util.Optional;

public interface LoanEstablishmentFeignHandler {

    List<GetLoanDto> getLoansByCifAndProductCodes(String cif, List<String> filteredProductCodes);

    Optional<GetLoanDto> getByLoanApplicationReference(String loanApplicationReferenceNumber);

    GetLoanDto getByLoanAccountNumber(String loanAccountNumber);

    Optional<LoanSummaryDto> getLoanSummary(String loanAccountNumber);

    List<LoanSummaryDto> getLoanSummaryByCif(String cif);

    List<LoanSummaryDto> getLoanSummaryByCifAndProductCodes(String cif, List<String> visibleProductCodes);

    List<LoanSummaryDto> getArchivedLoanSummaryByCif(String cif);

    List<LoanSummaryDto> getInProgressLoanSummaryByCif(String cif);

    Optional<LoanSummaryDto> getLoanSummaryByReferenceNumber(String loanApplicationReference);

    LoanSummaryOverviewDto getLoanSummaryOverviewByCif(String cif);
}
