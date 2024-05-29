package ir.rahgozin.loan.retail.client.creditengine;

import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;

public interface CreditEngineFeignHandler {
    CreditEngineResponseDto getConditionCreditState(String cif, String productCode);
}
