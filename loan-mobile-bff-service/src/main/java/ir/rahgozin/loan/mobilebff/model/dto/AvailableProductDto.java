package ir.rahgozin.loan.mobilebff.model.dto;

import ir.rahgozin.loan.mobilebff.model.enumuration.ProductAvailabilityStatus;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;

@EqualsAndHashCode(callSuper = true)
@ToString
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class AvailableProductDto extends ProductStatusDto {
    String creditGroupCode;
    LocalDate expirationDate;
    LocalDate registrationDueDate;
    String samatProfileCode;
    BigDecimal totalRevolvedAmount;

    public ProductAvailabilityStatus getProductStatus() {
        return ProductAvailabilityStatus.AVAILABLE;
    }
}
