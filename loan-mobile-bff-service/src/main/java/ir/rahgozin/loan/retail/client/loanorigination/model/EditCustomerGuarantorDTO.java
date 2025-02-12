package ir.rahgozin.loan.retail.client.loanorigination.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EditCustomerGuarantorDTO {
    String loanApplicationReference;

    String cif;
}
