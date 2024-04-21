package ir.rahgozin.loan.retail.model.dto;

import ir.rahgozin.loan.retail.model.enumuration.ProductAvailabilityStatus;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@EqualsAndHashCode(callSuper = true)
@ToString
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class NotAvailableProductDto extends ProductStatusDto {

    public ProductAvailabilityStatus getProductStatus() {
        return ProductAvailabilityStatus.NOT_AVAILABLE;
    }
}
