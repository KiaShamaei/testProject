package ir.rahgozin.loan.retail.client.loanorigination;

import ir.rahgozin.loan.retail.client.loanorigination.model.*;
import ir.rahgozin.loan.retail.model.command.CreateContractDownloadLinkCommand;
import ir.rahgozin.loan.retail.model.command.CreateContractDraftCommand;
import ir.rahgozin.loan.retail.model.command.CreateLoanApplicationCommand;
import ir.rahgozin.loan.retail.model.command.SignLoanApplicationCommand;
import ir.rahgozin.loan.retail.model.dto.*;

import java.util.List;

public interface LoanOriginationFeignHandler {

    GetLoanApplicationDto updateLonaApplication(String loanApplicationReference, UpdateLoanApplicationCommand loanApplication);

    List<GetLoanApplicationDto> getInProgressLoanApplicationsByCif(String cif);

    List<GetLoanApplicationDto> getArchivedLoanApplicationsByCif(String cif);

    List<GetLoanApplicationDto> getLoanApplicationsByCif(String cif);

    List<GetLoanApplicationDto> getLoanApplicationsByCifAndProductCodes(String cif, List<String> creditProductCodes);

    GuaranteeGuarantorDto getGuaranteeGuarantorByCif(String loanApplicationRef,String cif);

    GetLoanApplicationDto signLoanApplication(SignLoanApplicationCommand signLoanApplicationCommand);

    LoanGuaranteeDTO signLoanApplicationByGuarantor(String requestId, String guaranteeId);

    GetLoanApplicationDto getLoanApplicationByReference(String loanApplicationReference);

    GetLoanApplicationDto createLoanApplication(String requestId, CreateLoanApplicationCommand createLoanApplicationDto);

    GetLoanApplicationDto cancelLoanApplication(String requestId, String loanApplicationReference);

    GetLoanApplicationDto reInquiryLoanApplication(String loanApplicationReference);

    DraftContractDto createContractDraft(CreateContractDraftCommand draftCommand);

    String createCustomerContractDownloadLink(CreateContractDownloadLinkCommand createContractDownloadLinkCommand);

    AddCustomerGuarantorDTO addCustomerGuarantor(String requestId, String loanApplicationReference, AddCustomerGuarantorCommand addCustomerGuarantorCommand);

    EditCustomerGuarantorDTO editCustomerGuarantor(String requestId, String loanApplicationReference, EditCustomerGuarantorCommand editCustomerGuarantorCommand);

    GetLoanApplicationDto registerGuarantor(String requestId, String loanApplicationReference);

    LoanGuaranteeDTO getLoanGuaranteeByGuaranteeId(String guaranteeId);

    List<LoanGuaranteeRequestDTO> getLoanGuaranteeRequests();

    LoanGuaranteeDTO acceptGuaranteeRequest(String requestId, String guaranteeId);

    LoanGuaranteeDTO rejectGuaranteeRequest(String requestId, String guaranteeId);

    GuaranteeDetailsDTO getLoanGuaranteeDetails(String requestId, String guaranteeId);

    void deleteGuarantor(String requestId, DeleteCustomerGuarantorCommand deleteCustomerGuarantorCommand);

    LoanDetailResponseDto getLoanDetail(String requestId, String guaranteeId);
}
