package ir.rahgozin.loan.mobilebff.client.loanonboarding;

import ir.rahgozin.loan.mobilebff.model.dto.AvailableProductDto;
import ir.rahgozin.loan.mobilebff.model.dto.GetWhatifDto;
import ir.rahgozin.loan.mobilebff.model.dto.ProductStatusDto;

import java.util.List;

public interface ProductOnboardingService {

    List<AvailableProductDto> getAvailableProducts(String cif);

    AvailableProductDto getAvailableProduct(String cif, String productCode);

    List<ProductStatusDto> getProductStatus(String cif, List<String> productCodes);

    GetWhatifDto getWhatIf(String productCode, String cif);

    void validateProduct(String productCode, String cif);

}
