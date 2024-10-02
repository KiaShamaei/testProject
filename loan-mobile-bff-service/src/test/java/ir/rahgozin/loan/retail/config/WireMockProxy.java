package ir.rahgozin.loan.retail.config;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WireMockProxy {
    String name;
    int port;
    String url;
    boolean isRecordingEnable;
    boolean isActive;
}
