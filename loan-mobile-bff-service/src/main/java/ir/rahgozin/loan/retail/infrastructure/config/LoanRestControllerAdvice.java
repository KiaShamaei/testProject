package ir.rahgozin.loan.retail.infrastructure.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import ir.rahgozin.loan.common.exception.BluErrorResponse;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LogUtils;
import ir.rahgozin.loan.retail.client.exception.ExternalServiceErrorCodeEnums;
import ir.rahgozin.loan.retail.infrastructure.exception.ExternalServicesExceptionEnum;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.security.SecureRandom;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum.ERROR_BAD_REQUEST_INPUT;


@ControllerAdvice
@RequiredArgsConstructor
@Log4j2
public class LoanRestControllerAdvice {
    private static final String INTERNAL_SERVER_ERROR_MSG = MessageUtil.getErrorMessage("unhandled_error", new Locale("fa", "ir")).orElse("error");
    private static final String INTERNAL_SERVER_ERROR_CODE = "00000001";
    private final Pattern pattern = Pattern.compile("[^0-9]");

    private final ObjectMapper mapper;

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<BluErrorResponse> handleHttpMessageNotReadableException(HttpMessageNotReadableException e, HttpServletRequest request) {
        log.error(LogUtils.getErrorPattern(e), e);
        ExceptionsErrorCodeEnum errorCodeEnum = ExceptionsErrorCodeEnum.ERROR_BAD_REQUEST_INPUT;
        BluErrorResponse bluErrorResponse = new BluErrorResponse(request.getRequestURI(), INTERNAL_SERVER_ERROR_MSG,
                getConvertedToIntegerErrorCode(errorCodeEnum.getErrorCode()));
        bluErrorResponse.setStatus(errorCodeEnum.getHttpStatus().value());
        bluErrorResponse.addDetail("error", e.getMessage());
        return new ResponseEntity<>(bluErrorResponse, HttpStatus.BAD_REQUEST);
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BluErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        log.error(LogUtils.getErrorPattern(e), e);

        List<Object> list = new ArrayList<>();
        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            list.add(fieldError.getField());
            list.add(fieldError.getCode());
        }
        ExceptionsErrorCodeEnum errorCodeEnum = ExceptionsErrorCodeEnum.ERROR_BAD_REQUEST_INPUT;
        BluErrorResponse bluErrorResponse = new BluErrorResponse(request.getRequestURI(), INTERNAL_SERVER_ERROR_MSG,
                getConvertedToIntegerErrorCode(errorCodeEnum.getErrorCode()), list.toArray());
        bluErrorResponse.setStatus(errorCodeEnum.getHttpStatus().value());
        return new ResponseEntity<>(bluErrorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<BluErrorResponse> handleFeignException(FeignException e, HttpServletRequest request) throws IOException {
        log.warn(LogUtils.getErrorPattern(e), e);

        if (e.getCause() instanceof SocketTimeoutException) {
            BluErrorResponse response = new BluErrorResponse(request.getRequestURI());

            response.setMessage(INTERNAL_SERVER_ERROR_MSG);
            response.setCodeAndName(ExternalServiceErrorCodeEnums.ERROR_TIME_OUT_IN_EXTERNAL_SERVICE_CALL);
            response.setStatus(HttpStatus.REQUEST_TIMEOUT.value());
            response.setCode(getConvertedToIntegerErrorCode(response.getCode()));
            return new ResponseEntity<>(response, HttpStatus.REQUEST_TIMEOUT);
        }

        return translateNonCoreErrors(e, e.contentUTF8(), request);

    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<BluErrorResponse> handleMissingRequestHeaderException(MissingRequestHeaderException e, HttpServletRequest request) {
        log.warn(LogUtils.getErrorPattern(e), e);

        ExceptionsErrorCodeEnum errorCodeEnum = ExceptionsErrorCodeEnum.ERROR_INTERNAL_SERVER_ERROR;
        BluErrorResponse bluErrorResponse = new BluErrorResponse(request.getRequestURI(),
                INTERNAL_SERVER_ERROR_MSG, getConvertedToIntegerErrorCode(errorCodeEnum.getErrorCode()), new Object[]{"headerName", e.getHeaderName()});
        bluErrorResponse.setStatus(errorCodeEnum.getHttpStatus().value());
        bluErrorResponse.addDetail("headerName", e.getHeaderName());
        return new ResponseEntity<>(bluErrorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<BluErrorResponse> handleException(Exception e, HttpServletRequest request) {
        int trackingNo = new SecureRandom().nextInt(9999);
        log.error("{} | {} | trackingNo:{}", e.getClass().getSimpleName(), e.getMessage(), trackingNo);
        log.error(LogUtils.getErrorPattern(e), e);
        log.error(Arrays.stream(e.getStackTrace()).filter(line -> line.toString().startsWith("ir.rahgozin")).collect(Collectors.toList()));
        ExceptionsErrorCodeEnum errorCodeEnum = ExceptionsErrorCodeEnum.ERROR_INTERNAL_SERVER_ERROR;
        BluErrorResponse bluErrorResponse = new BluErrorResponse(request.getRequestURI(), INTERNAL_SERVER_ERROR_MSG,
                getConvertedToIntegerErrorCode(errorCodeEnum.getErrorCode()), new Object[]{"trackingNo", String.valueOf(trackingNo)});
        bluErrorResponse.setStatus(errorCodeEnum.getHttpStatus().value());
        return new ResponseEntity<>(bluErrorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<BluErrorResponse> translateNonCoreErrors(FeignException e, String message, HttpServletRequest request) {
        log.warn(LogUtils.getErrorPattern(e), e);
        if (!message.contains("503 Service Temporarily Unavailable")) {
            BluErrorResponse bluErrorResponse;
            try {
                HashMap<String, Object> messageHashMap = mapper.readValue(message, HashMap.class);
                String code = messageHashMap.get("code").toString();
                bluErrorResponse = getFeignError(request, MessageUtil.getErrorMessage(ExternalServicesExceptionEnum.of(code).map(ExternalServicesExceptionEnum::getErrorName).orElse(null)).orElse(messageHashMap.get("message").toString()));
            } catch (JsonProcessingException ex) {
                bluErrorResponse = getDefaultFeignError(request, e);
            }
            return new ResponseEntity<>(bluErrorResponse, HttpStatus.valueOf(e.status()));
        } else {
            BluErrorResponse bluErrorResponse = new BluErrorResponse(request.getRequestURI());
            bluErrorResponse.setMessage(message);
            bluErrorResponse.setStatus(e.status());
            bluErrorResponse.setCode(getConvertedToIntegerErrorCode(ExternalServiceErrorCodeEnums.ERROR_EXTERNAL_SERVICE_UNAVAILABLE.getErrorCode()));
            bluErrorResponse.addInternalErrorName(ExternalServiceErrorCodeEnums.ERROR_EXTERNAL_SERVICE_UNAVAILABLE.getErrorName());
            return new ResponseEntity<>(bluErrorResponse, HttpStatus.valueOf(e.status()));
        }

    }

    private BluErrorResponse getDefaultFeignError(HttpServletRequest request, FeignException e) {
        BluErrorResponse bluErrorResponse = new BluErrorResponse(request.getRequestURI());
        bluErrorResponse.setMessage(INTERNAL_SERVER_ERROR_MSG);
        bluErrorResponse.setStatus(e.status());
        bluErrorResponse.setCode(INTERNAL_SERVER_ERROR_CODE);
        bluErrorResponse.addDetail("originError", e.getMessage());
        return bluErrorResponse;
    }

    private BluErrorResponse getFeignError(HttpServletRequest request, String message) {
        BluErrorResponse bluErrorResponse = new BluErrorResponse(request.getRequestURI());
        bluErrorResponse.setMessage(message);
        bluErrorResponse.setStatus(ERROR_BAD_REQUEST_INPUT.getHttpStatus().value());
        bluErrorResponse.setCode(INTERNAL_SERVER_ERROR_CODE);
        bluErrorResponse.addDetail("originError", "");
        return bluErrorResponse;
    }

    private String getConvertedToIntegerErrorCode(String errorCode) {
        return pattern.matcher(errorCode).replaceAll("");
    }
}
