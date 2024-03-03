package ir.rahgozin.loan.mobilebff.model;


import ir.rahgozin.loan.mobilebff.model.enumuration.MessageKey;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.MessageUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import solutions.saman.bluebank.LoanAlertLevel;

import java.util.ArrayList;

@Getter
@AllArgsConstructor
public class BannerAlert {

    private LoanAlertLevel level;
    private String message;


    public static BannerAlertBuilder builder() {
        return new BannerAlertBuilder();
    }

    public static class BannerAlertBuilder {
        private MessageKey messageKey;
        private ArrayList<String> messageParams = new ArrayList<>();

        public BannerAlertBuilder addParams(String param) {
            messageParams.add(param);
            return this;
        }

        public BannerAlertBuilder message(MessageKey messageKey) {
            this.messageKey = messageKey;
            return this;
        }

        public BannerAlert success() {
            return build(LoanAlertLevel.LOAN_ALERT_LEVEL_SUCCESS);
        }

        public BannerAlert info() {
            return build(LoanAlertLevel.LOAN_ALERT_LEVEL_INFO);
        }

        public BannerAlert warning() {
            return build(LoanAlertLevel.LOAN_ALERT_LEVEL_WARNING);
        }

        public BannerAlert danger() {
             return build(LoanAlertLevel.LOAN_ALERT_LEVEL_DANGER);
        }

        public BannerAlert build(LoanAlertLevel level) {
            String message = MessageUtil.getMessage(this.messageKey, messageParams);
            return new BannerAlert(level, message);
        }

    }


}
