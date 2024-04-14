package ir.rahgozin.loan.retail.client.config;

import ir.rahgozin.loan.retail.client.config.client.ConfigFeign;
import ir.rahgozin.loan.retail.client.config.model.GetConfigDto;
import ir.rahgozin.loan.retail.model.command.GetHierarchicalConfigCommand;
import ir.rahgozin.loan.retail.model.enumuration.LoanLayoutType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConfigFeignHandlerImpl implements ConfigFeignHandler {
    private final ConfigFeign configFeign;

    @Override
    public GetConfigDto<Boolean> canCustomerCancel(GetHierarchicalConfigCommand hierarchicalConfigCommand) {
        throw new IllegalStateException("not used in project");
    }

    @Override
    public GetConfigDto<List<String>> getVisibleProductCodes(String clientId) {
        throw new IllegalStateException("not used in project");
    }

    @Override
    public GetConfigDto<List<String>> getVisibleLoanApplicationsProductCodes(String clientId) {
        throw new IllegalStateException("not used in project");
    }

    @Override
    public GetConfigDto<Boolean> isDigitalSignatureRequired(String creditProductCode) {
        return configFeign.isDigitalSignatureRequired(creditProductCode);
    }

    @Override
    public GetConfigDto<LoanLayoutType> getLoanLayoutType(GetHierarchicalConfigCommand hierarchicalConfigCommand) {
        throw new IllegalStateException("not used in project");
    }

    @Override
    public GetConfigDto<Long> getInquiryCoolDownCuration() {
        return configFeign.getInquiryCoolDownCuration();
    }
}
