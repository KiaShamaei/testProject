package ir.rahgozin.loan.mobilebff.service.condition.strategy;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AdaptedResult<T> {
    final T result;

    public T getResult() {
        return result;
    }
}