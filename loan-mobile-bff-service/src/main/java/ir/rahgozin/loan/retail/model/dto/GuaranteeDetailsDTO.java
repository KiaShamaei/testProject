package ir.rahgozin.loan.retail.model.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@ToString
public class GuaranteeDetailsDTO {
    String loanApplicationReference;

    BigDecimal loanPrincipalAmount;

    String borrowerCif;

    LocalDate actionDate;

    GuarantorStatus guarantorStatus;

    LoanApplicationStatusEnum loanApplicationStatus;

    public enum GuarantorStatus {
        INIT,
        WAITING_FOR_APPROVE,
        APPROVED,
        NOT_APPROVED,
        WAITING_FOR_INQUIRY,
        INQUIRY_REJECTED,
        INQUIRY_EXPIRED,
        INQUIRY_ACCEPTED,
        WAITING_FOR_CUSTOMER_SIGN,
        WAITING_FOR_SIGN,
        CANCELED,
        SIGNED,
        GUARANTEED,
        DE_LINKED,
        REMOVED
    }

    public enum LoanApplicationStatusEnum {

        WAITING_FOR_ADD_GUARANTOR,
        WAITING_FOR_GUARANTOR_APPROVE,
        WAITING_FOR_INQUIRY,
        WAITING_FOR_COLLATERAL,
        WAITING_FOR_APPROVE,
        WAITING_FOR_SIGN,
        APPLICATION_CANCELED,
        INQUIRY_EXPIRED,
        INQUIRY_REJECTED,
        APPLICATION_EXPIRED,
        WAITING_FOR_ESTABLISH,
        ESTABLISHED;
    }
}