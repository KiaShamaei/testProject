package ir.rahgozin.loan.mobilebff.service.condition.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import ir.rahgozin.loan.mobilebff.model.dto.LoanActionButton;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class ActionComponentDTO {

    @JsonProperty("title")
    String title;

    @JsonProperty("description")
    String description;

    @JsonProperty("icon")
    String iconPath;

    @JsonProperty("buttonAction")
    LoanActionButton buttonAction;
}
