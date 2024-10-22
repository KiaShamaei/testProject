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
    BigDecimal amountsValue;
    Integer fromInstallment;
    Integer toInstallment;
    String installmentsValue;
    InstallmentsCalculationType installmentsCalculationType;
    AmountsCalculationType amountsCalculationType;

    public enum InstallmentsCalculationType {
        FIXED,
        DIVIDER,
    }

    public enum AmountsCalculationType {
        FIXED_INTERVAL,
        DIVIDER,
    }
}
