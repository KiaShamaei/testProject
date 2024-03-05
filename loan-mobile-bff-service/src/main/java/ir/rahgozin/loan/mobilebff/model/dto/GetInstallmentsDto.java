package ir.rahgozin.loan.mobilebff.model.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class GetInstallmentsDto {
    String loanAccountNumber;
    String creditProductCode;
    List<RepaymentParticipate> repaymentParticipates;
    BigDecimal customerSavedInterest;
    BigDecimal settlementAmount;
    BigDecimal totalUnpaidLegalCostAmount;
    ZonedDateTime calculationDateTime;
    int settlementFullyGrantMonth;
    List<InstallmentDto> repayments = new ArrayList<>();

    public enum RepaymentParticipate {
        SYSTEM, PANEL, ORGANIZATION, SELF
    }
}

