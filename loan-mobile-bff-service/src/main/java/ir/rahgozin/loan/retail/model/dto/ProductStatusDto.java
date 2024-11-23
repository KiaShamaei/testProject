package ir.rahgozin.loan.retail.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import ir.rahgozin.loan.common.dto.TenorCode;
import ir.rahgozin.loan.retail.model.enumuration.ProductAvailabilityStatus;
import lombok.AccessLevel;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@ToString
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductStatusDto {
    String name;
    String code;
    String creditGroupName;
    String description;
    Integer version;
    // TODO change to maxAvailable amount
    BigDecimal maxAmount;
    BigDecimal minAmount;
    BigDecimal intervalAmount;
    Integer maxInstallmentCount;
    Integer minInstallmentCount;
    Set<ChargeDto> charges;
    BigDecimal interestRate;
    BigDecimal commissionRate;
    RevolvingType revolvingType;
    InstallmentType installmentType;
    FrequencyTypeDto frequencyType;
    Integer maxFrequencyValue;
    Integer minFrequencyValue;
    List<Integer> validFrequencyValues;
    String fundingSourceCode;
    String penaltyProfileCode;
    String followUpProfileCode;
    Integer maxLoanTermValue;
    Integer minLoanTermValue;
    TenorCode frequencyLoanTerm;
    TenorCode moratoriumFrequency;
    Integer maxMoratoriumValue;
    Integer minMoratoriumValue;
    BigDecimal moratoriumInterestRate;
    Integer settlementFullyGrantMonth;

    Integer customerMinScore;

    ProductAvailabilityStatus productStatus;
    Boolean isAssigned;
    Boolean revolvable;

    String creditGroupCode; // optional
    LocalDate expirationDate; // optional
    LocalDateTime registrationDueDate; // optional
    String samatProfileCode; // optional
    BigDecimal totalRevolvedAmount; // optional
    String guarantorProfileCode;
    Integer guarantorsCount;

    public enum FrequencyTypeDto {
        DAILY, MONTHLY
    }

    public enum Status {
        DRAFT, ACTIVE, INACTIVE, DEPRECATE
    }

    public enum RevolvingType {
        NONE, PER_REPAYMENT, PER_SETTLEMENT
    }

    public enum InstallmentType {
        SINGLE, MULTIPLE_EQUAL, MULTIPLE_STEPPED, COMPOUND_INTEREST_MULTI, GHARZ_AL_HASANEH, CUSTOM
    }

    public enum FrequencyType {
        DAILY, MONTHLY
    }
}
