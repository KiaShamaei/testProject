package ir.rahgozin.loan.mobilebff.service.condition.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import lombok.experimental.FieldDefaults;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class MarkdownDTO {

    @JsonProperty("text")
    String text;

    @JsonProperty("style")
    @Enumerated(EnumType.STRING)
    MarkDownStyle style;

    public enum MarkDownStyle {
        UNSPECIFIED,
        BORDERED
    }
}
