package ir.rahgozin.loan.retail.client.creditengine;

import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineUserActionDto;

import java.util.List;

public interface CreditEngineFeignHandler {
    CreditEngineResponseDto getConditionCreditState(String cif, String productCode);

    List<CreditEngineUserActionDto> getUserActions(String cif, String productCode);
}
