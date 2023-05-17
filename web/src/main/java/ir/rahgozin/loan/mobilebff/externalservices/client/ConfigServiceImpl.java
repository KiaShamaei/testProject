package ir.rahgozin.loan.mobilebff.externalservices.client;

import ir.rahgozin.loan.loaninterface.config.model.command.GetHierarchicalConfigCommand;
import ir.rahgozin.loan.loaninterface.config.model.dto.GetConfigDto;
import ir.rahgozin.loan.loaninterface.config.model.enumuration.LoanLayoutType;
import ir.rahgozin.loan.loaninterface.config.port.ConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConfigServiceImpl implements ConfigService {
    private final ConfigFeign configFeign;

    @Override
    public GetConfigDto<Boolean> canCustomerCancel(GetHierarchicalConfigCommand hierarchicalConfigCommand) {
        return configFeign.canCustomerCancel(hierarchicalConfigCommand.getCreditProductCode());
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
        return configFeign.getLoanLayoutType(hierarchicalConfigCommand.getCreditProductCode());
    }

    @Override
    public GetConfigDto<Long> getInquiryCoolDownCuration() {
        return configFeign.getInquiryCoolDownCuration();
    }

    @Override
    public GetConfigDto<String> getDescriptionLink() {
        throw new IllegalStateException("not used in project");
    }
}
