package ir.rahgozin.loan.mobilebff.controller.rpc.condition;

import ir.rahgozin.loan.mobilebff.service.condition.ConditionManagementService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.*;
import solutions.saman.bluebank.LoanConditionTemplateQuery;
import solutions.saman.bluebank.services.LoanGetConditionTemplateRequest;
import solutions.saman.bluebank.services.LoanGetConditionTemplateResponse;

import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("loan/condition-template")
@Log4j2
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConditionTemplateController {

    final ConditionManagementService service;

    @PostMapping("/get")
    public LoanGetConditionTemplateResponse getConditionTemplate(@RequestHeader("x-request-id") String requestId,
                                                                 @RequestBody LoanGetConditionTemplateRequest request) {
        log.info("Get Template by ProductCode {}, LoanApplicationReference={}", request.getLoanConditionTemplateQuery().getLoanApplicationId(),
            request.getLoanConditionTemplateQuery().getProductId());
        return service.getConditionTemplate(requestId, request);
    }


    @GetMapping("/get/{product-id}")
    public LoanGetConditionTemplateResponse mockTest(@RequestHeader("x-request-id") String requestId, @PathVariable(name = "product-id") String productCode
        , @RequestParam(value = "ref-no", required = false) String loanReferenceNumber
        , @RequestParam(value = "child-id", required = false) String conditionSectionId) {
        LoanConditionTemplateQuery.Builder builder = LoanConditionTemplateQuery.newBuilder();

        Optional.ofNullable(loanReferenceNumber).ifPresent(builder::setLoanApplicationId);
        Optional.ofNullable(conditionSectionId).ifPresent(builder::setConditionSectionId);

        builder.setProductId(productCode).build();

        return service.getConditionTemplate(requestId, LoanGetConditionTemplateRequest.newBuilder().setLoanConditionTemplateQuery(builder).build());
    }

}
