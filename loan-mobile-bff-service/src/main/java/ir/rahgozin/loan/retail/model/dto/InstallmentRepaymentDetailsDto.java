package ir.rahgozin.loan.retail.model.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;

@Setter
@Getter
public class InstallmentRepaymentDetailsDto {
    String loanAccountNumber;

    Integer installmentNumber;

    BigDecimal installmentAmount;

    BigDecimal installmentUnpaidAmount;

    BigDecimal borrowerPaidAmount;

    List<GuarantorRepaymentDetails> guarantorRepayments;

    @Setter
    @Getter
    @ToString
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class GuarantorRepaymentDetails {
        String cif;

        BigDecimal paidAmount;
    }
}
