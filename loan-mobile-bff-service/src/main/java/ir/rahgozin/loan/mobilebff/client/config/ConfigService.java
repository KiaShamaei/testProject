package ir.rahgozin.loan.mobilebff.client.config;

import ir.rahgozin.loan.mobilebff.client.config.model.GetConfigDto;
import ir.rahgozin.loan.mobilebff.model.command.GetHierarchicalConfigCommand;
import ir.rahgozin.loan.mobilebff.model.enumuration.LoanLayoutType;

import java.util.List;

public interface ConfigService {

    GetConfigDto<Boolean> canCustomerCancel(GetHierarchicalConfigCommand hierarchicalConfigCommand);

    GetConfigDto<List<String>> getVisibleProductCodes(String clientId);

    GetConfigDto<List<String>> getVisibleLoanApplicationsProductCodes(String clientId);

    GetConfigDto<Boolean> isDigitalSignatureRequired(String creditProductCode);

    GetConfigDto<LoanLayoutType> getLoanLayoutType(GetHierarchicalConfigCommand hierarchicalConfigCommand);

    GetConfigDto<Long> getInquiryCoolDownCuration();
}
