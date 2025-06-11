package ir.rahgozin.loan.retail.controller.rpc.guarantee;


import ir.rahgozin.loan.retail.service.guarantee.GuaranteeService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.*;
import solutions.saman.bluebank.services.LoanGetGuaranteeDetailsRequest;
import solutions.saman.bluebank.services.LoanGetGuaranteeDetailsResponse;


@RestController
@RequiredArgsConstructor
@RequestMapping("/loan/guarantee")
@Log4j2
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GuaranteeController {

    final GuaranteeService guaranteeService;

    @PostMapping("details")
    public LoanGetGuaranteeDetailsResponse getLoanGuaranteeDetail(@RequestHeader("x-request-id") String requestId,
                                                                @RequestBody LoanGetGuaranteeDetailsRequest request) {
        log.info("Get guarantee details by guarantee id: {}", request.getGuaranteeId());
        return guaranteeService.getLoanSummaryDetails(requestId, request);
    }
}
