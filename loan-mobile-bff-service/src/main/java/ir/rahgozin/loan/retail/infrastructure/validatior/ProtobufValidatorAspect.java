package ir.rahgozin.loan.retail.infrastructure.validatior;


import com.google.protobuf.ByteString;
import com.google.protobuf.GeneratedMessageV3;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.infrastructure.utils.ProtobufUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

@Log4j2
@Aspect
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProtobufValidatorAspect {

    @Pointcut(value = "execution(* ir.rahgozin.loan.retail.controller.rpc..*.*(..)) && @annotation(validator)")
    public void validatorPointcut(Validator validator) {
    }

    @Pointcut(value = "execution(* ir.rahgozin.loan.retail.controller.rpc..*.*(..)) && @annotation(validators)")
    public void validatorsPointcut(Validators validators) {
    }

    @Before(value = "validatorPointcut(validator)", argNames = "joinPoint,validator")
    public void validateRequest(JoinPoint joinPoint, Validator validator) {
        GeneratedMessageV3 protobufRequest = (GeneratedMessageV3) Arrays.stream(joinPoint.getArgs())
                .filter(GeneratedMessageV3.class::isInstance)
                .findFirst().orElse(null);

        if (Objects.isNull(protobufRequest)) {
            log.info("Protobuf request is null during validation for method {}", joinPoint.getSignature().getName());
            //skip the validation
            return;
        }

        Optional<Object> chainedFieldValue = Optional.ofNullable(ProtobufUtil.getChainedFieldValue(protobufRequest, validator.name()));
        if (chainedFieldValue.isEmpty()) {
            log.info("{} field is not found", validator.name());
            //skip the validation
            return;
        }

        Object fieldValue = chainedFieldValue.get();

        checkRegex(validator, fieldValue);

        checkMin(validator, fieldValue);

        checkMax(validator, fieldValue);

        checkNotEmpty(validator, fieldValue);
    }


    @Before(value = "validatorsPointcut(validators)", argNames = "joinPoint,validators")
    public void validateRequest(JoinPoint joinPoint, Validators validators) {
        GeneratedMessageV3 protobufRequest = (GeneratedMessageV3) Arrays.stream(joinPoint.getArgs())
                .filter(GeneratedMessageV3.class::isInstance)
                .findFirst().orElse(null);

        if (Objects.isNull(protobufRequest)) {
            log.info("GeneratedMessageV3 not ");
            //skip the validation
            return;
        }

        Arrays.stream(validators.value()).forEach(validator -> {
            Optional<Object> chainedFieldValue = Optional.ofNullable(ProtobufUtil.getChainedFieldValue(protobufRequest, validator.name()));
            if (chainedFieldValue.isEmpty()) {
                log.info("{} field is not found", validator.name());
                //skip the validation
                return;
            }

            Object fieldValue = chainedFieldValue.get();

            checkRegex(validator, fieldValue);

            checkMin(validator, fieldValue);

            checkMax(validator, fieldValue);

            checkNotEmpty(validator, fieldValue);
        });

    }

    private void checkNotEmpty(Validator validator, Object fieldValue) {
        if (!(fieldValue instanceof String) && !(fieldValue instanceof ByteString)) {
            return;
        }

        if (validator.notEmpty() && (String.valueOf(fieldValue)).isEmpty()) {
            log.error("protobuf request is not valid for field: {} and notEmpty flag: true", validator.name());
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_BAD_REQUEST_INPUT);
        }
    }

    private void checkMax(Validator validator, Object fieldValue) {
        if (validator.max().isEmpty()) {
            return;
        }
        BigDecimal max = new BigDecimal(validator.max());

        if (max.compareTo(new BigDecimal(String.valueOf(fieldValue))) < 0) {
            log.error("protobuf request is not valid for field: {} and max: {} by passing value: {}", validator.name(), validator.max(), fieldValue);
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_BAD_REQUEST_INPUT);
        }
    }

    private void checkMin(Validator validator, Object fieldValue) {
        if (validator.min().isEmpty()) {
            return;
        }
        BigDecimal min = new BigDecimal(validator.min());

        if (min.compareTo(new BigDecimal(String.valueOf(fieldValue))) > 0) {
            log.error("protobuf request is not valid for field: {} and min: {} by passing value: {}", validator.name(), validator.min(), fieldValue);
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_BAD_REQUEST_INPUT);
        }
    }

    private void checkRegex(Validator validator, Object fieldValue) {
        Pattern pattern = validator.regex().pattern();
        if (Objects.isNull(pattern) || validator.regex().equals(Validator.ValidationType.NONE)) {
            return;
        }
        boolean matches = pattern.matcher(String.valueOf(fieldValue)).matches();

        if (!matches) {
            log.error("protobuf request is not valid for field: {} and regex: {} by passing value: {}", validator.name(), validator.regex(), fieldValue);
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_BAD_REQUEST_INPUT);
        }
    }

}
