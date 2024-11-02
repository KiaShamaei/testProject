package ir.rahgozin.loan.retail.client.loanproduct.model;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DecisionResultDto {
    Integer loanTerm;
    BigDecimal principalAmount;
    BigDecimal interestRate;
    BigDecimal chargeAmount;
}
