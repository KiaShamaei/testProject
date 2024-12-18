package ir.rahgozin.loan.retail.model.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanGuaranteeRequestDTO {
    String guaranteeId;

    String loanApplicationReference;

    String productCode;

    BigDecimal loanAmount;

    GuarantorDTO.GuarantorStatus guarantorStatus;//in this dto related to the current user that requested the resource
}
