package ir.rahgozin.loan.mobilebff.adapter.loansummary.mapper;

import ir.rahgozin.loan.mobilebff.config.MapstructConfig;
import ir.rahgozin.loan.mobilebff.adapter.loansummary.dto.LoanSummaryDto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import solutions.saman.bluebank.LoanAlertLevel;

@Mapper(config = MapstructConfig.class)
public interface LoanSummaryMapper {
    void initializeLoanSummaryDto(@MappingTarget LoanSummaryDto loanSummaryDto, String subtitle,
                                  String alertMessage, LoanAlertLevel alertLevel);
}
