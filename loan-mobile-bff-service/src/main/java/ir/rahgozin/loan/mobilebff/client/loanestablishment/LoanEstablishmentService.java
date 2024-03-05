package ir.rahgozin.loan.mobilebff.client.loanestablishment;

import ir.rahgozin.loan.mobilebff.client.loanestablishment.model.GetLoanDto;
import ir.rahgozin.loan.mobilebff.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.mobilebff.model.dto.LoanSummaryOverviewDto;

import java.util.List;
import java.util.Optional;

public interface LoanEstablishmentService {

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
