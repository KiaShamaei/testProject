package ir.rahgozin.loan.mobilebff.controller.exception;

import ir.rahgozin.loan.common.exception.BluErrorResponse;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.common.exception.LogUtils;
import ir.rahgozin.loan.mobilebff.model.enumuration.ErrorMessageKey;
import ir.rahgozin.loan.mobilebff.utils.MessageUtil;
import lombok.extern.log4j.Log4j2;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Optional;

@Log4j2
@ControllerAdvice(basePackages = "ir.rahgozin.loan.mobilebff")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LoanMobileBFFRestControllerAdvice {

    @ExceptionHandler(LoanGeneralException.class)
    public ResponseEntity<BluErrorResponse> handleLoanGeneralException(LoanGeneralException e, HttpServletRequest request) {
        log.info(LogUtils.getErrorPattern(e), e);
        BluErrorResponse response = new BluErrorResponse(request.getRequestURI());
        response.setStatus(e.getHttpStatus().value());
        // todo error codes ?
        response.setCode(e.getCode());
        response.addInternalErrorName(e.getErrorName());
        Optional<String> errorMessage = MessageUtil.getErrorMessage(e.getErrorMessage());
        response.setMessage(errorMessage.orElseGet(() -> MessageUtil.getErrorMessage(ErrorMessageKey.UNHANDLED_ERROR)));
        if(errorMessage.isPresent()) {
            response.addDetail("args", Arrays.toString(e.getArgs()));
        } else {
            response.addDetail("reason", "message not found.");
        }
        return new ResponseEntity<>(response, HttpStatus.UNPROCESSABLE_ENTITY);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<BluErrorResponse> handleLoanGeneralException(Exception e, HttpServletRequest request) {
        log.info(LogUtils.getErrorPattern(e), e);
        BluErrorResponse response = new BluErrorResponse(request.getRequestURI());
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.setCode(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()));
        response.addInternalErrorName(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());
        response.setMessage(MessageUtil.getErrorMessage(ErrorMessageKey.UNHANDLED_ERROR));
        return new ResponseEntity<>(response, HttpStatus.UNPROCESSABLE_ENTITY);
    }

}
