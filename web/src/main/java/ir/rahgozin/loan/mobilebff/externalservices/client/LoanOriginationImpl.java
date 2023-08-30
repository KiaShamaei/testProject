package ir.rahgozin.loan.mobilebff.externalservices.client;

import ir.rahgozin.loan.loaninterface.loanorigination.model.command.*;
import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.DraftContractDto;
import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.loaninterface.loanorigination.port.LoanOriginationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanOriginationImpl implements LoanOriginationService {
    private final LoanOriginationFeign loanOriginationFeign;

    @Override
    public GetLoanApplicationDto updateLonaApplication(String loanApplicationReference, UpdateLoanApplicationCommand loanApplication) {
        throw new IllegalStateException("not used in project");
    }

    @Override
    public List<GetLoanApplicationDto> getLoanApplicationsByCif(String cif) {
        return loanOriginationFeign.getLoanApplications(cif, null);
    }

    @Override
    public List<GetLoanApplicationDto> getLoanApplicationsByCifAndProductCodes(String cif, List<String> creditProductCodes) {
        return loanOriginationFeign.getLoanApplications(cif, creditProductCodes);
    }

    @Override
    public GetLoanApplicationDto getLoanApplicationByReferenceNumber(String loanApplicationReference) {
        throw new IllegalStateException("not used in project");
    }

    @Override
    public GetLoanApplicationDto signLoanApplication(SignLoanApplicationCommand signLoanApplicationCommand) {
        return loanOriginationFeign.signLoanApplication(signLoanApplicationCommand.getLoanApplicationReference(), signLoanApplicationCommand);
    }

    @Override
    public GetLoanApplicationDto getLoanApplicationByReference(String loanApplicationReference) {
        return loanOriginationFeign.getLoanApplication(loanApplicationReference);
    }

    @Override
    public GetLoanApplicationDto getLonaApplicationByCifAndReference(String cif, String loanApplicationReference) {
        throw new IllegalStateException("not used in project");
    }

    @Override
    public GetLoanApplicationDto createLoanApplication(String requestId, CreateLoanApplicationCommand createLoanApplicationDto) {
        return loanOriginationFeign.createLoanApplication(requestId, createLoanApplicationDto);
    }

    @Override
    public GetLoanApplicationDto cancelLoanApplication(String requestId, String loanApplicationReference) {
        return loanOriginationFeign.cancelLoanApplication(requestId, loanApplicationReference);
    }

    @Override
    public GetLoanApplicationDto reInquiryLoanApplication(String loanApplicationReference) {
        return loanOriginationFeign.reInquiryLoanApplication(loanApplicationReference);
    }

    @Override
    public void expireLoanApplication(String loanApplicationReference) {
        throw new IllegalStateException("not used in project");
    }

    @Override
    public GetLoanApplicationDto cancelAfterEstablished(String requestId, String loanApplicationReference) {
        throw new IllegalStateException("not used in project");
    }

    @Override
    public DraftContractDto createContractDraft(CreateContractDraftCommand draftCommand) {
        return loanOriginationFeign.draftPdfContract(draftCommand.loanApplicationRef, draftCommand);
    }

    @Override
    public String createCustomerContractDownloadLink(CreateContractDownloadLinkCommand createContractDownloadLinkCommand) {
        return loanOriginationFeign.createOrGetCustomerContract(createContractDownloadLinkCommand.getLoanApplicationRef(), createContractDownloadLinkCommand);
    }
}
