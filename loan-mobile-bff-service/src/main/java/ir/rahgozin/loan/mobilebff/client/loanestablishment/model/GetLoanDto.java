package ir.rahgozin.loan.mobilebff.client.loanestablishment.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GetLoanDto {
    String cif;
    BigDecimal firstRepaymentAmount;
    BigDecimal interestRate;
    BigDecimal commissionRate;
    Status loanStatus;
    Integer numberOfRepayments;
    Boolean hasPartialPaid;
    String loanAccountNumber;
    String automaticRepaymentStatus;
    LocalDate disburseDate;
    LocalDate nextRepaymentDate;
    BigDecimal outStandingAmount;
    String loanApplicationReference;
    BigDecimal loanPrincipalAmount;
    Integer numberOfPaidRepayments;
    BigDecimal extraPenaltyRate;
    String repaymentFundingAccountNumber;
    LocalDate firstInstallmentDate;
    LocalDate lastInstallmentDate;
    BigDecimal totalInterest;
    BigDecimal totalCommission;
    String samatProfileCode;
    Long gracePeriod;


    public enum Status {
        WAITING_FOR_ESTABLISH,
        ESTABLISHED,
        SETTLED,
        CANCELED;
    }

}
