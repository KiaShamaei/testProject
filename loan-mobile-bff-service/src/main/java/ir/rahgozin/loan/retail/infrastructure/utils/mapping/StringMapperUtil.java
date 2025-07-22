package ir.rahgozin.loan.retail.infrastructure.utils.mapping;

import com.blubank.commons.types.types.BDateTime;
import com.ibm.icu.text.RuleBasedNumberFormat;
import ir.rahgozin.common.dateutils.ZoneUtils;
import ir.rahgozin.loan.retail.adapter.condition.template.GuarantorTemplate;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import org.mapstruct.Mapper;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.LocalDate;

@Mapper(componentModel = "spring")
public class StringMapperUtil {


    public static String formatToOrdinalDate(LocalDate date) {
        String day = new BDateTime(date.atStartOfDay(ZoneUtils.getUTCZoneId()).toInstant(), LocaleContextHolder.getLocale()).getDateFormatted().getShortFormatted().split("/")[2];
        return day.concat(MessageUtil.getMessage(MessageKey.LOAN_SIGN_DATE_WORD)).concat(" هر ماه");
    }

    public static String formatToLongFormattedDate(LocalDate localDate) {
        return DateTimeUtil.map(localDate.atStartOfDay()).getFormattedDate().getLongFormatted();
    }

    public String generateCardinalInterval(int minNumber, int maxNumber, String word) {
        if (minNumber == maxNumber) {
            return formatToCardinalNumber(minNumber);
        } else {
            String min = formatToCardinalNumber(minNumber);
            String max = formatToCardinalNumber(maxNumber);
            return min.concat(" ").concat(word).concat(" ").concat(max);
        }
    }

    public static String formatToCardinalNumber(int number) {
        RuleBasedNumberFormat numberFormat = new RuleBasedNumberFormat(LocaleContextHolder.getLocale(), RuleBasedNumberFormat.SPELLOUT);
        return numberFormat.format(number, "%spellout-cardinal");
    }

    public static String generatePersianOrdinalNumber(int number) {
        if (number == 1) {
            return MessageUtil.getMessage(MessageKey.NUMBER_ONE_PERSIAN_ORDINAL);
        } else if (number == 3) {
            return MessageUtil.getMessage(MessageKey.NUMBER_THREE_PERSIAN_ORDINAL);
        } else {
            return formatToCardinalNumber(number).concat(MessageUtil.getMessage(MessageKey.PERSIAN_ORDINAL_SUFFIX_FOR_NUMBERS_THAN_ONE));
        }
    }

    public static String generatePersianOrdinalNumberWithTh(LocalDate date) {
        String dayInText;
        String dayInNumber = new BDateTime(date.atStartOfDay(ZoneUtils.getUTCZoneId()).toInstant(), LocaleContextHolder.getLocale()).getDateFormatted().getShortFormatted().split("/")[2];
        if (Integer.parseInt(dayInNumber) == 1) {
            dayInText = generatePersianOrdinalNumber(Integer.parseInt(dayInNumber));
        } else {
            dayInText = dayInNumber;
        }
        return dayInText.concat(" هر ماه");
    }

    public static String getGuarantorPaymentTitleDescription(int index) {
        return MessageUtil.getMessage(MessageKey.GUARANTOR_REPAYMENT_TITLE).concat(" ")
                .concat(MessageUtil.getMessage(MessageKey.GUARANTOR_WORD).concat(" "))
                .concat(MessageUtil.getMessage(GuarantorTemplate.builder().index(index).build()));
    }

    public static String getGuarantorTitleDescription(int index) {
        return MessageUtil.getMessage(MessageKey.GUARANTOR_WORD).concat(" ")
                .concat(MessageUtil.getMessage(GuarantorTemplate.builder().index(index).build()));
    }
}
