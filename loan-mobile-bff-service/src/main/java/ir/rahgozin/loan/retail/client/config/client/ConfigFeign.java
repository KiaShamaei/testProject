package ir.rahgozin.loan.retail.client.config.client;

import ir.rahgozin.loan.retail.client.config.model.GetConfigDto;
import ir.rahgozin.loan.retail.infrastructure.config.SelfFeignConfiguration;
import ir.rahgozin.loan.retail.model.enumuration.LoanLayoutType;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

// TEMPORARY.... Delete it
@FeignClient(value = "configClient", url = "${address.loanConfig}", configuration = SelfFeignConfiguration.class)
public interface ConfigFeign {


    @PostMapping("api/v1/configurations/can-customer-cancel")
    GetConfigDto<Boolean> canCustomerCancel(@RequestParam("productCode") String productCode);

    @PostMapping("api/v1/configurations/is-digital-signature-required")
    GetConfigDto<Boolean> isDigitalSignatureRequired(@RequestParam("productCode") String productCode);

    @PostMapping("api/v1/configurations/layout-type")
    GetConfigDto<LoanLayoutType> getLoanLayoutType(@RequestParam("productCode") String productCode);

    @PostMapping("api/v1/configurations/inquiry-cool-down")
    GetConfigDto<Long> getInquiryCoolDownCuration();
}