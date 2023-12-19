package ir.rahgozin.loan.mobilebff.controller.rpc.creditstate;

import ir.rahgozin.loan.mobilebff.service.creditstate.ProductCreditStateManagementService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.*;
import solutions.saman.bluebank.services.GetLoanProductCreditStateRequest;
import solutions.saman.bluebank.services.GetLoanProductCreditStateResponse;

@RestController
@RequiredArgsConstructor
@RequestMapping("loan/product/credit-state")
@Log4j2
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductCreditStateController {

    final ProductCreditStateManagementService productCreditStateManagementService;

    @PostMapping("/get")
    public GetLoanProductCreditStateResponse getProductCreditState(@RequestHeader("x-request-id") String requestId,
                                                                     @RequestBody GetLoanProductCreditStateRequest request) {
        return productCreditStateManagementService.getConditionCreditState(request);
    }
}
