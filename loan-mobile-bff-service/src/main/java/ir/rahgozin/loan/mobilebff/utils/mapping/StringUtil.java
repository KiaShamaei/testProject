package ir.rahgozin.loan.mobilebff.utils.mapping;

import com.blubank.commons.types.types.BDateTime;
import com.blubank.commons.types.types.util.ResourceUtil;
import ir.rahgozin.common.dateutils.ZoneUtils;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.LocalDate;

public class StringUtil {


    public static String formatToOrdinalDate(LocalDate date) {
        String day = new BDateTime(date.atStartOfDay(ZoneUtils.getTehranZoneId()).toInstant(), LocaleContextHolder.getLocale()).getDateFormatted().getShortFormatted().split("/")[2];
        return day.concat(ResourceUtil.getMessage("loan.sign.date.word", LocaleContextHolder.getLocale())).concat(" هر ماه");
    }

}
