package ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy;

import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CreditStateAdapterFactory {
    Map<CreditStateStrategyName, CreditStateAdapterStrategy> creditStateAdapters;

    public CreditStateAdapterFactory(List<CreditStateAdapterStrategy> creditStateStrategies) {
        this.creditStateAdapters = creditStateStrategies.stream()
                .collect(Collectors.toMap(CreditStateAdapterStrategy::getStrategy, Function.identity()));
    }

    public CreditStateAdapterStrategy getAdapterByStrategy(CreditStateStrategyName strategyName) {
        return creditStateAdapters.get(strategyName);
    }

    public CreditStateAdapterStrategy getAdapterByCreditState(CreditEngineResponseDto.CreditStateScoreStatus creditStateStatus) {
        CreditStateStrategyName strategyName;
        switch (creditStateStatus) {
            case BLOCK -> strategyName = CreditStateStrategyName.BLOCK;
            case WAITING -> strategyName = CreditStateStrategyName.WAITING;
            case INPROGRESS -> strategyName = CreditStateStrategyName.IN_PROGRESS;
            case COMPLETED -> strategyName = CreditStateStrategyName.COMPLETED;
            default -> throw new IllegalArgumentException("Unknown credit state adapter strategy");
        }
        return creditStateAdapters.get(strategyName);
    }
}
