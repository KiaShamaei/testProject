package ir.rahgozin.loan.retail.infrastructure.exception;

import ir.rahgozin.loan.common.exception.ErrorCodeEnumInterface;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.Arrays;
import java.util.Optional;

@Getter
public enum ExternalServicesExceptionEnum implements ErrorCodeEnumInterface {

    BUDGET_CAPACITY_AMOUNT_HAS_BEEN_FINISHED(HttpStatus.INTERNAL_SERVER_ERROR, "budget.capacity.amount.has.been.finished", "13000011"),
    BUDGET_CAPACITY_COUNT_HAS_BEEN_FINISHED(HttpStatus.INTERNAL_SERVER_ERROR, "budget.capacity.count.has.been.finished", "13000021"),
    GUARANTOR_ACCOUNT_IS_NOT_AVAILABLE(HttpStatus.BAD_REQUEST, "borrower.account.is.not.available", "001-00018"),
    GUARANTOR_IS_ALREADY_ADDED(HttpStatus.BAD_REQUEST, "error.msg.the.guarantor.is.already.added", "001-00021");

    private HttpStatus httpStatus;
    private String errorName;
    private String errorCode;

    ExternalServicesExceptionEnum(HttpStatus httpStatus, String errorName, String errorCode) {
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

    public static Optional<ExternalServicesExceptionEnum> of(String errorCode) throws IllegalArgumentException {
        return Arrays.stream(ExternalServicesExceptionEnum.values()).filter(v ->
                v.getErrorCode().equals(errorCode)).findFirst();
    }
}
