package ir.rahgozin.loan.mobilebff.externalservices.loanestablishment.client;

import ir.rahgozin.loan.loaninterface.loanschedulerepayment.model.dto.GetInstallmentsDto;
import ir.rahgozin.loan.mobilebff.infrastructure.config.SelFeignConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(value = "loanScheduleClient", url = "${address.loanSchedule}", configuration = SelFeignConfiguration.class)
public interface LoanScheduleFeign {

    @GetMapping("/api/v1/loans/{loanAccountNumber}/installments")
    GetInstallmentsDto getInstallments(@PathVariable("loanAccountNumber") String loanAccountNumber);
}
