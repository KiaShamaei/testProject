package ir.rahgozin.loan.retail.client.creditengine.client;

import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineCustomerActionDto;
import ir.rahgozin.loan.retail.infrastructure.config.SelfFeignConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@FeignClient(value = "creditEngineClient", url = "${address.creditEngine}", configuration = SelfFeignConfiguration.class)
public interface CreditEngineFeign {
    @GetMapping("ResponseCreditEngine")
    CreditEngineResponseDto getConditionCreditState(@RequestParam(value = "cif") String cif,
                                                    @RequestParam(value = "productCode") String productCode);

    @GetMapping("loan/actions")
    List<CreditEngineCustomerActionDto> getCustomerActions(@RequestParam(value = "cif") String cif,
                                                           @RequestParam(value = "productCode") String productCode,
                                                           @RequestParam(value = "availableAmount") BigDecimal availableAmount);
}
