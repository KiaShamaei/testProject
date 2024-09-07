package ir.rahgozin.loan.retail.controller.rpc.loanapplication;

import ir.rahgozin.loan.retail.infrastructure.validatior.Validator;
import ir.rahgozin.loan.retail.service.preinitiate.PreInitiateService;
import ir.rahgozin.loan.retail.service.whatif.WhatIfService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import solutions.saman.bluebank.services.LoanApplicationPreInitiateRequest;
import solutions.saman.bluebank.services.LoanApplicationPreInitiateResponse;
import solutions.saman.bluebank.services.LoanInitiateApplicationRequest;
import solutions.saman.bluebank.services.LoanInitiateApplicationResponse;

@Log4j2
@RestController
@RequestMapping("loan/application")
@RequiredArgsConstructor
public class WhatIfController {
    final PreInitiateService preInitiateService;
    final WhatIfService whatIfService;

    @PostMapping("initiate")
    @Validator(name = "loanProductId", regex = Validator.ValidationType.OLD_ID)
    @Validator(name = "loanApplicationInitiateQuery.loanProductId", regex = Validator.ValidationType.OLD_ID)
    public LoanInitiateApplicationResponse getWhatIf(@RequestBody LoanInitiateApplicationRequest request) {
        log.info("getWhatIf, productCode={}", request.getLoanProductId().isEmpty() ? request.getLoanApplicationInitiateQuery().getLoanProductId() : request.getLoanProductId());

        return whatIfService.whatIf(request);
    }


    @PostMapping("pre-initiate")
    @Validator(name = "loanApplicationPreInitiateQuery.loanProductId", regex = Validator.ValidationType.DIGIT)
    public LoanApplicationPreInitiateResponse preInitiate(@RequestBody LoanApplicationPreInitiateRequest request) {
        log.info("preInitiate request for product {}", request.getLoanApplicationPreInitiateQuery().getLoanProductId());
        return preInitiateService.preInitiate(request);
    }
}
