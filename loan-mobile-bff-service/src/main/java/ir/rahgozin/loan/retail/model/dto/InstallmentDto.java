package ir.rahgozin.loan.retail.model.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Setter
@Getter
public class InstallmentDto {
    Integer repaymentNumber;
    LocalDate dueDate;
    BigDecimal repaymentAmount;
    BigDecimal unpaidRepaymentAmount;
    BigDecimal outstandingAmount;
    Status status;
    BigDecimal penaltyAmount;
    BigDecimal unpaidPenaltyAmount;
    BigDecimal extraPenaltyAmount;
    BigDecimal unpaidExtraPenaltyAmount;
    BigDecimal gracedPenaltyAmount;
    BigDecimal gracedExtraPenaltyAmount;
    Long arrears;
    long gracePeriod;
    long remainingGracePeriod;
    boolean guarantorPaid;

    public BigDecimal getNotGracedPenaltyAmount() {
        return penaltyAmount.subtract(gracedPenaltyAmount);
    }

    public BigDecimal getNotGracedExtraPenaltyAmount() {
        return extraPenaltyAmount.subtract(gracedExtraPenaltyAmount);
    }

    public BigDecimal getTotalNotGracedPenaltyAmount() {
        return getNotGracedPenaltyAmount().add(getNotGracedExtraPenaltyAmount());
    }

    public enum Status {
        PAID, UNPAID, PARTIAL_PAID
    }

}
