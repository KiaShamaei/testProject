package ir.rahgozin.loan.mobilebff.utils;

import com.blubank.commons.types.types.util.ResourceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.context.i18n.LocaleContextHolder;
import java.util.Optional;


public class MessageUtil {

    private static final String MESSAGES_BASE_NAME = "mobile-bff-messages";
    private static final String ERROR_MESSAGES_BASE_NAME = "mobile-bff-error-messages";

    public static String getMessage(MessageKey messageKey) {
        return ResourceUtil.get(MESSAGES_BASE_NAME, messageKey.getKey(), LocaleContextHolder.getLocale());
    }

    public static Optional<String> getErrorMessage(String errorMessageKey) {
        try {
            return Optional.ofNullable(ResourceUtil.get(ERROR_MESSAGES_BASE_NAME, errorMessageKey, LocaleContextHolder.getLocale()));
        } catch (RuntimeException unused) {
            return Optional.empty();
        }
    }

    public static String getErrorMessageOrDefault(String errorMessageKey) {
        return getErrorMessage(errorMessageKey)
                .orElseGet(() -> ResourceUtil.get(ERROR_MESSAGES_BASE_NAME, ErrorMessageKey.UNHANDLED_ERROR.getKey(), LocaleContextHolder.getLocale()));
    }

    public static String getErrorMessage(ErrorMessageKey errorMessageKey) {
        return ResourceUtil.get(ERROR_MESSAGES_BASE_NAME, errorMessageKey.getKey(), LocaleContextHolder.getLocale());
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

    @Getter
    @AllArgsConstructor
    public enum ErrorMessageKey {
        UNHANDLED_ERROR("unhandled_error");
        final String key;
    }

}
