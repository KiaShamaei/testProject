package ir.rahgozin.loan.retail.controller.rpc.loan;

import ir.rahgozin.loan.retail.service.facade.SelfFacadeService;
import ir.rahgozin.loan.retail.service.loanautorepayment.LoanAutoRepaymentService;
import ir.rahgozin.loan.retail.service.loaninquiry.LoanInquiryService;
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
    private LoanInquiryService loanInquiryService;
    private LoanAutoRepaymentService loanAutoRepaymentService;

    @PostMapping("list/all")
    public LoanListAllResponse getListAll(@RequestBody LoanListAllRequest request) {
        return loanService.getCustomerLoans(request);
    }

    @PostMapping("list/products")
    public LoanListProductsResponse getListOfProducts(@RequestBody LoanListProductsRequest request) {
        return loanService.getCustomerProducts(request);
    }

    @PostMapping("list/installments")
    public LoanListInstallmentsResponse listInstallments(@RequestBody LoanListInstallmentsRequest request) {
        log.info("listInstallments, loanAccountNumber={}", request.getLoanInstallmentQuery());
        return loanService.getListInstallments(request);
    }

    @PostMapping("contract/sign")
    public LoanSignContractResponse signContract(@RequestHeader("x-request-id") String requestId,
                                                 @RequestBody LoanSignContractRequest request) {
        log.info("signContract, loanApplicationReference={}, app={}, signature={}",
                request.getLoanApplicationId(), getVersionFormatted(request.getContext()),
                request.hasChallenge() ? Base64.getEncoder().encodeToString(request.getChallenge().getSignature().toByteArray()) : "-");
        return loanService.signContract(requestId, request);
    }

    @PostMapping("list/active")
    public LoanListActiveResponse getAllActiveList(@RequestBody LoanListActiveRequest request) {
        return loanInquiryService.activeLoanInquiry(request);
    }

    @PostMapping("list/archive")
    public LoanListArchiveResponse getAllArchiveList(@RequestBody LoanListArchiveRequest request) {
        return loanInquiryService.archivedLoanInquiry(request);
    }

    @PostMapping("auto-repayment/status/update")
    public LoanAutoRepaymentStatusUpdateResponse autoRepaymentStatusUpdate(@RequestHeader("x-request-id") String requestId,
                                                                           @RequestBody LoanAutoRepaymentStatusUpdateRequest request) {
        return loanAutoRepaymentService.updateAutoRepaymentStatus(requestId, request);
    }

    private String getVersionFormatted(RequestContext context) {
        return String.format("%s.%s.%s", Optional.ofNullable(context).map(RequestContext::getApp).map(App::getVersion).map(Version::getMajor).map(Objects::toString).orElse("-"),
                Optional.ofNullable(context).map(RequestContext::getApp).map(App::getVersion).map(Version::getMinor).map(Objects::toString).orElse("-"),
                Optional.ofNullable(context).map(RequestContext::getApp).map(App::getVersion).map(Version::getBuild).map(Objects::toString).orElse("-")
                );
    }
}
