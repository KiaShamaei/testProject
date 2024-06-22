package ir.rahgozin.loan.retail.infrastructure.utils;

import com.google.protobuf.Descriptors;
import com.google.protobuf.GeneratedMessageV3;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;


@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ProtobufUtil {

    @SuppressWarnings("unchecked")
    public static <T> T getFieldValue(GeneratedMessageV3 message, String fieldName) {
        Descriptors.FieldDescriptor fieldDescriptor = message.getDescriptorForType().findFieldByName(fieldName);
        return (T) message.getField(fieldDescriptor);
    }

    public static <T> T getChainedFieldValue(GeneratedMessageV3 message, String fieldChainPattern) {
        String[] fieldChain = fieldChainPattern.split("\\.");
        return getChainedFieldValue(message, fieldChain);
    }

    public static <T> T getChainedFieldValue(GeneratedMessageV3 message, String... fieldChain) {
        ChainedFieldUtil fieldChainUtil = startChain(message);
        Arrays.stream(fieldChain).forEach(fieldChainUtil::getFieldValue);
        return fieldChainUtil.get();
    }

    public static ChainedFieldUtil startChain(GeneratedMessageV3 context) {
        return new ChainedFieldUtil(context);
    }

    @RequiredArgsConstructor
    public static class ChainedFieldUtil {

        final GeneratedMessageV3 context;
        Object currentObject;

        public ChainedFieldUtil getFieldValue(String fieldName) {
            if (currentObject == null) {
                Optional<Descriptors.FieldDescriptor> fieldDescriptor = context.getDescriptorForType().getFields()
                        .stream().filter(descriptor -> Objects.equals(descriptor.getJsonName(), fieldName))
                        .findFirst();
                if (fieldDescriptor.isEmpty()) {
                    return null;
                }
                currentObject = context.getField(fieldDescriptor.get());
            } else if (currentObject instanceof GeneratedMessageV3 message) {
                Optional<Descriptors.FieldDescriptor> fieldDescriptor = message.getDescriptorForType().getFields()
                        .stream().filter(descriptor -> Objects.equals(descriptor.getJsonName(), fieldName))
                        .findFirst();
                if (fieldDescriptor.isEmpty()) {
                    return null;
                }
                currentObject = message.getField(fieldDescriptor.get());
            } else {
                throw new IllegalStateException("invalid chain for finding fields current chain object is [" + currentObject + "]");
            }
            return this;
        }

        @SuppressWarnings("unchecked")
        public <T> T get() {
            return (T) currentObject;
        }

    }
}
