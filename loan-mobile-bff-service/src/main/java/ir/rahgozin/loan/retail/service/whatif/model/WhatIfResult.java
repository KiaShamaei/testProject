package ir.rahgozin.loan.retail.service.whatif.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WhatIfResult {
    Long whiteListId;
    BigDecimal maxLoanAmount;
    BigDecimal interestRate;
    BigDecimal commissionRate;
    Integer maxNumberOfRepayments;
    Integer settlementFullyGrantMonth;
    Boolean isSettlementFullyGrantSupported;
    List<LoanScheduleItem> loanSchedules;
}
