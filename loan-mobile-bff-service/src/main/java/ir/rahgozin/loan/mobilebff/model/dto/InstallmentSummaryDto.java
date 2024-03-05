package ir.rahgozin.loan.mobilebff.model.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InstallmentSummaryDto {
    int gracePeriod;
    long remainingDays;
    long arrearsDays;
    LocalDate nextRepaymentDate;
    int nextRepaymentNumber;
    boolean inGracePeriod;
    int settlementFullyGrantMonth;
}
