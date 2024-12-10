package ir.rahgozin.loan.retail.utils.mockhandler;

import ir.rahgozin.loan.retail.model.BannerAlert;
import org.springframework.context.annotation.Profile;
import solutions.saman.bluebank.LoanAlertLevel;

@Profile("test")
public class BannerAlertMockHandler {
    public BannerAlert mockBannerAlert() {
        return new BannerAlert(LoanAlertLevel.LOAN_ALERT_LEVEL_INFO, "test");
    }
}
