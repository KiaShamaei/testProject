package ir.rahgozin.loan.retail.model.dto;

import ir.rahgozin.loan.retail.model.enumuration.ProductAvailabilityStatus;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@ToString
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class AvailableProductDto extends ProductStatusDto {
    String creditGroupCode;
    LocalDate expirationDate;
    LocalDateTime registrationDueDate;
    String samatProfileCode;
    BigDecimal totalRevolvedAmount;

    public ProductAvailabilityStatus getProductStatus() {
        return ProductAvailabilityStatus.AVAILABLE;
    }
}
