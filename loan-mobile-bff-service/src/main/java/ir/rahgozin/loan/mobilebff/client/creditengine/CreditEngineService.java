package ir.rahgozin.loan.mobilebff.client.creditengine;

import ir.rahgozin.loan.mobilebff.client.creditengine.model.CreditEngineResponseDto;

public interface CreditEngineService {
    CreditEngineResponseDto getConditionCreditState(String cif, String productCode);
}
