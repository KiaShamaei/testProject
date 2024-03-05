package ir.rahgozin.loan.mobilebff.model.command;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SignLoanApplicationCommand {
    String loanApplicationReference;
    String signature;
    String deviceId;
    String requestId;
}
