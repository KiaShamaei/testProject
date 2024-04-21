package ir.rahgozin.loan.retail.infrastructure.utils;


import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import solutions.saman.base.Amount;

import java.math.BigDecimal;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public final class ProtoMathUtil {

    final ProtoMapperUtil protoMapperUtil;

    public Amount subtract(Amount from, Amount to) {
        BigDecimal subtracted = protoMapperUtil.mapBigDecimal(from).subtract(protoMapperUtil.mapBigDecimal(to));
        return protoMapperUtil.mapAmount(subtracted);
    }

}
