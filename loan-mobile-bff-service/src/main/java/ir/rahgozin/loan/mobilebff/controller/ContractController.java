package ir.rahgozin.loan.mobilebff.controller;

import ir.rahgozin.loan.common.exception.ErrorCodeEnumInterface;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.mobilebff.service.SelfFacadeService;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import solutions.saman.bluebank.services.ContractGetTermsRequest;
import solutions.saman.bluebank.services.ContractGetTermsResponse;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@RestController
@RequestMapping("contract")
public class ContractController {

    SelfFacadeService selfFacadeService;

    @PostMapping("terms/get")
    public ContractGetTermsResponse getTerms(@RequestHeader("x-request-id") String requestId,
                                             @RequestBody ContractGetTermsRequest request) {
        return selfFacadeService.getContractTerms(requestId, request);
    }

    @PostMapping("test")
    public void test() {
        throw new LoanGeneralException(new ErrorCodeEnumInterface() {
            @Override
            public HttpStatus getHttpStatus() {
                return HttpStatus.FORBIDDEN;
            }

            @Override
            public String getErrorName() {
                return "error.filter.chain.invalid.final.result";
            }

            @Override
            public String getErrorCode() {
                return "error.filter.chain.invalid.final.result";
            }
        });
    }


}
