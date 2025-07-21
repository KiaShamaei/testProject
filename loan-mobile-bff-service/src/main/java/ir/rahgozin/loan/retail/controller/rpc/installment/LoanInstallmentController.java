package ir.rahgozin.loan.retail.controller.rpc.installment;

import ir.rahgozin.loan.retail.service.installment.InstallmentService;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.*;
import solutions.saman.bluebank.services.LoanInstallmentRepaymentDetailsRequest;
import solutions.saman.bluebank.services.LoanInstallmentRepaymentDetailsResponse;

@AllArgsConstructor
@Log4j2
@RestController
@RequestMapping("loan/installment")
public class LoanInstallmentController {

    private final InstallmentService installmentService;

    @PostMapping("/repayment/details")
    public LoanInstallmentRepaymentDetailsResponse installmentsRepayment(@RequestHeader("x-request-id") String requestId, @RequestBody LoanInstallmentRepaymentDetailsRequest request) {
        log.info("installmentNumber = {}, loanAccountNumber={}", request.getInstallmentRepaymentDetailQuery().getRepaymentNumber(), request.getInstallmentRepaymentDetailQuery().getLoanAccountId());
        return installmentService.getInstallmentRepaymentDetail(requestId, request);
    }
}
