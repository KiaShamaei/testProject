package ir.rahgozin.loan.mobilebff.infrastructure.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import ir.rahgozin.common.dateutils.DateUtils;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.ZonedDateTime;


@Component
public class ZonedDateTimeSerializer extends StdSerializer<ZonedDateTime> {
    protected ZonedDateTimeSerializer() {
        super(ZonedDateTime.class);
    }

    @Override
    public void serialize(ZonedDateTime date, JsonGenerator generator, SerializerProvider arg) throws IOException {
        generator.writeString(DateUtils.getStandardISO8601TimeStamp(date));
    }
}
