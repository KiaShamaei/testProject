package ir.rahgozin.loan.retail.infrastructure.exception;

import ir.rahgozin.loan.common.exception.ErrorCodeEnumInterface;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum MobileExceptionErrorCodeEnum implements ErrorCodeEnumInterface {
    ERROR_APP_VERSION_IS_NOT_SUPPORTED(HttpStatus.INTERNAL_SERVER_ERROR, "error.msg.mobile.invalid.app.version", "010-00007"),
    ERROR_CLASS_TYPE_NOT_MATCH(HttpStatus.INTERNAL_SERVER_ERROR, "unhandled_error", "010-00008"),
    ERROR_PLAN_INVALID_PRODUCT_PARAM(HttpStatus.INTERNAL_SERVER_ERROR, "error.msg.mobile.invalid.product.plan.param", "010-00009"),
    ERROR_IN_WHATIF_CONFIG(HttpStatus.INTERNAL_SERVER_ERROR, "error.msg.loan.error.in.config.the.number.of.modes.is.too.much", "010-00010"),
    ERROR_CREDIT_ENGINE_RESPONSE_NOT_FOUND(HttpStatus.INTERNAL_SERVER_ERROR, "error.msg.credit.engine.response.not.found", "010-00011"),
    ERROR_CREDIT_ENGINE_RESPONSE_BAD_DATA(HttpStatus.INTERNAL_SERVER_ERROR, "error.msg.credit.engine.response.bad.data", "010-00012"),
    ERROR_PRE_INITIATE_IS_NOT_SUPPORTED(HttpStatus.INTERNAL_SERVER_ERROR, "error.msg.mobile.preinitiate.not.supported.by.product", "010-00013"),
    ERROR_PRODUCT_IS_NOT_AVAILABLE_FOR_USER(HttpStatus.INTERNAL_SERVER_ERROR, "unhandled_error", "010-00014"),
    ERROR_REQUESTED_AMOUNT_IS_OUT_OF_PRODUCT_AMOUNT_RANGE(HttpStatus.INTERNAL_SERVER_ERROR, "error.msg.mobile.requested.amount.is.out.of.product.amount.range", "010-00015"),
    ERROR_REQUESTED_AMOUNT_RANGE_HAS_NOT_EQUAL_MIN_AND_MAX(HttpStatus.INTERNAL_SERVER_ERROR, "error.msg.mobile.requested.amount.range.has.not.equal.min.and.max", "010-00016");

    private HttpStatus httpStatus;
    private String errorName;
    private String errorCode;

    MobileExceptionErrorCodeEnum(HttpStatus httpStatus, String errorName, String errorCode) {
        this.httpStatus = httpStatus;
        this.errorName = errorName;
        this.errorCode = errorCode;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    @Override
    public String getErrorName() {
        return errorName;
    }

    @Override
    public String getErrorCode() {
        return errorCode;
    }
}
