package ir.rahgozin.loan.mobilebff.model.enumuration;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorMessageKey {
    UNHANDLED_ERROR("unhandled_error"),
    LOAN_APPLICATION_HAS_NOT_REMINDED_CREDIT("error.msg.loan.application.has.not.remained.credit"),
    ;
    final String key;
}
