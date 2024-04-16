package ir.rahgozin.loan.retail.model.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanSummaryOverviewDto {
    InstallmentSummaryDto installmentSummaryDto;
    List<String> creditProductCodes;
    long inProgressLoansCount;
}
