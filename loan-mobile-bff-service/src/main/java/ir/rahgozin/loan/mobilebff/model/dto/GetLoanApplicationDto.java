package ir.rahgozin.loan.mobilebff.model.dto;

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
        ;
    }

}
