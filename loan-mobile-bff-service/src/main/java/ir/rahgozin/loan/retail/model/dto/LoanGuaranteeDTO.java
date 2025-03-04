package ir.rahgozin.loan.retail.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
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

    String borrowerCif;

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

        Integer numberOfRepayments;

        BigDecimal repaymentAmount;

        BigDecimal principalAmount;

        @JsonProperty("totalAmount")
        BigDecimal totalRepaymentAmount;//loanAmount + interest + disburse fee
    }
}
