package ir.rahgozin.loan.retail.client.config;

import ir.rahgozin.loan.retail.client.config.model.GetConfigDto;
import ir.rahgozin.loan.retail.model.command.GetHierarchicalConfigCommand;
import ir.rahgozin.loan.retail.model.enumuration.LoanLayoutType;

import java.util.List;

public interface ConfigFeignHandler {

    GetConfigDto<Boolean> canCustomerCancel(GetHierarchicalConfigCommand hierarchicalConfigCommand);

    GetConfigDto<List<String>> getVisibleProductCodes(String clientId);

    GetConfigDto<List<String>> getVisibleLoanApplicationsProductCodes(String clientId);

    GetConfigDto<Boolean> isDigitalSignatureRequired(String creditProductCode);

    GetConfigDto<LoanLayoutType> getLoanLayoutType(GetHierarchicalConfigCommand hierarchicalConfigCommand);

    GetConfigDto<Long> getInquiryCoolDownCuration();
}
