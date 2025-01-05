package ir.rahgozin.loan.retail.service.condition.dto;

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

    Boolean isHorizontal;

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
        FAILED,
        NOT_INITIATED
    }

    @Getter
    public enum StepState {
        GRAY_LIST,
        WHITE_LIST,
        WAITING_FOR_INQUIRY,
        WAITING_FOR_SIGN,
        WAITING_FOR_ESTABLISH,
        BLOCK_LOAN,
        BLOCK_USER,
        WAITING_FOR_ADD_GUARANTOR,
        WAITING_FOR_GUARANTOR_APPROVE,
        //Guarantee side step states
        GUARANTEE_WAITING_FOR_APPROVE,
        GUARANTEE_WAITING_FOR_INQUIRY,
        GUARANTEE_WAITING_FOR_SIGN,
    }
}
