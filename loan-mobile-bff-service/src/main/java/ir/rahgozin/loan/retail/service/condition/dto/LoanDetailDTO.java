package ir.rahgozin.loan.retail.service.condition.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import ir.rahgozin.loan.retail.model.dto.ActionButton;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanDetailDTO {
    @JsonProperty("rows")
    List<RowDetail> rows;

    @JsonProperty("actionButtons")
    List<ActionButton> actionButtons;

    @Data
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class RowDetail {
        @JsonProperty("title")
        String title;

        @JsonProperty("value")
        String value;

        @JsonProperty("placeholders")
        List<Placeholder> placeholders;

        @JsonProperty("style")
        Style style;
    }

    @Data
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Placeholder {
        @JsonProperty("value")
        String value;

        @JsonProperty("type")
        Type type;
    }

    public enum Style {
        UNSPECIFIED,
        BOLD
    }

    public enum Type {
        UNSPECIFIED,
        CIF,//should be replaced by name
        NUMBER,
        AMOUNT,
        LOCAL_DATE
    }
}
