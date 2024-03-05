package ir.rahgozin.loan.mobilebff.client.config.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
public class GetConfigDto<V> {
    String key;
    V value;
}
