package ir.rahgozin.loan.retail.client.creditengine;

import ir.rahgozin.loan.retail.client.creditengine.client.CreditEngineFeign;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CreditEngineFeignHandlerImpl implements CreditEngineFeignHandler {
    private final CreditEngineFeign creditEngineFeign;

    @Override
    public CreditEngineResponseDto getConditionCreditState(String cif, String productCode) {
        CreditEngineResponseDto creditEngineResponseDto = creditEngineFeign.getConditionCreditState(cif, productCode);
        if (!Objects.isNull(creditEngineResponseDto.getAvailableAmount())) {
            creditEngineResponseDto.setAvailableAmount(creditEngineResponseDto.getAvailableAmount().setScale(0, RoundingMode.DOWN));
        }
        if (!Objects.isNull(creditEngineResponseDto.getCurrentStepAmount())) {
            creditEngineResponseDto.setCurrentStepAmount(creditEngineResponseDto.getCurrentStepAmount().setScale(0, RoundingMode.DOWN));
        }
        if (!Objects.isNull(creditEngineResponseDto.getMaxLevelAmount())) {
            creditEngineResponseDto.setMaxLevelAmount(creditEngineResponseDto.getMaxLevelAmount().setScale(0, RoundingMode.DOWN));
        }
        return creditEngineResponseDto;
    }
}
