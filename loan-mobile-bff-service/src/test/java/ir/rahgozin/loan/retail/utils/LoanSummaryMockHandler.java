package ir.rahgozin.loan.retail.utils;

import ir.rahgozin.loan.retail.model.dto.ActionButton;
import org.springframework.context.annotation.Profile;

import java.util.UUID;

@Profile("test")
public class LoanSummaryMockHandler {

    public static ActionButton mockActionButton() {
        ActionButton button = new ActionButton();
        button.setSize(ActionButton.LoanActionButtonSize.MEDIUM);
        button.setStyle(ActionButton.LoanActionButtonStyle.TEXT);
        button.setTitle("inProgressLoans");
        button.setDisabled(false);
        button.setAbsoluteAddress(UUID.randomUUID().toString());
        return button;
    }
}
