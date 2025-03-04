package ir.rahgozin.loan.retail.controller.rpc.guarantee;

import ir.rahgozin.loan.retail.service.guarantee.GuaranteeManagementService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.*;
import solutions.saman.bluebank.services.LoanGetGuaranteeTemplateRequest;
import solutions.saman.bluebank.services.LoanGetGuaranteeTemplateResponse;

@RestController
@RequiredArgsConstructor
@RequestMapping("/loan/guarantee-template")
@Log4j2
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GuaranteeTemplateController {
    final GuaranteeManagementService guaranteeManagementService;

    @PostMapping("get")
    public LoanGetGuaranteeTemplateResponse getGuaranteeTemplate(@RequestHeader("x-request-id") String requestId,
                                                                 @RequestBody LoanGetGuaranteeTemplateRequest request) {
        log.info("Get guarantee template by guarantee id: {}, section id: {}",
                request.getLoanGuaranteeTemplateQuery().getGuaranteeId(),
                request.getLoanGuaranteeTemplateQuery().getGuaranteeSectionId());
        return guaranteeManagementService.getGuaranteeTemplate(requestId, request);
    }
}
