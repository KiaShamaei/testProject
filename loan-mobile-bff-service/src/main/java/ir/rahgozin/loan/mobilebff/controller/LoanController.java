package ir.rahgozin.loan.mobilebff.controller;

import ir.rahgozin.loan.mobilebff.service.SelfFacadeService;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.*;
import solutions.saman.bluebank.services.*;

@AllArgsConstructor
@Log4j2
@RestController
@RequestMapping("loan")
public class LoanController {
    private SelfFacadeService loanService;

    @PostMapping("list/all")
    public LoanListAllResponse getListAll(@RequestBody LoanListAllRequest request) {
        return loanService.getCustomerLoans(request);
    }

    @PostMapping("list/products")
    public LoanListProductsResponse getListOfProducts(@RequestBody LoanListProductsRequest request) {
        return loanService.getCustomerProducts(request);
    }

    @PostMapping("application/initiate")
    public LoanInitiateApplicationResponse getWhatIf(@RequestBody LoanInitiateApplicationRequest request) {
        log.info("getWhatIf, productCode={}", request.getLoanProductId());
        return loanService.getWhatIfDataList(request);
    }

    @PostMapping("application/inquiry")
    public LoanInquiryApplicationResponse reInquiryLoanApplication(@RequestHeader("x-request-id") String requestId,
                                                                   @RequestBody LoanInquiryApplicationRequest request) {
        log.info("reInquiryLoanApplication, loanApplicationReference={}", request.getLoanApplicationId());
        return loanService.reInquiryLoanApplication(requestId, request);
    }

    @PostMapping("application/cancel")
    public LoanCancelApplicationResponse cancelLoan(@RequestHeader("x-request-id") String requestId,
                                                    @RequestBody LoanCancelApplicationRequest request) {
        log.info("cancelLoan, loanApplicationReference={}", request.getLoanApplicationId());
        return loanService.cancelLoanApplication(requestId, request);
    }

    @PostMapping("list/installments")
    public LoanListInstallmentsResponse listInstallments(@RequestBody LoanListInstallmentsRequest request) {
        log.info("listInstallments, loanAccountNumber={}", request.getLoanInstallmentQuery());
        return loanService.getListInstallments(request);
    }

    @PostMapping("application/register")
    public LoanRegisterApplicationResponse registerLoan(@RequestHeader("x-request-id") String requestId,
            @RequestBody LoanRegisterApplicationRequest request) {
        log.info("registerLoan, productCode={}", request.getLoanProductId());
        return loanService.registerLoanApplication(requestId, request);
    }

    @PostMapping("contract/sign")
    public LoanSignContractResponse signContract(@RequestHeader("x-request-id") String requestId,
                                                 @RequestBody LoanSignContractRequest request) {
        log.info("signContract, loanApplicationReference={}", request.getLoanApplicationId());
        return loanService.signContract(requestId, request);
    }

    @PostMapping("application/signature-data")
    public LoanGetSignatureDataResponse getPdfHash(@RequestHeader("x-request-id") String requestId,
                                                   @RequestBody LoanGetSignatureDataRequest request) {
        log.info("getPdfHash, loanApplicationReference={}", request.getLoanApplicationId());
        return loanService.getPdfContractHash(requestId, request);
    }
}
