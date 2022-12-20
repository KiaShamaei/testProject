package ir.rahgozin.loan.mobilebff.utils.mapping;


import com.blubank.commons.types.types.BAmount;
import com.blubank.commons.types.types.BDateTime;
import com.blubank.commons.types.types.BTimestamp;
import com.blubank.commons.types.types.BluAccountNumber;
import com.ibm.icu.number.NumberFormatter;
import com.ibm.icu.text.RuleBasedNumberFormat;
import com.ibm.icu.util.MeasureUnit;
import ir.rahgozin.common.dateutils.ZoneUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import org.springframework.context.i18n.LocaleContextHolder;
import solutions.saman.base.Amount;
import solutions.saman.base.DateTime;
import solutions.saman.base.Percent;
import solutions.saman.bluebank.AccountNumber;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;

@Mapper(componentModel = "spring")
public abstract class ProtoMapperUtil {

    public String generateNumbersSeperatedByWord(int minNumber, int maxNumber, String word) {
        RuleBasedNumberFormat numberFormat = new RuleBasedNumberFormat(LocaleContextHolder.getLocale(), RuleBasedNumberFormat.SPELLOUT);
        if (minNumber == maxNumber) {
            return numberFormat.format(minNumber, "%spellout-cardinal");
        } else {
            String min = numberFormat.format(minNumber, "%spellout-cardinal");
            String max = numberFormat.format(maxNumber, "%spellout-cardinal");
            return min.concat(" ").concat(word).concat(" ").concat(max);
        }
    }

    @Named("mapId")
    public String mapId(String id) {
        return "/".concat(id);
    }

    @Named("extractId")
    public String extractId(String id) {
        return id.split("/")[1];
    }

    public Percent mapPercent(BigDecimal bigDecimal) {
        String percent = NumberFormatter.withLocale(LocaleContextHolder.getLocale())
                .unit(MeasureUnit.PERCENT)
                .format(bigDecimal.doubleValue()).toString();

        return Percent.newBuilder()
                .setRawValue(bigDecimal.doubleValue() / 100)
                .setLocalizedDescription(percent)
                .build();
    }

    public Amount mapAmount(BigDecimal amount) {
        return new BAmount(amount.toString(), LocaleContextHolder.getLocale()).toProto();
    }

    public BigDecimal mapBigDecimal(Amount amount) {
        return new BigDecimal(amount.getValue().getRawValue());
    }

    public DateTime mapDateTime(ZonedDateTime zonedDateTime) {
        return new BDateTime(new BTimestamp(zonedDateTime.toInstant()), LocaleContextHolder.getLocale()).toProto();
    }

    public DateTime mapDateTime(LocalDate localDate) {
        ZonedDateTime zonedDateTime = localDate.atStartOfDay(ZoneUtils.getTehranZoneId());
        return mapDateTime(zonedDateTime);
    }

    @Named("mapAccountNumber")
    public AccountNumber mapAccountNumber(String accountNumber) {
        return new BluAccountNumber(accountNumber).toProto();
    }

}
