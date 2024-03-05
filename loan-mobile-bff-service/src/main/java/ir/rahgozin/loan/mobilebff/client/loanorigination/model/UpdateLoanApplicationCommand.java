package ir.rahgozin.loan.mobilebff.client.loanorigination.model;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.ZonedDateTime;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateLoanApplicationCommand {

    String traceCD;
    String inquiryResult;
    ZonedDateTime lastInquiryDate;
    UpdateLoanApplicationStatus loanApplicationStatus;

    public enum UpdateLoanApplicationStatus {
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
