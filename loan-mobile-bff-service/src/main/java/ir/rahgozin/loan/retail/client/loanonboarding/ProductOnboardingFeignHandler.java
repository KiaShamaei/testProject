package ir.rahgozin.loan.retail.client.loanonboarding;

import ir.rahgozin.loan.retail.model.dto.AvailableProductDto;
import ir.rahgozin.loan.retail.model.dto.GetWhatifDto;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;

import java.util.List;

public interface ProductOnboardingFeignHandler {

    List<AvailableProductDto> getAvailableProducts(String cif);

    AvailableProductDto getAvailableProduct(String cif, String productCode);

    List<ProductStatusDto> getEligibleProductStatus(String cif, List<String> productCodes);

    List<ProductStatusDto> getProductStatus(String cif, List<String> productCodes);

    GetWhatifDto getWhatIf(String productCode, String cif);

    void validateProduct(String productCode, String cif);

}
