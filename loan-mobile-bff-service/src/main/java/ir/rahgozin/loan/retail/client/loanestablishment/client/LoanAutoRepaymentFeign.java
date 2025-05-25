package ir.rahgozin.loan.retail.client.loanestablishment.client;

import ir.rahgozin.loan.retail.infrastructure.config.SelfFeignConfiguration;
import ir.rahgozin.loan.retail.model.command.AutoRepaymentChangeStatusCommand;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(value = "loanScheduleClient", url = "${address.autoRepayment}", configuration = SelfFeignConfiguration.class)
public interface LoanAutoRepaymentFeign {

    @PostMapping("/api/v1/loans/{loanAccountNumber}/auto-repayment/change-status")
    void updateAutoRepaymentStatus(@RequestHeader("x-request-id") String requestId,
                                   @PathVariable("loanAccountNumber") String loanAccountNumber,
                                   @RequestBody AutoRepaymentChangeStatusCommand command);
}
