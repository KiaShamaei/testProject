package ir.rahgozin.loan.mobilebff.infrastructure.utils;

import com.blubank.commons.types.types.util.ResourceUtil;
import ir.rahgozin.loan.common.exception.LogUtils;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.messagetemplate.MessageTemplateDto;
import ir.rahgozin.loan.mobilebff.model.enumuration.ErrorMessageKey;
import ir.rahgozin.loan.mobilebff.model.enumuration.MessageKey;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Collection;
import java.util.Locale;
import java.util.Optional;

@Log4j2
public class MessageUtil {

    private static final String MESSAGES_BASE_NAME = "mobile-bff-messages";
    private static final String ERROR_MESSAGES_BASE_NAME = "mobile-bff-error-messages";

    public static String getMessage(MessageKey messageKey) {
        return ResourceUtil.get(MESSAGES_BASE_NAME, messageKey.getKey(), LocaleContextHolder.getLocale());
    }

    public static String getMessage(MessageKey messageKey, Collection<?> params) {
        return String.format(ResourceUtil.get(MESSAGES_BASE_NAME, messageKey.getKey(), LocaleContextHolder.getLocale()), params.toArray());
    }

    public static String getMessage(MessageTemplateDto templateDto) {
        return String.format(ResourceUtil.get(MESSAGES_BASE_NAME, templateDto.prefix().concat(templateDto.message()), LocaleContextHolder.getLocale()));
    }

    public static Optional<String> getErrorMessage(String errorMessageKey) {
        try {
            return Optional.ofNullable(ResourceUtil.get(ERROR_MESSAGES_BASE_NAME, errorMessageKey, LocaleContextHolder.getLocale()));
        } catch (RuntimeException unused) {
            return Optional.empty();
        }
    }

    public static Optional<String> getErrorMessage(String errorMessageKey, Locale locale) {
        try {
            return Optional.ofNullable(ResourceUtil.get(ERROR_MESSAGES_BASE_NAME, errorMessageKey, locale));
        } catch (RuntimeException e) {
            log.error(LogUtils.getErrorPattern(e));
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

}
