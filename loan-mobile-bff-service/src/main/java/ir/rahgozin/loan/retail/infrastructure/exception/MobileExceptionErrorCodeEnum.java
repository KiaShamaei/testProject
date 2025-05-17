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
    ERROR_REQUESTED_AMOUNT_IS_OUT_OF_PRODUCT_AMOUNT_RANGE(HttpStatus.BAD_REQUEST, "unhandled_error", "010-00015"),
    ERROR_REQUESTED_AMOUNT_RANGE_HAS_NOT_EQUAL_MIN_AND_MAX(HttpStatus.BAD_REQUEST, "unhandled_error", "010-00016"),
    ERROR_ACTION_ID_LIST_IS_EMPTY(HttpStatus.BAD_REQUEST, "unhandled_error", "010-00017"),
    ERROR_REQUESTED_AMOUNT_IS_NOT_EQUAL_TO_SELECTED_ACTION_AMOUNTS(HttpStatus.BAD_REQUEST, "unhandled_error", "010-00018"),
    ERROR_NUMBER_OF_REFERENCE_NUMBERS_EXCEEDS_THE_LIMIT(HttpStatus.BAD_REQUEST, "error.msg.mobile.reference.number.limitation", "010-00019"),
    ERROR_BORROWER_CAN_NOT_BE_GUARANTOR(HttpStatus.BAD_REQUEST, "error.msg.borrower.can.not.be.guarantor", "010-00020"),
    ERROR_IBAN_NOT_FOUND(HttpStatus.BAD_REQUEST, "error.msg.iban.not.found", "010-00021"),
    ERROR_ACCOUNT_IS_NOT_AVAILABLE(HttpStatus.BAD_REQUEST, "borrower.account.is.not.available", "010-00022"),
    ERROR_PAN_NOT_FOUND(HttpStatus.BAD_REQUEST, "error.msg.pan.not.found", "010-00023"),
    ERROR_REQUIRED_GUARANTORS_NOT_INTRODUCED(HttpStatus.BAD_REQUEST, "error.msg.required.guarantors.not.introduced", "010-00024"),
    GUARANTOR_IS_ALREADY_ADDED(HttpStatus.BAD_REQUEST, "error.msg.the.guarantor.is.already.added", "010-00025"),
    ERROR_CONDITION_TEMPLATE_STATE_IS_NOT_SUPPORTED(HttpStatus.INTERNAL_SERVER_ERROR, "error.msg.condition.template.state.is.not.supported", "010-00026"),
    ERROR_USER_STATUS_IS_NOT_VALID_FOR_REQUESTED_OPERATION(HttpStatus.BAD_REQUEST, "error.msg.user.status.is.not.valid.for.requested.operation", "010-00027"),
    IBAN_DOES_NOT_BELONG_TO_BLU(HttpStatus.BAD_REQUEST, "error.msg.iban.does.not.belong.to.blu", "010-00028"),
    PAN_DOES_NOT_BELONG_TO_BLU(HttpStatus.BAD_REQUEST, "error.msg.pan.does.not.belong.to.blu", "010-00029"),
    ERROR_NOT_FOUND_ONE_SPECIFIC_GUARANTEE_TEMPLATE(HttpStatus.INTERNAL_SERVER_ERROR, "error.msg.guarantee.not.found.one.specific.template", "010-00030"),
    ERROR_YOU_CAN_NOT_CANCEL_THE_LOAN_APPLICATION(HttpStatus.UNAUTHORIZED, "error.msg.you.can.not.cancel.the.loan.application", "010-00031"),
    ERROR_REQUIRED_ACCOUNT_NUMBER_IS_NOT_PROVIDED(HttpStatus.BAD_REQUEST, "error.msg.required.account.number.not.provided", "010-00032");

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
