package ir.rahgozin.loan.retail.client.loanproduct.model;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DecisionResultDto {
    Integer loanTerm;
    BigDecimal principalAmount;
    BigDecimal interestRate;
    BigDecimal chargeAmount;
}
