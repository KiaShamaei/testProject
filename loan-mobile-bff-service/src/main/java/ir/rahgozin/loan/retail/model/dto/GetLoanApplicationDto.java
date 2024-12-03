package ir.rahgozin.loan.retail.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonIgnoreProperties(ignoreUnknown = true)
public class GetLoanApplicationDto {
    ZonedDateTime loanApplicationDate;
    String cif;
    BigDecimal loanPrincipalAmount;
    BigDecimal customerContributionAmount;
    String repaymentFrequencyEnum;
    String customerAccount;
    String loanApplicationReference;
    Status loanApplicationStatus;
    String inquiryResult;
    ZonedDateTime lastInquiryDate;
    String creditProductCode;
    String creditProductName;
    BigDecimal interestRate;
    BigDecimal commissionRate;
    Long inquiryCoolDownDuration;
    List<String> loanApplicationStatusDescList;
    String descriptionLink;
    Integer guarantorsCount;
    List<GuarantorDTO> guarantors;

    public enum Status {
        WAITING_FOR_INQUIRY,
        WAITING_FOR_SIGN,
        INQUIRY_REJECTED,
        INQUIRY_EXPIRED,
        APPLICATION_EXPIRED,
        APPLICATION_CANCELED,
        WAITING_FOR_ESTABLISH,
        ESTABLISHED,
        WAITING_FOR_APPROVE,
        WAITING_FOR_COLLATERAL,
        WAITING_FOR_ADD_GUARANTOR,
        WAITING_FOR_APPROVE_GUARANTOR
        ;
    }

    @Setter
    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class GuarantorDTO {
        Integer index;

        String cif;

        GuarantorStatus status;
    }

    public enum GuarantorStatus {
        INIT,
        WAITING_FOR_APPROVE,
        APPROVED,
        NOT_APPROVED,
        WAITING_FOR_INQUIRY,
        INQUIRY_REJECTED,
        INQUIRY_ACCEPTED,
        WAITING_FOR_CUSTOMER_SIGN,
        WAITING_FOR_SIGN,
        /**
         * This status must be set only if guarantor status is not "GUARANTEED" yet(Not Confirmed in Samat)
         * This status will happen in any step like these Guaranteed User delete guarantor manually, loan application expiration or cancellation.
         */
        CANCELED,
        SIGNED,
        GUARANTEED,
        /**
         * This status must be set only if guarantor has passed "GUARANTEED" status(Any Step After Sending to Samat)
         * This status will happen when loan is canceled.
         */
        DE_LINKED
    }
}
