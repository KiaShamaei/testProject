package ir.rahgozin.loan.mobilebff.externalservices.conditioncreditstate.client;

import ir.rahgozin.loan.loaninterface.externalservice.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.mobilebff.infrastructure.config.SelFeignConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "creditEngineClient", url = "${address.creditEngine}", configuration = SelFeignConfiguration.class)
public interface CreditEngineFeign {
    @GetMapping("blu/ResponseCreditEngine")
    CreditEngineResponseDto getConditionCreditState(@RequestParam(value = "cif") String cif,
                                                    @RequestParam(value = "productCode") String productCode);
}
