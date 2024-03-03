package ir.rahgozin.loan.mobilebff.infrastructure.config;

import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.Message;
import com.google.protobuf.util.JsonFormat;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Log4j2
@Aspect
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProtobufLoggerAspect {

    private static final JsonFormat.Printer jsonPrinter = JsonFormat.printer().omittingInsignificantWhitespace();
    @Value("${logging.protobuf.enabled}")
    boolean isProtobufLoggingEnabled;
    @Value("${application.name:loan-mobile-adapter}")
    String applicationName;
    @Pointcut("execution(* ir.rahgozin.loan.mobilebff.controller..*.*(..))")
    public void controllerPointCut() {}

    @Before("controllerPointCut()")
    public void logRequest(JoinPoint joinPoint) throws Throwable {
        if (isProtobufLoggingEnabled) {
            for (Object arg : joinPoint.getArgs()) {
                if(arg instanceof Message message) {
                    log.info("Protobuf is sent to {} with arg={}", joinPoint.getSignature().getName(),  jsonPrinter.print(message));
                }
            }
        }
    }

    @AfterReturning(value = "controllerPointCut()", returning = "response")
    public void logResponse(JoinPoint joinPoint, Object response) throws InvalidProtocolBufferException {
        if (isProtobufLoggingEnabled) {
            if(response instanceof Message message) {
                log.info("Protobuf returned from {} with arg={}", joinPoint.getSignature().getName(),  jsonPrinter.print(message));
            }
        }
    }
}

