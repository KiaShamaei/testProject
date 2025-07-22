package ir.rahgozin.loan.retail.client.loanestablishment.client;

import ir.rahgozin.loan.retail.infrastructure.config.SelfFeignConfiguration;
import ir.rahgozin.loan.retail.model.dto.GetInstallmentsDto;
import ir.rahgozin.loan.retail.model.dto.InstallmentRepaymentDetailsDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(value = "loanScheduleClient", url = "${address.loanSchedule}", configuration = SelfFeignConfiguration.class)
public interface LoanScheduleFeign {

    @GetMapping("/api/v1/loans/{loanAccountNumber}/installments")
    GetInstallmentsDto getInstallments(@PathVariable("loanAccountNumber") String loanAccountNumber);

    @GetMapping("/api/v1/loans/{loanAccountNumber}/installments/{installmentNumber}/repayment/detail")
    InstallmentRepaymentDetailsDto getInstallmentDetails(@PathVariable("loanAccountNumber") String loanAccountNumber,
                                                         @PathVariable("installmentNumber") Integer installmentNumber);
}
