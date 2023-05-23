package ir.rahgozin.loan.mobilebff.model;

import ir.rahgozin.loan.mobilebff.model.enumuration.MessageKey;
import ir.rahgozin.loan.mobilebff.utils.MessageUtil;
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

        private MessageKey messageKey;
        private ArrayList<String> messageParams = new ArrayList<>();
        private LoanApplicationStepCustomizeProductHintPosition position;

        public ProductHintBuilder addParams(String param) {
            messageParams.add(param);
            return this;
        }

        public ProductHintBuilder message(MessageKey messageKey) {
            this.messageKey = messageKey;
            return this;
        }

        public ProductHintBuilder position(LoanApplicationStepCustomizeProductHintPosition position) {
            this.position = position;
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

        public ProductHint danger() {
            return build(LoanAlertLevel.LOAN_ALERT_LEVEL_DANGER);
        }

        public ProductHint build(LoanAlertLevel level) {
            String message = MessageUtil.getMessage(this.messageKey, messageParams);
            return new ProductHint(level, message, this.position);
        }

    }
}
