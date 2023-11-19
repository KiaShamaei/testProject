package ir.rahgozin.loan.mobilebff.service.condition.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;


@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class OverviewDTO {

    List<LoanConditionStep> loanConditionSteps;

    public record LoanConditionStep(String title, String description, StepStatus status) {
    }

    public enum StepStatus {
        UNSPECIFIED,
        IN_PROGRESS,
        DONE,
        NOT_INITIATED
    }
}
