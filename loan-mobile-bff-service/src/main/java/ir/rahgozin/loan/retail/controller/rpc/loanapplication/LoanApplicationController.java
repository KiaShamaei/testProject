package ir.rahgozin.loan.retail.controller.rpc.loanapplication;

import ir.rahgozin.loan.retail.infrastructure.validatior.Validator;
import ir.rahgozin.loan.retail.service.facade.SelfFacadeService;
import ir.rahgozin.loan.retail.service.guarantee.GuaranteeService;
import ir.rahgozin.loan.retail.service.guarantor.GuarantorService;
import ir.rahgozin.loan.retail.service.loanapplicationinquiry.LoanApplicationInquiryService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.*;
import solutions.saman.bluebank.services.*;

@Log4j2
@RestController
@RequestMapping("loan/application")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoanApplicationController {

    SelfFacadeService loanService;
    LoanApplicationInquiryService loanApplicationInquiryService;
    GuarantorService guarantorService;
    GuaranteeService guaranteeService;

    @PostMapping("register")
    public LoanRegisterApplicationResponse registerLoan(@RequestHeader("x-request-id") String requestId,
                                                        @RequestBody LoanRegisterApplicationRequest request) {
        log.info("registerLoan, productCode={}", request.getLoanProductId());
        return loanService.registerLoanApplication(requestId, request);
    }

    @PostMapping("inquiry")
    public LoanInquiryApplicationResponse reInquiryLoanApplication(@RequestHeader("x-request-id") String requestId,
                                                                   @RequestBody LoanInquiryApplicationRequest request) {
        log.info("reInquiryLoanApplication, loanApplicationReference={}", request.getLoanApplicationId());
        return loanService.reInquiryLoanApplication(requestId, request);
    }

    @PostMapping("cancel")
    public LoanCancelApplicationResponse cancelLoan(@RequestHeader("x-request-id") String requestId,
                                                    @RequestBody LoanCancelApplicationRequest request) {
        log.info("cancelLoan, loanApplicationReference={}", request.getLoanApplicationId());
        return loanService.cancelLoanApplication(requestId, request);
    }

    @PostMapping("signature-data")
    public LoanGetSignatureDataResponse getPdfHash(@RequestHeader("x-request-id") String requestId,
                                                   @RequestBody LoanGetSignatureDataRequest request) {
        log.info("getPdfHash, loanApplicationReference={}", request.getLoanApplicationId());
        return loanService.getPdfContractHash(requestId, request);
    }

    @PostMapping("list/archive")
    public LoanApplicationListArchiveResponse getAllArchiveList(@RequestBody LoanApplicationListArchiveRequest request) {
        return loanApplicationInquiryService.archiveLoanApplicationInquiry(request);
    }

    @PostMapping("guarantor/add")
    @Validator(name = "loanApplicationId", notEmpty = true, regex = Validator.ValidationType.DIGIT_AND_LETTER)
    public LoanApplicationAddGuarantorResponse addGuarantor(@RequestHeader("x-request-id") String requestId,
                                                            @RequestBody LoanApplicationAddGuarantorRequest request) {
        return guarantorService.addGuarantor(requestId, request);
    }

    @PostMapping("guarantor/register")
    @Validator(name = "loanApplicationId", notEmpty = true, regex = Validator.ValidationType.DIGIT_AND_LETTER)
    public LoanApplicationRegisterGuarantorResponse registerGuarantor(@RequestHeader("x-request-id") String requestId,
                                                                      @RequestBody LoanApplicationRegisterGuarantorRequest request) {
        return guarantorService.register(requestId, request);
    }

    @PostMapping("guarantee/accept")
    @Validator(name = "guaranteeId", notEmpty = true, regex = Validator.ValidationType.DIGIT_AND_LETTER)
    public LoanApplicationAcceptGuaranteeResponse acceptGuarantee(@RequestHeader("x-request-id") String requestId,
                                                                  @RequestBody LoanApplicationAcceptGuaranteeRequest request) {
        return guaranteeService.acceptGuarantee(requestId, request);
    }

    @PostMapping("guarantee/reject")
    @Validator(name = "guaranteeId", notEmpty = true, regex = Validator.ValidationType.DIGIT_AND_LETTER)
    public LoanApplicationRejectGuaranteeResponse rejectGuarantee(@RequestHeader("x-request-id") String requestId,
                                                                  @RequestBody LoanApplicationRejectGuaranteeRequest request) {
        return guaranteeService.rejectGuarantee(requestId, request);
    }

    @PostMapping("guarantee/details")
    @Validator(name = "guaranteeId", notEmpty = true, regex = Validator.ValidationType.DIGIT_AND_LETTER)
    public LoanGetApplicationGuaranteeDetailsResponse getLoanApplicationGuaranteeDetails(@RequestHeader("x-request-id") String requestId,
                                                                                         @RequestBody LoanGetApplicationGuaranteeDetailsRequest request) {
        return guaranteeService.getDetails(requestId, request);
    }

    @PostMapping("guarantor/delete")
    @Validator(name = "loanApplicationId", notEmpty = true, regex = Validator.ValidationType.DIGIT_AND_LETTER)
    @Validator(name = "customerId", notEmpty = true, regex = Validator.ValidationType.DIGIT_AND_LETTER)
    public LoanApplicationDeleteGuarantorResponse deleteGuarantor(@RequestHeader("x-request-id") String requestId,
                                                                  @RequestBody LoanApplicationDeleteGuarantorRequest request) {
        return guarantorService.deleteGuarantor(requestId, request);
    }

}
