package ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy;

import ir.rahgozin.loan.retail.client.creditengine.model.CreditStateScoreDto;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Log4j2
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

    public CreditStateAdapterStrategy getAdapterByCreditState(CreditStateScoreDto creditStateStatus) {
        CreditStateStrategyName strategyName;
        log.info("get credit state adapter strategy by credit state status: {}, reason: {}", creditStateStatus.getStatus(), creditStateStatus.getReason());
        switch (creditStateStatus.getStatus()) {
            case BLOCK -> strategyName = CreditStateStrategyName.BLOCK;
            case WAITING -> strategyName = CreditStateStrategyName.WAITING;
            case INPROGRESS -> strategyName = CreditStateStrategyName.IN_PROGRESS;
            case COMPLETED -> strategyName = CreditStateStrategyName.COMPLETED;
            default -> throw new IllegalArgumentException("Unknown credit state adapter strategy");
        }
        log.info("return credit state adapter strategy by credit state status: {}, strategy name: {}", creditStateStatus, strategyName);
        return creditStateAdapters.get(strategyName);
    }

    public CreditStateAdapterStrategy getAdapterBasedOnProductStatus(boolean isWhiteList) {
        log.info("get credit state adapter strategy by product status, is white-list: {}", isWhiteList);
        CreditStateStrategyName strategyName = isWhiteList ? CreditStateStrategyName.WHITE_LIST : CreditStateStrategyName.GRAY_LIST;
        log.info("return credit state adapter strategy by product status, is white-list: {}, strategy name: {}", isWhiteList, strategyName);
        return creditStateAdapters.get(strategyName);
    }
}
