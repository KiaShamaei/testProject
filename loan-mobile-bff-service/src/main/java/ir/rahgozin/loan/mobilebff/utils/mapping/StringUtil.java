package ir.rahgozin.loan.mobilebff.utils.mapping;

import com.blubank.commons.types.types.BDateTime;
import ir.rahgozin.common.dateutils.ZoneUtils;
import ir.rahgozin.loan.mobilebff.utils.MessageUtil;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.LocalDate;

public class StringUtil {


    public static String formatToOrdinalDate(LocalDate date) {
        String day = new BDateTime(date.atStartOfDay(ZoneUtils.getTehranZoneId()).toInstant(), LocaleContextHolder.getLocale()).getDateFormatted().getShortFormatted().split("/")[2];
        return day.concat(MessageUtil.getMessage(MessageUtil.MessageKey.LOAN_SIGN_DATE_WORD)).concat(" هر ماه");
    }

}
