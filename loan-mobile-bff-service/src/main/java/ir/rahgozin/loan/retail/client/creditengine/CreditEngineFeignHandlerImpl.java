package ir.rahgozin.loan.retail.client.creditengine;

import ir.rahgozin.loan.retail.client.creditengine.client.CreditEngineFeign;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreditEngineFeignHandlerImpl implements CreditEngineFeignHandler {
    private final CreditEngineFeign creditEngineFeign;

    @Override
    public CreditEngineResponseDto getConditionCreditState(String cif, String productCode) {
        return creditEngineFeign.getConditionCreditState(cif, productCode);
    }
}
