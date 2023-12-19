package ir.rahgozin.loan.mobilebff.externalservices.conditioncreditstate;

import ir.rahgozin.loan.loaninterface.externalservice.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.loaninterface.externalservice.creditengine.port.CreditEnginePort;
import ir.rahgozin.loan.mobilebff.externalservices.conditioncreditstate.client.CreditEngineFeign;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreditEngineImpl implements CreditEnginePort {
    private final CreditEngineFeign creditEngineFeign;

    @Override
    public CreditEngineResponseDto getConditionCreditState(String cif, String productCode) {
        return creditEngineFeign.getConditionCreditState(cif, productCode);
    }
}
