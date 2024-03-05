package ir.rahgozin.loan.mobilebff.client.creditengine.model;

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
