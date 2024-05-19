package ir.rahgozin.loan.retail.service.loanautorepayment.mapper;

import ir.rahgozin.loan.retail.model.enumuration.AutomaticRepaymentStatus;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ValueMapping;
import solutions.saman.bluebank.LoanAutoRepaymentStatus;

@Mapper(componentModel = "spring")
public interface LoanAutoRepaymentServiceMapper {
    @ValueMapping(target = MappingConstants.THROW_EXCEPTION, source = "LOAN_AUTO_REPAYMENT_STATUS_UNSPECIFIED")
    @ValueMapping(target = MappingConstants.THROW_EXCEPTION, source = "UNRECOGNIZED")
    @ValueMapping(target = "MANUAL", source = "LOAN_AUTO_REPAYMENT_STATUS_INACTIVE")
    @ValueMapping(target = "AUTOMATIC", source = "LOAN_AUTO_REPAYMENT_STATUS_ACTIVE")
    AutomaticRepaymentStatus toAutomaticRepaymentStatus(LoanAutoRepaymentStatus loanAutoRepaymentStatus);
}
