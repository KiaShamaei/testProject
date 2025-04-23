package ir.rahgozin.loan.retail.model.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.time.ZonedDateTime;

@Setter
@Getter
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GuarantorDTO {

    Integer index;
    String cif;
    GuarantorStatus status;

    ZonedDateTime statusChangedAt;//data of last change on guarantor status
    DetailedInquiryStatus inquiryDetail;

    public enum GuarantorStatus {
        INIT,
        WAITING_FOR_APPROVE,
        APPROVED,
        NOT_APPROVED,
        WAITING_FOR_INQUIRY,
        INQUIRY_REJECTED,
        INQUIRY_ACCEPTED,
        INQUIRY_EXPIRED,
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
        DE_LINKED,
        /**
         * This status will happen when guarantor removed by borrower using edit or delete service.
         */
        CANCELED_BY_BORROWER
    }
}
