package ir.rahgozin.loan.mobilebff.client.loanonboarding;

import ir.rahgozin.loan.mobilebff.client.loanonboarding.client.LoanOnboardingFeign;
import ir.rahgozin.loan.mobilebff.model.dto.AvailableProductDto;
import ir.rahgozin.loan.mobilebff.model.dto.GetWhatifDto;
import ir.rahgozin.loan.mobilebff.model.dto.ProductStatusDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanOnboardingServiceImpl implements ProductOnboardingService {
    private final LoanOnboardingFeign loanOnboardingFeign;

    @Override
    public List<AvailableProductDto> getAvailableProducts(String cif) {
        return loanOnboardingFeign.getAvailableProduct(cif, null);
    }

    @Override
    public AvailableProductDto getAvailableProduct(String cif, String productCode) {
        return loanOnboardingFeign.getAvailableProduct(cif, productCode).get(0);
    }

    @Override
    public List<ProductStatusDto> getProductStatus(String cif, List<String> productCodes) {
        return loanOnboardingFeign.getProductStatus(cif, productCodes);
    }

    @Override
    public GetWhatifDto getWhatIf(String productCode, String cif) {
        return loanOnboardingFeign.getWhatif(productCode, cif);
    }

    @Override
    public void validateProduct(String productCode, String cif) {
        loanOnboardingFeign.validateProduct(productCode, cif);
    }
}
