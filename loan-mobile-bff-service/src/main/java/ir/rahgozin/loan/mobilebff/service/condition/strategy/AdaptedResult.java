package ir.rahgozin.loan.mobilebff.service.condition.strategy;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AdaptedResult<T> {
    private final T result;

    public T getResult() {
        return result;
    }
}