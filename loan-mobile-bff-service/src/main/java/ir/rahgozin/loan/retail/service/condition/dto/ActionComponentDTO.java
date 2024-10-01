package ir.rahgozin.loan.retail.service.condition.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import ir.rahgozin.loan.retail.model.dto.ActionButton;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ActionComponentDTO {

    @JsonProperty("title")
    String title;

    @JsonProperty("description")
    String description;

    @JsonProperty("markdownDescription")
    String markdownDescription;

    @JsonProperty("icon")
    String iconPath;

    @JsonProperty("buttonAction")
    ActionButton buttonAction;

    @JsonProperty("amountTitle")
    String amountTitle;

    @JsonProperty("prefixTitle")
    String prefixTitle;
}
