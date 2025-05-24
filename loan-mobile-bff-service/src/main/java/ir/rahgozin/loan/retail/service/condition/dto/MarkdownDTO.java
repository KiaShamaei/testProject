package ir.rahgozin.loan.retail.service.condition.dto;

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

    @JsonProperty("imagePath")
    String imagePath;

    @JsonProperty("title")
    String title;

    @JsonProperty("textAlignment")
    MarkdownTextAlignment textAlignment;

    public enum MarkDownStyle {
        UNSPECIFIED,
        BORDERED
    }

    public enum MarkdownTextAlignment {
        UNSPECIFIED,
        CENTER,
        LEADING
    }
}
