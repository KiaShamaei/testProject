package ir.rahgozin.loan.mobilebff.externalservices.loanonboarding;

import ir.rahgozin.loan.loaninterface.loanschedulerepayment.model.dto.GetWhatifDto;
import ir.rahgozin.loan.loaninterface.onboarding.dto.AvailableProductDto;
import ir.rahgozin.loan.loaninterface.onboarding.dto.ProductStatusDto;
import ir.rahgozin.loan.loaninterface.onboarding.port.ProductOnboardingPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanOnboardingImpl implements ProductOnboardingPort {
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
    public GetWhatifDto getWhatif(AvailableProductDto availableProductDto, String cif) {
        return loanOnboardingFeign.getWhatif(availableProductDto, cif);
    }

    @Override
    public void validateProduct(String productCode, String cif) {
        loanOnboardingFeign.validateProduct(productCode, cif);
    }
}
