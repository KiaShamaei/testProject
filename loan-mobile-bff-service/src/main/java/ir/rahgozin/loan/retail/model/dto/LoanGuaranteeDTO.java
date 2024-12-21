package ir.rahgozin.loan.retail.model.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanGuaranteeDTO {
    String guaranteeId;

    String loanApplicationReference;

    String productCode;

    String borrowerCif;

    BigDecimal loanAmount;

    BigDecimal loanAmountPlusInterest;

    BigDecimal disburseFeeAmount;

    BigDecimal repaymentAmount;

    BigDecimal lastRepaymentAmount;

    Integer guarantorCount;

    Integer installmentCount;

    List<GuarantorDTO> guarantors;
}
