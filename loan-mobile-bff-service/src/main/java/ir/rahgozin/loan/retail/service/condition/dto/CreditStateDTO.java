package ir.rahgozin.loan.retail.service.condition.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import ir.rahgozin.loan.retail.model.dto.ActionButton;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class CreditStateDTO {

    @JsonProperty("title")
    String title;

    @JsonProperty("icon")
    String iconPath;

    @JsonProperty("availableAmountDescription")
    String availableAmountDescription;

    @JsonProperty("actionButtons")
    List<ActionButton> actionButtons;
}
