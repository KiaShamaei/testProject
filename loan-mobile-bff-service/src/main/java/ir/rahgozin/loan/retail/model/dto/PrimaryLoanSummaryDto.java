package ir.rahgozin.loan.retail.model.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PrimaryLoanSummaryDto {
    int gracePeriod;
    long remainingDays;
    long arrearsDays;
    LocalDate nextRepaymentDate;
    int nextRepaymentNumber;
    boolean inGracePeriod;
    int settlementFullyGrantMonth;
    String loanApplicationReference;
    String loanAccountNumber;
    List<RepaymentParticipate> repaymentParticipates;

    public enum RepaymentParticipate {
        SYSTEM,
        PANEL,
        ORGANIZATION,
        SELF
    }
}
