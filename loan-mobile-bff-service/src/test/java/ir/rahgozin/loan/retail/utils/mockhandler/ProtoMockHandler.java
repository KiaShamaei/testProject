package ir.rahgozin.loan.retail.utils.mockhandler;

import com.blubank.commons.types.types.*;
import com.ibm.icu.number.NumberFormatter;
import com.ibm.icu.util.MeasureUnit;
import ir.rahgozin.common.dateutils.ZoneUtils;
import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import org.springframework.context.annotation.Profile;
import org.springframework.context.i18n.LocaleContextHolder;
import solutions.saman.base.Amount;
import solutions.saman.base.DateTime;
import solutions.saman.base.Percent;
import solutions.saman.base.URI;
import solutions.saman.bluebank.AccountNumber;
import solutions.saman.presentation.ImageAsset;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Locale;

import static com.blubank.commons.types.types.BluAccountNumber.formatAccountNumber;

@Profile("test")
public class ProtoMockHandler {

    public DateTime mockDateTime(ZonedDateTime zonedDateTime) {
        return new BDateTime(new BTimestamp(zonedDateTime.toInstant()), LocaleContextHolder.getLocale()).toProto();
    }

    public DateTime mockDateTime(LocalDate localDate) {
        ZonedDateTime zonedDateTime = localDate.atStartOfDay(ZoneUtils.getUTCZoneId());
        return mockDateTime(zonedDateTime);
    }

    public Amount mockAmount(BigDecimal amount) {
        if (BigDecimalUtils.areEqual(amount, BigDecimal.ZERO)) {
            BAmount bAmount = new BAmount(amount.toString(), LocaleContextHolder.getLocale());
            return Amount.newBuilder().setCurrency(bAmount.getCurrency().toProto()).setValue(bAmount.getValue().toProto()).setLocalizedDescription(bAmount.getLocalizedDescription()).build();
        }
        return new BAmount(amount.toString(), LocaleContextHolder.getLocale()).toProto();
    }

    public Percent mockPercent(BigDecimal bigDecimal) {
        String percent = NumberFormatter.withLocale(LocaleContextHolder.getLocale())
                .unit(MeasureUnit.PERCENT)
                .format(bigDecimal.doubleValue()).toString();

        return Percent.newBuilder()
                .setRawValue(bigDecimal.doubleValue())
                .setLocalizedDescription(percent)
                .build();
    }

    public AccountNumber mockAccountNumber(String accountNumber) {
        String lightPath = "light";
        String darkPath = "dark";
        ImageAsset.Builder imageAsset = ImageAsset.newBuilder().setBaseUri(URI.newBuilder().setAbsoluteString("minioBaseUrl").build())
                .setPdfRelativePath("light.pdf")
                .setSvgRelativePath("light.svg")
                .setRasterRelativePath(BImageAssetRasterRelativePath.builder().hdpi(lightPath).mdpi(lightPath).xhdpi(lightPath).xxhdpi(lightPath).xxxhdpi(lightPath).build().toProto())
                .setDarkStyle(ImageAsset.newBuilder().setBaseUri(URI.newBuilder().setAbsoluteString("minioBaseUrl"))
                        .setPdfRelativePath("dark.pdf")
                        .setSvgRelativePath("dark.svg")
                        .setRasterRelativePath(BImageAssetRasterRelativePath.builder().hdpi(darkPath).mdpi(darkPath).xhdpi(darkPath).xxhdpi(darkPath).xxxhdpi(darkPath).build().toProto()));
        return AccountNumber.newBuilder()
                .setBank(solutions.saman.bluebank.Bank.newBuilder().setId("this.swift").setLocalizedDescription("blu").setLogo(imageAsset).setNamedLogo(imageAsset).build())
                .setRawValue("this.identifier")
                .setLatinDescription(formatAccountNumber(accountNumber, (Locale) null))
                .setLocalizedDescription(formatAccountNumber(accountNumber, Defaults.DEFAULT_LOCALE))
                .build();
    }
}
