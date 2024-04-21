package ir.rahgozin.loan.retail.infrastructure.utils.mapping;

import com.google.protobuf.StringValue;

public class WrappersUtils {

    private WrappersUtils() {
    }

    public static String map(com.google.protobuf.StringValue stringValue) {
        return stringValue.getValue();
    }

    public static StringValue map(String string) {
        return StringValue.newBuilder().setValue(string).build();
    }

}
