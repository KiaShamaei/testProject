package ir.rahgozin.loan.retail.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

import static ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto.Status.*;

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
    String contractNumber;
    Status loanApplicationStatus;
    String inquiryResult;
    ZonedDateTime lastInquiryDate;
    String creditProductCode;
    String creditProductName;
    BigDecimal interestRate;
    BigDecimal commissionRate;
    Long inquiryCoolDownDuration;
    Map<String, Boolean> inquiriesResult;
    List<String> loanApplicationStatusDescList;
    String descriptionLink;
    GuarantorDetail guarantorDetail;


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
        WAITING_FOR_GUARANTOR_APPROVE;
    }

    public static List<Status> getValidStatusOfCustomerSection() {
        return List.of(WAITING_FOR_INQUIRY, INQUIRY_REJECTED, INQUIRY_EXPIRED);
    }

    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @ToString
    public static class GuarantorDetail {
        Integer guarantorsCount;
        boolean borrowerSigned;
        List<GuarantorDTO> guarantors;
        JourneyType journeyType;
    }

    public enum JourneyType {
        MOBILE_APP,
        THIRD_PARTY
    }
}
