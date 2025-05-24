package ir.rahgozin.loan.retail.client.loanorigination.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;


@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EditCustomerGuarantorCommand {

    String currentCif;
    String newCif;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    BigDecimal guaranteePercentage;

} 

