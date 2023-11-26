package ir.rahgozin.loan.mobilebff.controller.rpc.contract;

import ir.rahgozin.loan.mobilebff.service.facade.SelfFacadeService;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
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

}
