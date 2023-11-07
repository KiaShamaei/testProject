package ir.rahgozin.loan.mobilebff.controller.loan.rpc;

import ir.rahgozin.loan.mobilebff.service.SelfFacadeService;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.*;
import solutions.saman.base.App;
import solutions.saman.base.RequestContext;
import solutions.saman.base.Version;
import solutions.saman.bluebank.services.*;

import java.util.Base64;
import java.util.Objects;
import java.util.Optional;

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
        log.info("signContract, loanApplicationReference={}, app={}, signature={}",
                request.getLoanApplicationId(), getVersionFormatted(request.getContext()),
                request.hasChallenge() ? Base64.getEncoder().encodeToString(request.getChallenge().getSignature().toByteArray()) : "-");
        return loanService.signContract(requestId, request);
    }

    @PostMapping("application/signature-data")
    public LoanGetSignatureDataResponse getPdfHash(@RequestHeader("x-request-id") String requestId,
                                                   @RequestBody LoanGetSignatureDataRequest request) {
        log.info("getPdfHash, loanApplicationReference={}", request.getLoanApplicationId());
        return loanService.getPdfContractHash(requestId, request);
    }

    private String getVersionFormatted(RequestContext context){
        return String.format("%s.%s.%s", Optional.ofNullable(context).map(RequestContext::getApp).map(App::getVersion).map(Version::getMajor).map(Objects::toString).orElse("-"),
                Optional.ofNullable(context).map(RequestContext::getApp).map(App::getVersion).map(Version::getMinor).map(Objects::toString).orElse("-"),
                Optional.ofNullable(context).map(RequestContext::getApp).map(App::getVersion).map(Version::getBuild).map(Objects::toString).orElse("-")
                );
    }
}
