package ir.rahgozin.loan.retail.client.creditengine.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreditStateScoreDto {
    CreditEngineResponseDto.CreditStateScoreStatus status;
    String reason;
}
