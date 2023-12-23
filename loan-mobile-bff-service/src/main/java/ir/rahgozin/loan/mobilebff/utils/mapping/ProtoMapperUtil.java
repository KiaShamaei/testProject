package ir.rahgozin.loan.mobilebff.utils.mapping;


import com.blubank.commons.types.types.BAmount;
import com.blubank.commons.types.types.BDateTime;
import com.blubank.commons.types.types.BTimestamp;
import com.blubank.commons.types.types.BluAccountNumber;
import com.google.protobuf.ByteString;
import com.google.rpc.Status;
import com.ibm.icu.number.NumberFormatter;
import com.ibm.icu.text.RuleBasedNumberFormat;
import com.ibm.icu.util.MeasureUnit;
import ir.rahgozin.common.dateutils.ZoneUtils;
import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.mobilebff.model.enumuration.MessageKey;
import ir.rahgozin.loan.mobilebff.utils.MessageUtil;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import org.springframework.context.i18n.LocaleContextHolder;
import solutions.saman.base.Amount;
import solutions.saman.base.DateTime;
import solutions.saman.base.Percent;
import solutions.saman.base.ResponseContext;
import solutions.saman.bluebank.AccountNumber;
import solutions.saman.bluebank.LoanExtraAmount;
import solutions.saman.bluebank.LoanExtraAmountStatus;

import javax.annotation.Nullable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

@Mapper(componentModel = "spring")
public abstract class ProtoMapperUtil {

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
                .setRawValue(bigDecimal.doubleValue())
                .setLocalizedDescription(percent)
                .build();
    }

    public Amount mapAmount(BigDecimal amount) {
        if (BigDecimalUtils.areEqual(amount, BigDecimal.ZERO)) {
            BAmount bAmount = new BAmount(amount.toString(), LocaleContextHolder.getLocale());
            return Amount.newBuilder().setCurrency(bAmount.getCurrency().toProto()).setValue(bAmount.getValue().toProto()).setLocalizedDescription(bAmount.getLocalizedDescription()).build();
        }
        return new BAmount(amount.toString(), LocaleContextHolder.getLocale()).toProto();
    }

    public BigDecimal mapBigDecimal(Amount amount) {
        return new BigDecimal(amount.getValue().getRawValue());
    }

    public DateTime mapDateTime(ZonedDateTime zonedDateTime) {
        return new BDateTime(new BTimestamp(zonedDateTime.toInstant()), LocaleContextHolder.getLocale()).toProto();
    }

    public DateTime mapDateTime(LocalDate localDate) {
        ZonedDateTime zonedDateTime = localDate.atStartOfDay(ZoneUtils.getUTCZoneId());
        return mapDateTime(zonedDateTime);
    }

    @Named("mapAccountNumber")
    public AccountNumber mapAccountNumber(String accountNumber) {
        return new BluAccountNumber(accountNumber).toProto();
    }

    public ResponseContext buildResponseContext(@Nullable ByteString requestId) {
        ResponseContext.Builder builder = ResponseContext.newBuilder()
                .setCorrelationId(ByteStringUtil.map(UUID.randomUUID().toString()));
        if (Optional.ofNullable(requestId).isPresent()) {
            builder.setRequestId(requestId);
        }
        builder.setStatus(Status.newBuilder().setCode(0).build());
        return builder.build();
    }
}
