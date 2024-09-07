package ir.rahgozin.loan.retail.client.creditengine.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreditEngineCustomerActionDto {
    BigDecimal amount;
    String description;
    ZonedDateTime effectiveDate;
    String referenceNumber;
}
