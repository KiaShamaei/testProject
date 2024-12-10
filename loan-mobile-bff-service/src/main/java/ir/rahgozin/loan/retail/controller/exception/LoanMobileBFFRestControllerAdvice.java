package ir.rahgozin.loan.retail.controller.exception;

import ir.rahgozin.loan.common.exception.BluErrorResponse;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.common.exception.LogUtils;
import ir.rahgozin.loan.retail.model.enumuration.ErrorMessageKey;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import lombok.extern.log4j.Log4j2;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import javax.servlet.http.HttpServletRequest;
import java.text.MessageFormat;
import java.util.Arrays;
import java.util.Optional;
import java.util.regex.Pattern;

@Log4j2
@ControllerAdvice(basePackages = "ir.rahgozin.loan.retail")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LoanMobileBFFRestControllerAdvice {
    private final Pattern pattern = Pattern.compile("[^0-9]");

    @ExceptionHandler(LoanGeneralException.class)
    public ResponseEntity<BluErrorResponse> handleLoanGeneralException(LoanGeneralException e, HttpServletRequest request) {
        log.info(LogUtils.getErrorPattern(e), e);
        BluErrorResponse response = new BluErrorResponse(request.getRequestURI());
        response.setStatus(e.getHttpStatus().value());
        // todo error codes ?
        response.setCode(getConvertedToIntegerErrorCode(e.getCode()));
        response.addInternalErrorName(e.getErrorName());
        Optional<String> errorMessage = MessageUtil.getErrorMessage(e.getErrorName());
        if (errorMessage.isPresent()) {
            response.setMessage(MessageFormat.format(errorMessage.get(), e.getArgs()));
            response.addDetail("args", Arrays.toString(e.getArgs()));
        } else {
            response.setMessage(MessageUtil.getErrorMessage(ErrorMessageKey.UNHANDLED_ERROR));
            response.addDetail("reason", "message not found.");
        }
        return new ResponseEntity<>(response, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    private String getConvertedToIntegerErrorCode(String errorCode) {
        return pattern.matcher(errorCode).replaceAll("");
    }
}
