package ir.rahgozin.loan.mobilebff.client.loanorigination;

import ir.rahgozin.loan.mobilebff.client.loanorigination.model.UpdateLoanApplicationCommand;
import ir.rahgozin.loan.mobilebff.model.command.CreateContractDownloadLinkCommand;
import ir.rahgozin.loan.mobilebff.model.command.CreateContractDraftCommand;
import ir.rahgozin.loan.mobilebff.model.command.CreateLoanApplicationCommand;
import ir.rahgozin.loan.mobilebff.model.command.SignLoanApplicationCommand;
import ir.rahgozin.loan.mobilebff.model.dto.DraftContractDto;
import ir.rahgozin.loan.mobilebff.model.dto.GetLoanApplicationDto;

import java.util.List;

public interface LoanOriginationService {

    GetLoanApplicationDto updateLonaApplication(String loanApplicationReference, UpdateLoanApplicationCommand loanApplication);

    List<GetLoanApplicationDto> getInProgressLoanApplicationsByCif(String cif);

    List<GetLoanApplicationDto> getArchivedLoanApplicationsByCif(String cif);

    List<GetLoanApplicationDto> getLoanApplicationsByCif(String cif);

    List<GetLoanApplicationDto> getLoanApplicationsByCifAndProductCodes(String cif, List<String> creditProductCodes);

    GetLoanApplicationDto signLoanApplication(SignLoanApplicationCommand signLoanApplicationCommand);

    GetLoanApplicationDto getLoanApplicationByReference(String loanApplicationReference);

    GetLoanApplicationDto createLoanApplication(String requestId, CreateLoanApplicationCommand createLoanApplicationDto);

    GetLoanApplicationDto cancelLoanApplication(String requestId, String loanApplicationReference);

    GetLoanApplicationDto reInquiryLoanApplication(String loanApplicationReference);

    DraftContractDto createContractDraft(CreateContractDraftCommand draftCommand);

    String createCustomerContractDownloadLink(CreateContractDownloadLinkCommand createContractDownloadLinkCommand);
}
