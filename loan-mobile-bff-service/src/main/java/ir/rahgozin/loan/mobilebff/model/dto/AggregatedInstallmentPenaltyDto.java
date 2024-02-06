package ir.rahgozin.loan.mobilebff.model.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicReference;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AggregatedInstallmentPenaltyDto {

    AtomicReference<BigDecimal> aggregatedUnpaidRepaymentAmount = new AtomicReference<>(BigDecimal.ZERO);
    AtomicReference<BigDecimal> aggregatedUnpaidPenaltyAmount = new AtomicReference<>(BigDecimal.ZERO);
    AtomicReference<BigDecimal> aggregatedUnpaidExtraPenaltyAmount = new AtomicReference<>(BigDecimal.ZERO);
    AtomicReference<BigDecimal> aggregatedUnpaidPenaltyAmountForClientShow = new AtomicReference<>(BigDecimal.ZERO);
    AtomicReference<BigDecimal> aggregatedUnpaidExtraPenaltyAmountForClientShow = new AtomicReference<>(BigDecimal.ZERO);
}
