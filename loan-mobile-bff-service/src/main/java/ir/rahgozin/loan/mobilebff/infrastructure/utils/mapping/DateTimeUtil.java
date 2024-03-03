package ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping;

import com.blubank.commons.types.types.BDateTime;
import ir.rahgozin.common.dateutils.ZoneUtils;
import org.springframework.context.i18n.LocaleContextHolder;
import solutions.saman.base.DateTime;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

public class DateTimeUtil {

    private DateTimeUtil() {
    }

    public static LocalDateTime map(DateTime dateTime) {
        return LocalDateTime.ofInstant(BDateTime.fromProtoToJava(dateTime), ZoneOffset.UTC);
    }

    public static DateTime map(LocalDateTime localDateTime) {
        return new BDateTime(localDateTime.atZone(ZoneUtils.getUTCZoneId()).toInstant(), LocaleContextHolder.getLocale()).toProto();
    }

}