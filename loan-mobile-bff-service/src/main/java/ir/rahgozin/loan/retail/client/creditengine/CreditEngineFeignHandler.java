package ir.rahgozin.loan.retail.client.creditengine;

import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineCustomerActionDto;

import java.math.BigDecimal;
import java.util.List;

public interface CreditEngineFeignHandler {
    CreditEngineResponseDto getConditionCreditState(String cif, String productCode);

    List<CreditEngineCustomerActionDto> getCustomerActions(String cif, String productCode, BigDecimal availableAmount);
}
