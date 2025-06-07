package ir.rahgozin.loan.retail.model.dto;

import ir.rahgozin.loan.common.enums.LoanStatusEnum;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import java.time.LocalDate;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanDetailResponseDto {
    String loanAccountNumber;
    LoanStatusEnum loanStatus;
    LocalDate settlementDate;
}
