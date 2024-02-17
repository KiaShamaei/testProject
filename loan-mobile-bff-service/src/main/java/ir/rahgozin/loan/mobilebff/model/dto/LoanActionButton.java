package ir.rahgozin.loan.mobilebff.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;

@Getter
@Setter
public class LoanActionButton {

    @JsonProperty("title")
    String title;

    @Enumerated(EnumType.STRING)
    @JsonProperty("size")
    LoanActionButtonSize size;

    @JsonProperty("style")
    @Enumerated(EnumType.STRING)
    LoanActionButtonStyle style;

    @JsonProperty("absoluteAddress")
    String absoluteAddress;

    @JsonProperty("disabled")
    Boolean disabled;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonProperty("disabledByExternalDecision")
    Boolean disabledByExternalDecision;

    public enum LoanActionButtonStyle {
        UNSPECIFIED,
        TEXT,
        PRIMARY,
        SECONDARY,
        TERTIARY,
        DESTRUCTIVE
    }

    public enum LoanActionButtonSize {
        UNSPECIFIED,
        SMALL,
        MEDIUM
    }
}