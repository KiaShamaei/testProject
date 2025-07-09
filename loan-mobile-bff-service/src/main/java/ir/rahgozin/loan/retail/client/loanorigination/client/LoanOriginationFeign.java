package ir.rahgozin.loan.retail.client.loanorigination.client;

import ir.rahgozin.loan.retail.client.loanorigination.model.AddCustomerGuarantorCommand;
import ir.rahgozin.loan.retail.client.loanorigination.model.AddCustomerGuarantorDTO;
import ir.rahgozin.loan.retail.client.loanorigination.model.EditCustomerGuarantorCommand;
import ir.rahgozin.loan.retail.client.loanorigination.model.EditCustomerGuarantorDTO;
import ir.rahgozin.loan.retail.infrastructure.config.SelfFeignConfiguration;
import ir.rahgozin.loan.retail.model.command.CreateContractDownloadLinkCommand;
import ir.rahgozin.loan.retail.model.command.CreateContractDraftCommand;
import ir.rahgozin.loan.retail.model.command.CreateLoanApplicationCommand;
import ir.rahgozin.loan.retail.model.command.SignLoanApplicationCommand;
import ir.rahgozin.loan.retail.model.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(value = "loanOriginationClient", url = "${address.loanOrigination}", configuration = SelfFeignConfiguration.class)
public interface LoanOriginationFeign {
    @GetMapping("api/v1/loan-applications")
    List<GetLoanApplicationDto> getLoanApplications(@RequestParam(value = "cif") String cif,
                                                    @RequestParam(value = "productCode", required = false) List<String> creditProductCodes);

    @GetMapping(value = "api/v1/loan-applications?q=inProgress")
    List<GetLoanApplicationDto> getInProgressLoanApplications(@RequestParam(value = "cif") String cif);

    @GetMapping(value = "api/v1/loan-applications?q=archived")
    List<GetLoanApplicationDto> getArchivedLoanApplications(@RequestParam(value = "cif") String cif);

    @PostMapping("/api/v1/loan-applications/{loanApplicationReference}/sign")
    GetLoanApplicationDto signLoanApplication(@RequestParam("loanApplicationReference") String loanApplicationReference,
                                              @RequestBody SignLoanApplicationCommand signLoanApplicationCommand);

    @GetMapping("/api/v1/guarantors/loan-applications/{loanApplicationRef}/{cif}")
    GuaranteeGuarantorDto getGuaranteeGuarantorByCif(@PathVariable("loanApplicationRef") String loanApplicationRef,
                                                     @PathVariable("cif") String cif);

    @PostMapping("/api/v1/guarantors/guarantees/{guaranteeId}/sign")
    LoanGuaranteeDTO signLoanApplicationByGuarantor(@RequestHeader("x-request-id") String requestId,
                                                    @PathVariable("guaranteeId") String guaranteeId);

    @GetMapping("/api/v1/loan-applications/{loanApplicationReference}")
    GetLoanApplicationDto getLoanApplication(@RequestParam("loanApplicationReference") String loanApplicationReference);

    @PostMapping("/api/v1/loan-applications")
    GetLoanApplicationDto createLoanApplication(@RequestHeader("x-request-id") String requestId,
                                                @RequestBody CreateLoanApplicationCommand createLoanApplicationDto);

    @PostMapping("/api/v1/loan-applications/{loanApplicationReference}/cancel")
    GetLoanApplicationDto cancelLoanApplication(@RequestHeader("x-request-id") String requestId,
                                                @RequestParam("loanApplicationReference") String loanApplicationReference);

    @PostMapping("/api/v1/loan-applications/{loanApplicationReference}/reinquiry")
    GetLoanApplicationDto reInquiryLoanApplication(@RequestParam("loanApplicationReference") String loanApplicationReference);

    @PostMapping("/api/v1/loan-applications/{loanApplicationReference}/draft-pdf-contract")
    DraftContractDto draftPdfContract(@RequestParam("loanApplicationReference") String loanApplicationReference,
                                      @RequestBody CreateContractDraftCommand draftCommand);

    @PutMapping("/api/v1/loan-applications/{loanApplicationReference}/contract")
    String createOrGetCustomerContract(@RequestParam("loanApplicationReference") String loanApplicationReference,
                                       @RequestBody CreateContractDownloadLinkCommand createContractDownloadLinkCommand);

    @PostMapping("/api/v1/loan-applications/{loanApplicationReference}/guarantors")
    AddCustomerGuarantorDTO addCustomerGuarantor(@RequestHeader("x-request-id") String requestId,
                                                 @PathVariable("loanApplicationReference") String loanApplicationReference,
                                                 @RequestBody AddCustomerGuarantorCommand addCustomerGuarantorCommand);

    @PostMapping("/api/v1/loan-applications/{loanApplicationReference}/guarantors/edit")
    EditCustomerGuarantorDTO editCustomerGuarantor(@RequestHeader("x-request-id") String requestId,
                                                   @PathVariable("loanApplicationReference") String loanApplicationReference,
                                                   @RequestBody EditCustomerGuarantorCommand editCustomerGuarantorCommand);

    @PostMapping("/api/v1/loan-applications/{loanApplicationReference}/guarantors/register")
    GetLoanApplicationDto registerGuarantor(@RequestHeader("x-request-id") String requestId,
                                            @PathVariable("loanApplicationReference") String loanApplicationReference);

    @GetMapping("/api/v1/guarantors/guarantees/{guaranteeId}")
    LoanGuaranteeDTO getLoanGuaranteeByGuaranteeId(@PathVariable("guaranteeId") String guaranteeId);

    @GetMapping("/api/v1/guarantors/loan-applications")
    List<LoanGuaranteeRequestDTO> getLoanGuaranteeRequests();

    @PostMapping("api/v1/guarantors/guarantees/{guaranteeId}/accept")
    LoanGuaranteeDTO acceptGuaranteeRequest(@RequestHeader("x-request-id") String requestId,
                                            @PathVariable("guaranteeId") String guaranteeId);

    @PostMapping("api/v1/guarantors/guarantees/{guaranteeId}/reject")
    LoanGuaranteeDTO rejectGuaranteeRequest(@RequestHeader("x-request-id") String requestId,
                                            @PathVariable("guaranteeId") String guaranteeId);

    @GetMapping("api/v1/guarantors/guarantees/{guaranteeId}/details")
    GuaranteeDetailsDTO getLoanGuaranteeDetails(@RequestHeader("x-request-id") String requestId,
                                                @PathVariable("guaranteeId") String guaranteeId);

    @DeleteMapping("api/v1/loan-applications/{loanApplicationReference}/guarantors/{guarantorCif}")
    void deleteGuarantor(@RequestHeader("x-request-id") String requestId,
                         @PathVariable("loanApplicationReference") String loanApplicationReference,
                         @PathVariable("guarantorCif") String guarantorCif);

    @GetMapping("api/v1/loans/{loanApplicationReference}/detail")
    LoanDetailResponseDto getLoanDetail(@RequestHeader("x-request-id") String requestId,
                                        @PathVariable("loanApplicationReference") String loanApplicationReference);

}
