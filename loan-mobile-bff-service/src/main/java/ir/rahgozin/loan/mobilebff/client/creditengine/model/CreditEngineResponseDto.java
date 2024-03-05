package ir.rahgozin.loan.mobilebff.client.creditengine.model;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class CreditEngineResponseDto {
    BigDecimal availableAmount;
    CreditStateScoreDto state;
    int allocationCount;
    int whitelistCount;
    List<LoanProductCreditStateDto> checkList;

    public enum CreditStateScoreStatus {
        BLOCK, INPROGRESS, COMPLETED, WAITING
    }
}
