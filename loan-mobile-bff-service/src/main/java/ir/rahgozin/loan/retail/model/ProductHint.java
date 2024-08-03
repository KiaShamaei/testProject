package ir.rahgozin.loan.retail.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import solutions.saman.bluebank.LoanAlertLevel;
import solutions.saman.bluebank.LoanApplicationStepCustomizeProductHintPosition;

import java.util.ArrayList;

@Getter
@AllArgsConstructor
public class ProductHint {

    private LoanAlertLevel level;
    private String message;
    private LoanApplicationStepCustomizeProductHintPosition position;

    public static ProductHintBuilder builder() {
        return new ProductHintBuilder();
    }

    public static class ProductHintBuilder {

        private String message;
        private ArrayList<String> messagePlaceHolders = new ArrayList<>();
        private LoanApplicationStepCustomizeProductHintPosition position;

        public ProductHintBuilder message(String message) {
            this.message = message;
            return this;
        }

        public ProductHintBuilder addPlaceHolders(String param) {
            messagePlaceHolders.add(param);
            return this;
        }

        public ProductHintBuilder generalPosition() {
            this.position = LoanApplicationStepCustomizeProductHintPosition.LOAN_APPLICATION_STEP_CUSTOMIZE_PRODUCT_HINT_POSITION_GENERAL;
            return this;
        }

        public ProductHintBuilder feeNotePosition() {
            this.position = LoanApplicationStepCustomizeProductHintPosition.LOAN_APPLICATION_STEP_CUSTOMIZE_PRODUCT_HINT_POSITION_FEE_NOTE;
            return this;
        }

        public ProductHintBuilder confirmationPosition() {
            this.position = LoanApplicationStepCustomizeProductHintPosition.LOAN_APPLICATION_STEP_CUSTOMIZE_PRODUCT_HINT_POSITION_CONFIRMATION;
            return this;
        }

        public ProductHint unspecified() {
            return build(LoanAlertLevel.LOAN_ALERT_LEVEL_UNSPECIFIED);
        }

        public ProductHint success() {
            return build(LoanAlertLevel.LOAN_ALERT_LEVEL_UNSPECIFIED);
        }

        public ProductHint info() {
            return build(LoanAlertLevel.LOAN_ALERT_LEVEL_INFO);
        }

        public ProductHint warning() {
            return build(LoanAlertLevel.LOAN_ALERT_LEVEL_WARNING);
        }

        public ProductHint trivial() {
            return build(LoanAlertLevel.LOAN_ALERT_LEVEL_TRIVIAL);
        }

        public ProductHint highEmphasis() {
            return build(LoanAlertLevel.LOAN_ALERT_LEVEL_HIGH_EMPHASIS);
        }

        public ProductHint danger() {
            return build(LoanAlertLevel.LOAN_ALERT_LEVEL_DANGER);
        }

        public String createMessage() {
            return String.format(this.message, messagePlaceHolders.toArray());
        }

        public ProductHint build(LoanAlertLevel level) {
            return new ProductHint(level, createMessage(), this.position);
        }

    }
}
