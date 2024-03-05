package ir.rahgozin.loan.mobilebff.client.creditengine;

import ir.rahgozin.loan.mobilebff.client.creditengine.client.CreditEngineFeign;
import ir.rahgozin.loan.mobilebff.client.creditengine.model.CreditEngineResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreditEngineServiceImpl implements CreditEngineService {
    private final CreditEngineFeign creditEngineFeign;

    @Override
    public CreditEngineResponseDto getConditionCreditState(String cif, String productCode) {
        return creditEngineFeign.getConditionCreditState(cif, productCode);
    }
}
