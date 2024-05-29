package ir.rahgozin.loan.retail.service.condition.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotNull;


@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GetConditionTemplateCommand {

    String productCode;

    String loanApplicationReference;

    String conditionSectionChildId;

    @NotNull
    String requestId;
}
