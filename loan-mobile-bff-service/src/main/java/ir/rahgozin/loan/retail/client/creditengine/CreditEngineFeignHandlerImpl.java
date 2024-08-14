package ir.rahgozin.loan.retail.client.creditengine;

import ir.rahgozin.loan.retail.client.creditengine.client.CreditEngineFeign;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CreditEngineFeignHandlerImpl implements CreditEngineFeignHandler {
    private final CreditEngineFeign creditEngineFeign;

    @Override
    public CreditEngineResponseDto getConditionCreditState(String cif, String productCode) {
        CreditEngineResponseDto creditEngineResponseDto = creditEngineFeign.getConditionCreditState(cif, productCode);
        Optional.ofNullable(creditEngineResponseDto.getAvailableAmount())
                .ifPresent(amount -> creditEngineResponseDto.setAvailableAmount(amount.setScale(0, RoundingMode.DOWN)));
        Optional.ofNullable(creditEngineResponseDto.getMaxLevelAmount())
                .ifPresent(amount -> creditEngineResponseDto.setMaxLevelAmount(amount.setScale(0, RoundingMode.DOWN)));
        Optional.ofNullable(creditEngineResponseDto.getMinLevelAmount())
                .ifPresent(amount -> creditEngineResponseDto.setMinLevelAmount(amount.setScale(0, RoundingMode.DOWN)));
        Optional.ofNullable(creditEngineResponseDto.getCurrentStepAmount())
                .ifPresent(amount -> creditEngineResponseDto.setCurrentStepAmount(amount.setScale(0, RoundingMode.DOWN)));
        return creditEngineResponseDto;
    }
}
