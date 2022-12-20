package ir.rahgozin.loan.mobilebff.utils;

import com.blubank.commons.types.types.util.ResourceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.context.i18n.LocaleContextHolder;


public class MessageUtil {

    public static String getMessage(MessageKey messageKey) {
        return ResourceUtil.getMessage(messageKey.getKey(), LocaleContextHolder.getLocale());
    }

    @Getter
    @AllArgsConstructor
    public enum MessageKey {
        // todo complete it
        LOAN_APPLICATION_CANCEL_ALERT("loan.application.cancel.alert"),
        LOAN_APPLICATION_STATUS_WAITING_FOR_INQUIRY("loan.application.status.waiting.for.inquiry"),
        LOAN_APPLICATION_INQUIRY_WAITING("loan.application.inquiry.waiting"),
        LONA_APPLICATION_SETTLED_STATUS("loan.application.status.settled"),
        ;

        final String key;

    }
}
