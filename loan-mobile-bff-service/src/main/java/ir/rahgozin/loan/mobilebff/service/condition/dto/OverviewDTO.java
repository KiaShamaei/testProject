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
    @NoArgsConstructor
    @AllArgsConstructor
    public enum StepState {
        GRAY_LIST(1),
        WHITE_LIST(2),
        WAITING_FOR_INQUIRY(3),
        WAITING_FOR_SIGN(4),
        WAITING_FOR_ESTABLISH(5),
        ;

        private Integer order;

        public boolean isSameStep(StepState step) {
            return this.order.equals(step.getOrder());
        }

        public boolean isBeforeStep(StepState step) {
            return this.order < step.getOrder();
        }

        public boolean isAfterStep(StepState step) {
            return this.order > step.getOrder();
        }
    }
}
