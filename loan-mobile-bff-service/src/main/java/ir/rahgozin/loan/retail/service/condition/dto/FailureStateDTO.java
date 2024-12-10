package ir.rahgozin.loan.retail.service.condition.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import ir.rahgozin.loan.retail.model.dto.ActionButton;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class FailureStateDTO {
    @JsonProperty("title")
    String title;

    @JsonProperty("description")
    String description;

    @JsonProperty("illustrationImage")
    String illustrationImage;

    @JsonProperty("action")
    ActionButton action;
}
