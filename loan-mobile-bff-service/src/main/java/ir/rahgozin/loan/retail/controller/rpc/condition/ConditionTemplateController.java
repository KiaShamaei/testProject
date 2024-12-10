package ir.rahgozin.loan.retail.controller.rpc.condition;

import ir.rahgozin.loan.retail.controller.rpc.condition.mapper.ConditionTemplateControllerMapper;
import ir.rahgozin.loan.retail.service.condition.ConditionManagementService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.*;
import solutions.saman.bluebank.services.LoanGetConditionTemplateRequest;
import solutions.saman.bluebank.services.LoanGetConditionTemplateResponse;

@RestController
@RequiredArgsConstructor
@RequestMapping("loan/condition-template")
@Log4j2
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConditionTemplateController {

    final ConditionManagementService service;
    final ConditionTemplateControllerMapper mapper;

    @PostMapping("/get")
    public LoanGetConditionTemplateResponse getConditionTemplate(@RequestHeader("x-request-id") String requestId,
                                                                 @RequestBody LoanGetConditionTemplateRequest request) {
        log.info("Get Template by ProductCode {}, LoanApplicationReference={}",
            request.getLoanConditionTemplateQuery().getProductId(),
            request.getLoanConditionTemplateQuery().getLoanApplicationId());
        return service.getConditionTemplate(mapper.toGetConditionTemplateCommand(requestId, request));
    }
}
