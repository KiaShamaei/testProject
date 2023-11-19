package ir.rahgozin.loan.mobilebff.service.condition.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import ir.rahgozin.loan.mobilebff.model.dto.LoanActionButton;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Optional;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class FooterActionButtonDTO {
    final int BUTTONS_COUNT = 2;

    @JsonProperty("actionButtons")
    List<LoanActionButton> actionButtons;

    public void setActionButtons(List<LoanActionButton> actionButtons) {
        this.actionButtons = Optional.ofNullable(actionButtons)
            .filter(buttons -> buttons.size() <= BUTTONS_COUNT)
            .orElseThrow(() -> new IllegalArgumentException("ERROR_TEMPLATE_FOOTER_MUST_ONLY_HAVE_TWO_BUTTONS"));
    }
}