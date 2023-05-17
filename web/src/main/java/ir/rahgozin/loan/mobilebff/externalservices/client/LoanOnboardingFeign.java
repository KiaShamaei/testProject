package ir.rahgozin.loan.mobilebff.externalservices.client;

import ir.rahgozin.loan.loaninterface.loanschedulerepayment.model.dto.GetWhatifDto;
import ir.rahgozin.loan.loaninterface.onboarding.dto.AvailableProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "loanOnboardingClient", url = "${address.loanOnboarding}")
public interface LoanOnboardingFeign {

    @GetMapping("api/v1/products/{cif}/available")
    List<AvailableProductDto> getAvailableProduct(@PathVariable(value = "cif", required = true) String cif,
                                                  @RequestParam(value = "productCode", required = false) String productCode);

    @GetMapping("api/v1/products/whatif")
    GetWhatifDto getWhatif(@RequestBody AvailableProductDto availableProductDto,
                           @RequestParam(value = "cif", required = true) String cif);
}
