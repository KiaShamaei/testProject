package ir.rahgozin.loan.retail.client.creditengine.model;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CreditEngineResponseDto {
    BigDecimal availableAmount;
    BigDecimal maxLevelAmount;
    BigDecimal minLevelAmount;
    BigDecimal currentStepAmount;
    CreditStateScoreDto state;
    int allocationCount;
    int whitelistCount;
    List<LoanProductCreditStateDto> checkList;

    public enum CreditStateScoreStatus {
        BLOCK, INPROGRESS, COMPLETED, WAITING
    }
}
