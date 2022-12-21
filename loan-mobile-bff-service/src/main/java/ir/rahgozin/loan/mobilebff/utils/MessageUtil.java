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
        // whatif
        LOAN_WHATIF_PRODUCT_LAST_REPAYMENT("loan.whatif.product.last.repayment"),
        LOAN_WHATIF_PRODUCT_REPAYMENT("loan.whatif.product.repayment"),
        LOAN_WHATIF_PRODUCT_DESCRIPTION("loan.whatif.product.description"),

        // contract
        LOAN_AUTO_REPAYMENT_CONTRACT_NUMBER_ALERT("loan.autopayment.contract.number.alert"),
        LOAN_CONTRACT_CONTENT_TYPE_ALERT("loan.contract.contenttype.alert"),
        LOAN_CONTRACT_NO_SUCH_CONTENT_TYPE("loan.contract.no.such.contenttype"),
        LOAN_GREETING_WORD("loan.greeting.word"),

        // loan application
        LOAN_APPLICATION_CANCEL_ALERT("loan.application.cancel.alert"),
        LOAN_APPLICATION_STATUS_WAITING_FOR_INQUIRY("loan.application.status.waiting.for.inquiry"),
        LOAN_APPLICATION_INQUIRY_WAITING("loan.application.inquiry.waiting"),
        LONA_APPLICATION_SETTLED_STATUS("loan.application.status.settled"),
        LOAN_APPLICATION_EXPIRED_ALERT("loan.application.expired.alert"),
        LOAN_APPLICATION_STATUS_APPLICATION_EXPIRED("loan.application.status.application.expired"),
        LOAN_APPLICATION_STATUS_APPLICATION_CANCELED("loan.application.status.application.canceled"),
        LOAN_APPLICATION_STATUS_WAITING_FOR_SIGN("loan.application.status.waiting.for.sign"),
        LOAN_APPLICATION_STATUS_INQUIRY_REJECTED("loan.application.status.inquiry.rejected"),
        LOAN_APPLICATION_INQUIRY_REJECTED_NO_RETRY("loan.application.inquiry.result.message.INQUIRY_REJECTED.false"),
        LOAN_APPLICATION_INQUIRY_REJECTED_RETRY("loan.application.inquiry.result.message.INQUIRY_REJECTED.true"),
        LOAN_APPLICATION_INQUIRY_EXPIRED("loan.application.inquiry.expired"),
        LOAN_APPLICATION_INQUIRY_EXPIRED_MESSAGE("loan.application.inquiry.result.message.INQUIRY_EXPIRED"),
        LOAN_APPLICATION_ESTABLISHED("loan.application.status.established"),
        LOAN_APPLICATION_STATUS_WAITING_FOR_ESTABLISH_MESSAGE("loan.application.disbursement.waiting"),
        LOAN_APPLICATION_STATUS_WAITING_FOR_ESTABLISH("loan.application.status.waiting.for.established"),

        // loan
        LONA_ACCOUNT_NUMBER_NOT_FOUND("loan.accountnumber.notfound"),
        LOAN_STATUS_MANUAL_REPAYMENT("loan.status.manual.repayment"),
        LOAN_STATUS_AUTOMATIC_REPAYMENT("loan.status.automatic.repayment"),
        LOAN_STATUS_DUE_DATE_HAS_ARRIVED("loan.status.due.date.has.arrived"),
        LOAN_STATUS_ARREARS_STAGE("loan.status.arrears.stage"),
        LOAN_WHATIF_PRODUCT_WORD("loan.whatif.product.word"),
        LOAN_SIGN_DATE_WORD("loan.sign.date.word");

        final String key;

    }

    @Getter
    @AllArgsConstructor
    public enum ErrorMessageKey {
        UNHANDLED_ERROR("unhandled_error");
        final String key;
    }

}
