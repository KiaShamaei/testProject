package ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping;

import com.google.protobuf.ByteString;

import java.util.Base64;

public class GeneralTypeUtils {
    private GeneralTypeUtils(){}

    public static ByteString base64StringToByteArray(String base64encodedString){
        return ByteString.copyFrom(Base64.getDecoder().decode(base64encodedString));
    }
}
