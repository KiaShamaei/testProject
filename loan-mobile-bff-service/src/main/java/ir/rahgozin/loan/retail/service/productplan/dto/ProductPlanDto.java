package ir.rahgozin.loan.retail.service.productplan.dto;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Setter
@Getter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductPlanDto {
    String productCode;
    BigDecimal fromAmount;
    BigDecimal toAmount;
    Integer amountDivider;
    Integer fromInstallment;
    Integer toInstallment;
    String installmentsValue;
    InstallmentsCalculationType installmentsCalculationType;

    public enum InstallmentsCalculationType {
        FIXED,
        DIVIDER,
    }
}
