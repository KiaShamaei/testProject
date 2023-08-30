package ir.rahgozin.loan.mobilebff.externalservices.client;

import ir.rahgozin.loan.loaninterface.loanorigination.model.command.CreateContractDownloadLinkCommand;
import ir.rahgozin.loan.loaninterface.loanorigination.model.command.CreateContractDraftCommand;
import ir.rahgozin.loan.loaninterface.loanorigination.model.command.CreateLoanApplicationCommand;
import ir.rahgozin.loan.loaninterface.loanorigination.model.command.SignLoanApplicationCommand;
import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.DraftContractDto;
import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.GetLoanApplicationDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(value = "loanOriginationClient", url = "${address.loanOrigination}", configuration = SelFeignConfiguration.class)
public interface LoanOriginationFeign {
    @GetMapping("api/v1/loan-applications")
    List<GetLoanApplicationDto> getLoanApplications(@RequestParam(value = "cif", required = true) String cif,
                                                    @RequestParam(value = "productCode", required = false) List<String> creditProductCodes);

    @PostMapping("/api/v1/loan-applications/{loanApplicationReference}/sign")
    GetLoanApplicationDto signLoanApplication(@RequestParam("loanApplicationReference") String loanApplicationReference,
                                              @RequestBody SignLoanApplicationCommand signLoanApplicationCommand);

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
}
