package ir.rahgozin.loan.retail.service.whatif.model;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.ArrayList;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanScheduleItem {
    BigDecimal loanAmount;
    ArrayList<RepaymentOptions> repaymentOptions;
}
