package ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping;

import com.google.protobuf.ByteString;

public class ByteStringUtil {

    private ByteStringUtil() {
    }

    public static String map(ByteString byteString) {
        return byteString.toStringUtf8();
    }

    public static ByteString map(String string) {
        return ByteString.copyFromUtf8(string);
    }

}