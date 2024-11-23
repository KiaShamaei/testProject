package ir.rahgozin.loan.retail.client.party.client;


import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO;
import ir.rahgozin.loan.retail.infrastructure.config.SelFeignConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(value = "loanOnboardingClient", url = "${address.party}", configuration = SelFeignConfiguration.class)
public interface PartyClient {

    @GetMapping("api/v1/clients/clientnumber/{cif}")
    CustomerInfoDTO getCustomerInfo(@PathVariable("cif") String cif);
}
