package ir.rahgozin.loan.retail.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;

@Setter
@Getter
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanGuaranteeDTO {
    String guaranteeId;
    String productCode;

    BorrowerDto borrower;
    @JsonProperty("guarantors")
    GuarantorDetailDto guarantorDetail;

    GuaranteeLoanApplication loanApplicationInfo;

    @Setter
    @Getter
    @ToString
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class GuarantorDetailDto {
        Integer guarantorsCount;
        List<GuarantorDTO> guarantors;
    }

    @Getter
    @Setter
    @ToString
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class GuaranteeLoanApplication {
        String loanApplicationReference;
        String contractNumber;
        Integer numberOfRepayments;

        BigDecimal repaymentAmount;
        BigDecimal principalAmount;

        @JsonProperty("totalAmount")
        BigDecimal totalRepaymentAmount;//loanAmount + interest + disburse fee
        LoanApplicationStatusEnum status;
    }

    @Setter
    @Getter
    @ToString
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class BorrowerDto {
        String cif;
        Boolean signed;
        DetailedInquiryStatus inquiryDetail;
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
