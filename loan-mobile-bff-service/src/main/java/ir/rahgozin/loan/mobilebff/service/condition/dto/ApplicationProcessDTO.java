package ir.rahgozin.loan.mobilebff.service.condition.dto;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ir.rahgozin.loan.mobilebff.model.dto.LoanActionButton;
import lombok.*;
import lombok.experimental.FieldDefaults;
import solutions.saman.bluebank.LoanApplication;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class ApplicationProcessDTO {

    @JsonProperty("explanation")
    String explanation;

    @JsonProperty("sectionImage")
    String sectionImage;

    @JsonProperty("image")
    String image;

    @JsonIgnore
    LoanApplication loanApplication;

    @JsonProperty("buttonAction")
    LoanActionButton buttonAction;
}
