package ir.rahgozin.loan.retail.client.loanorigination;

import ir.rahgozin.loan.retail.client.loanorigination.client.LoanOriginationFeign;
import ir.rahgozin.loan.retail.client.loanorigination.model.*;
import ir.rahgozin.loan.retail.model.command.CreateContractDownloadLinkCommand;
import ir.rahgozin.loan.retail.model.command.CreateContractDraftCommand;
import ir.rahgozin.loan.retail.model.command.CreateLoanApplicationCommand;
import ir.rahgozin.loan.retail.model.command.SignLoanApplicationCommand;
import ir.rahgozin.loan.retail.model.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanOriginationFeignHandlerImpl implements LoanOriginationFeignHandler {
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
    public GuaranteeGuarantorDto getGuaranteeGuarantorByCif(String loanApplicationRef, String cif) {
        return loanOriginationFeign.getGuaranteeGuarantorByCif(loanApplicationRef, cif);
    }

    @Override
    public List<GetLoanApplicationDto> getInProgressLoanApplicationsByCif(String cif) {
        return loanOriginationFeign.getInProgressLoanApplications(cif);
    }

    @Override
    public List<GetLoanApplicationDto> getArchivedLoanApplicationsByCif(String cif) {
        return loanOriginationFeign.getArchivedLoanApplications(cif);
    }

    @Override
    public GetLoanApplicationDto signLoanApplication(SignLoanApplicationCommand signLoanApplicationCommand) {
        return loanOriginationFeign.signLoanApplication(signLoanApplicationCommand.getLoanApplicationReference(), signLoanApplicationCommand);
    }

    @Override
    public LoanGuaranteeDTO signLoanApplicationByGuarantor(String requestId, String guaranteeId) {
        return loanOriginationFeign.signLoanApplicationByGuarantor(requestId, guaranteeId);
    }

    @Override
    public GetLoanApplicationDto getLoanApplicationByReference(String loanApplicationReference) {
        return loanOriginationFeign.getLoanApplication(loanApplicationReference);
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
    public DraftContractDto createContractDraft(CreateContractDraftCommand draftCommand) {
        return loanOriginationFeign.draftPdfContract(draftCommand.loanApplicationRef, draftCommand);
    }

    @Override
    public String createCustomerContractDownloadLink(CreateContractDownloadLinkCommand createContractDownloadLinkCommand) {
        return loanOriginationFeign.createOrGetCustomerContract(createContractDownloadLinkCommand.getLoanApplicationRef(), createContractDownloadLinkCommand);
    }

    @Override
    public AddCustomerGuarantorDTO addCustomerGuarantor(String requestId, String loanApplicationReference, AddCustomerGuarantorCommand addCustomerGuarantorCommand) {
        return loanOriginationFeign.addCustomerGuarantor(requestId, loanApplicationReference, addCustomerGuarantorCommand);
    }

    @Override
    public EditCustomerGuarantorDTO editCustomerGuarantor(String requestId, String loanApplicationReference, EditCustomerGuarantorCommand editCustomerGuarantorCommand) {
        return loanOriginationFeign.editCustomerGuarantor(requestId, loanApplicationReference, editCustomerGuarantorCommand);
    }

    @Override
    public GetLoanApplicationDto registerGuarantor(String requestId, String loanApplicationReference) {
        return loanOriginationFeign.registerGuarantor(requestId, loanApplicationReference);
    }

    @Override
    public LoanGuaranteeDTO getLoanGuaranteeByGuaranteeId(String guaranteeId) {
        return loanOriginationFeign.getLoanGuaranteeByGuaranteeId(guaranteeId);
    }

    public List<LoanGuaranteeRequestDTO> getLoanGuaranteeRequests() {
        return loanOriginationFeign.getLoanGuaranteeRequests();
    }

    @Override
    public LoanGuaranteeDTO acceptGuaranteeRequest(String requestId, String guaranteeId) {
        return loanOriginationFeign.acceptGuaranteeRequest(requestId, guaranteeId);
    }

    @Override
    public LoanGuaranteeDTO rejectGuaranteeRequest(String requestId, String guaranteeId) {
        return loanOriginationFeign.rejectGuaranteeRequest(requestId, guaranteeId);
    }

    @Override
    public GuaranteeDetailsDTO getLoanGuaranteeDetails(String requestId, String guaranteeId) {
        return loanOriginationFeign.getLoanGuaranteeDetails(requestId, guaranteeId);
    }

    @Override
    public void deleteGuarantor(String requestId, DeleteCustomerGuarantorCommand deleteCustomerGuarantorCommand) {
        loanOriginationFeign.deleteGuarantor(requestId, deleteCustomerGuarantorCommand.getApplicationId(), deleteCustomerGuarantorCommand.getGuarantorCif());
    }

    @Override
    public LoanDetailResponseDto getLoanDetail(String requestId, String loanApplicationReference) {
        return loanOriginationFeign.getLoanDetail(requestId, loanApplicationReference);
    }
}
