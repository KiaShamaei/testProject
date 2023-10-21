package ir.rahgozin.loan.mobilebff.externalservices.loanestablishment;

import ir.rahgozin.loan.loaninterface.establishment.model.dto.GetLoanDto;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryOverviewDto;
import ir.rahgozin.loan.loaninterface.establishment.port.LoanEstablishmentService;
import ir.rahgozin.loan.mobilebff.externalservices.loanestablishment.client.LoanSummaryFeign;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LoanEstablishmentImpl implements LoanEstablishmentService {
    private final LoanSummaryFeign loanSummaryFeign;


    @Override
    public List<GetLoanDto> getLoansByCifAndProductCodes(String cif, List<String> filteredProductCodes) {
        throw new IllegalStateException("not used in project");
    }

    @Override
    public Optional<GetLoanDto> getByLoanApplicationReference(String loanApplicationReferenceNumber) {
        throw new IllegalStateException("not used in project");
    }

    @Override
    public GetLoanDto getByLoanAccountNumber(String loanAccountNumber) {
        throw new IllegalStateException("not used in project");
    }

    @Override
    public Optional<LoanSummaryDto> getLoanSummary(String loanAccountNumber) {
        return loanSummaryFeign.filter(loanAccountNumber, null, null, null)
                .stream().findFirst();
    }

    @Override
    public List<LoanSummaryDto> getLoanSummaryByCif(String cif) {
        return loanSummaryFeign.filter(null, null, cif, null);
    }

    @Override
    public List<LoanSummaryDto> getLoanSummaryByCifAndProductCodes(String cif, List<String> visibleProductCodes) {
        return loanSummaryFeign.filter(null, null, cif, visibleProductCodes);
    }

    @Override
    public List<LoanSummaryDto> getArchivedLoanSummaryByCif(String cif) {
        return loanSummaryFeign.getArchived(cif);
    }

    @Override
    public List<LoanSummaryDto> getInProgressLoanSummaryByCif(String cif) {
        return loanSummaryFeign.getInProgress(cif);
    }

    @Override
    public Optional<LoanSummaryDto> getLoanSummaryByReferenceNumber(String loanApplicationReference) {
        return loanSummaryFeign.filter(null, loanApplicationReference, null, null)
                .stream().findFirst();
    }

    @Override
    public LoanSummaryOverviewDto getLoanSummaryOverviewByCif(String cif) {
        return loanSummaryFeign.getLoanSummaryOverview(cif);
    }

}
