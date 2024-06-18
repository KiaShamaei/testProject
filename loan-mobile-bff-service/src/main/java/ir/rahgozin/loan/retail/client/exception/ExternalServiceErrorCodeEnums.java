package ir.rahgozin.loan.retail.client.exception;

import ir.rahgozin.loan.common.exception.ErrorCodeEnumInterface;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ExternalServiceErrorCodeEnums implements ErrorCodeEnumInterface {
    /* BASE: 10
     * CORE: 1010
     * ACCOUNT: 1020
     * PARTY: 1030
     * DIRECT DEBIT: 1040
     * SETTLEMENT: 1050
     * COLLATERAL: 1060
     * IAM: 1070
     * TIPO 1080
     * TOOLS:
     *    MINIO: 90
     *    KAFKA: 91
     *
     *
     * */
    ACCOUNT_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "error.msg.error.in.account", "200000"),
    ACCOUNT_ACTIVE_ACCOUNT_NOT_FOUND_FOR_CUSTOMER(HttpStatus.NOT_FOUND, "error.msg.external.service.client.active.account.not.found", "200001"),
    ACCOUNT_ERROR_PROBLEM_IN_GETTING_ACCOUNT_BALANCE(HttpStatus.NOT_FOUND, "error.msg.client.problem.in.getting.account.balance.from.account.service", "200002"),
    ACCOUNT_ACCOUNT_INVALID(HttpStatus.UNPROCESSABLE_ENTITY, "error.msg.error.in.account.account.invalid", "200003"),
    ACCOUNT_ACCOUNT_CLOSED(HttpStatus.UNPROCESSABLE_ENTITY, "error.msg.error.in.account.account.closed", "200004"),
    ACCOUNT_INSUFFICIENT_BALANCE(HttpStatus.UNPROCESSABLE_ENTITY, "error.msg.error.in.account.insufficient.balance", "200005"),
    ACCOUNT_INQUIRY_NOT_FOUND(HttpStatus.UNPROCESSABLE_ENTITY, "error.msg.error.in.account.inquiry.not.found", "200006"),
    ACCOUNT_NATIONAL_CODE_NOT_FOUND(HttpStatus.BAD_REQUEST, "error.msg.error.in.account.national.code.not.found", "200007"),
    ACCOUNT_ACCOUNT_INACTIVE(HttpStatus.UNPROCESSABLE_ENTITY, "error.msg.error.in.account.account.inactive", "200008"),
    /*IAM*/
    ERROR_IN_GETTING_TOKEN_FROM_IAM(HttpStatus.NOT_ACCEPTABLE, "error.msg.error.in.getting.token.from.iam", "700000"),
    /* EXTERNAL TOOLS */
    ERROR_FILE_NOT_FOUND_IN_MINIO(HttpStatus.NOT_FOUND, "error.msg.file.not.found.in.minio", "900000"),
    ERROR_LOAN_APPLICATION_NOT_IN_MINIO(HttpStatus.NOT_FOUND, "error.msg.loan.application.not.in.minio", "900001"),
    ERROR_SEND_KAFKA(HttpStatus.INTERNAL_SERVER_ERROR, "error.msg.kafka.error", "910001"),
    /**/
    ERROR_EXTERNAL_SERVICE_UNAVAILABLE(HttpStatus.NOT_FOUND, "error.msg.external.service.unavailable", "000000"),
    ERROR_TIME_OUT_IN_EXTERNAL_SERVICE_CALL(HttpStatus.INTERNAL_SERVER_ERROR, "error.msg.timeout.in.external.server.call", "000001"),
    /**/
    ERROR_GET_TP_OAUTH(HttpStatus.INTERNAL_SERVER_ERROR, "error.msg.get.tp.oauth", "000002"),
    ERROR_PAYABLE_INSTALLMENTS_DATE_NOT_VALID(HttpStatus.BAD_REQUEST, "error.msg.payable.installment.date.not.valid", "000003"),
    ERROR_LOAN_APPLICATION_HAS_NOT_REMINDED_CREDIT(HttpStatus.BAD_REQUEST, "error.msg.loan.application.has.not.remained.credit", "000004")
    ;

    private HttpStatus httpStatus;
    private String errorName;
    private String errorCode;
    private final String baseErrorCode = "10";

    ExternalServiceErrorCodeEnums(HttpStatus httpStatus, String errorName, String errorCode) {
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
        return baseErrorCode + errorCode;
    }
}
