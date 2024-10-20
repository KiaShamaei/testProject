package ir.rahgozin.loan.retail.client.loanonboarding;

import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.loan.retail.client.loanonboarding.client.LoanOnboardingFeign;
import ir.rahgozin.loan.retail.model.dto.AvailableProductDto;
import ir.rahgozin.loan.retail.model.dto.GetWhatifDto;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LoanOnboardingFeignHandlerImpl implements ProductOnboardingFeignHandler {
    private final LoanOnboardingFeign loanOnboardingFeign;

    @Override
    public List<AvailableProductDto> getAvailableProducts(String cif) {
        return loanOnboardingFeign.getAvailableProduct(cif, null)
                .stream().filter(availableProductDto -> Optional.ofNullable(availableProductDto.getMinInstallmentCount()).isPresent() &&
                        availableProductDto.getMinInstallmentCount() > 0 &&
                        (Optional.ofNullable(availableProductDto.getRegistrationDueDate()).isEmpty() ||
                                !CurrentDateUtils.getCurrentLocalDateTime().isAfter(availableProductDto.getRegistrationDueDate())))
                .toList();
    }

    @Override
    public AvailableProductDto getAvailableProduct(String cif, String productCode) {
        return loanOnboardingFeign.getAvailableProduct(cif, productCode).get(0);
    }

    @Override
    public List<ProductStatusDto> getEligibleProductStatus(String cif, List<String> productCodes) {
        return loanOnboardingFeign.getProductStatus(cif, productCodes)
                .stream().filter(productStatusDto -> Optional.ofNullable(productStatusDto.getMinInstallmentCount()).isPresent() &&
                        productStatusDto.getMinInstallmentCount() > 0 &&
                        (Optional.ofNullable(productStatusDto.getRegistrationDueDate()).isEmpty() ||
                                !CurrentDateUtils.getCurrentLocalDateTime().isAfter(productStatusDto.getRegistrationDueDate())))
                .toList();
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
