package ir.rahgozin.loan.mobilebff.service.condition.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LoanConditionStep {
        String title;
        String description;
        StepStatus status;
        StepState name;
    }

    public enum StepStatus {
        UNSPECIFIED,
        IN_PROGRESS,
        DONE,
        NOT_INITIATED
    }

    @Getter
    public enum StepState {
        GRAY_LIST,
        WHITE_LIST,
        WAITING_FOR_INQUIRY,
        WAITING_FOR_SIGN,
        WAITING_FOR_ESTABLISH,
    }
}
