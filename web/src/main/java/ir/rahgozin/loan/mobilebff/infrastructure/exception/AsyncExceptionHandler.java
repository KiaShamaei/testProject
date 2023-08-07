package ir.rahgozin.loan.mobilebff.infrastructure.exception;

import ir.rahgozin.loan.common.exception.LogUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Component
@Log4j2
public class AsyncExceptionHandler implements AsyncUncaughtExceptionHandler {
    @Override
    public void handleUncaughtException(Throwable ex, Method method, Object... params) {
        log.error(LogUtils.getErrorPattern("Unexpected asynchronous exception raised at : "
                + method.getDeclaringClass().getName() + "." + method.getName() + " .params: "+ params, ex), ex);
    }
}
