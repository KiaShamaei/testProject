package ir.rahgozin.loan.retail.service.whatif.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RepaymentOptions {
    Integer numberOfRepayments;
    BigDecimal repaymentAmount;
    BigDecimal lastRepaymentAmount;
    BigDecimal loanAmountPlusInterest;
    BigDecimal loanPrincipalAmount;
    BigDecimal loanInterestAmount;
    BigDecimal discountAmount;
    BigDecimal interestRate;
    BigDecimal disburseFeeAmount;
}
