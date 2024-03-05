package ir.rahgozin.loan.mobilebff.model.dto;

import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

@Getter
@Setter
public class GetWhatifDto {
    BigDecimal maxLoanAmount;
    @Deprecated
    BigDecimal disburseFee;
    BigDecimal stepUpAmount;
    Integer maxNumberOfRepayments;
    @Deprecated
    BigDecimal interestRate;
    BigDecimal commissionRate;
    Long creditProductCode;
    Integer settlementFullyGrantMonth;
    ArrayList<WhatifItem> loanSchedules;

    @Getter
    @Setter
    public static class WhatifItem {
        private BigDecimal loanAmount;
        private ArrayList<WhatifRepaymentOptions> repaymentOptions;
    }

    @Getter
    @Setter
    public static class WhatifRepaymentOptions {
        Integer numberOfRepayments;
        BigDecimal repaymentAmount;
        BigDecimal lastRepaymentAmount;
        BigDecimal loanAmountPlusInterest;
        BigDecimal loanPrincipalAmount;
        BigDecimal loanInterestAmount;
        BigDecimal discountAmount;
        BigDecimal interestRate;
        BigDecimal disburseFeeAmount;

        public boolean hasLastRepaymentAmount() {
            return Optional.ofNullable(lastRepaymentAmount)
                    .filter(amount -> BigDecimalUtils.notEqual(repaymentAmount, lastRepaymentAmount))
                    .isPresent();
        }

    }

}
