package ir.rahgozin.loan.mobilebff.externalservices.loanonboarding;

import ir.rahgozin.loan.loaninterface.loanschedulerepayment.model.dto.GetWhatifDto;
import ir.rahgozin.loan.loaninterface.onboarding.dto.AvailableProductDto;
import ir.rahgozin.loan.loaninterface.onboarding.dto.ProductStatusDto;
import ir.rahgozin.loan.mobilebff.infrastructure.config.SelFeignConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(value = "loanOnboardingClient", url = "${address.loanOnboarding}", configuration = SelFeignConfiguration.class)
public interface LoanOnboardingFeign {

    @GetMapping("api/v1/products/{cif}/available")
    List<AvailableProductDto> getAvailableProduct(@PathVariable(value = "cif", required = true) String cif,
                                                  @RequestParam(value = "productCode", required = false) String productCode);

    @GetMapping("api/v1/products/{cif}/status")
    List<ProductStatusDto> getProductStatus(@PathVariable(value = "cif") String cif,
                                            @RequestParam(value = "productCodes") List<String> productCodes);

    @GetMapping("api/v1/products/whatif")
    GetWhatifDto getWhatif(@RequestBody AvailableProductDto availableProductDto,
                           @RequestParam(value = "cif", required = true) String cif);

    @PostMapping("api/v1/products/{productCode}/validate")
    void validateProduct(@PathVariable String productCode,
                         @RequestParam(value = "cif", required = true) String cif);
}
