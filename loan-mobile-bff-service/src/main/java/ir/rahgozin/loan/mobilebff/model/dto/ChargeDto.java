package ir.rahgozin.loan.mobilebff.model.dto;

import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;

@ToString
@Data
public class ChargeDto {
    String subType;
    Long chargeId;
    Long id;
    BigDecimal percentage;
    BigDecimal minAmount;
    BigDecimal maxAmount;
    ChargeType type;
    String title;
    ChargeSubNature subNature;

    public enum ChargeType {
        DISBURSEMENT
    }

    public enum ChargeSubNature {
        CREDIT_SCORE_CHARGE,
        PAY_FACILITY_CHARGE,
        STAMP_CHARGE,
        FILING_CHARGE,
    }
}
