package ir.rahgozin.loan.mobilebff.model.command;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PUBLIC)
public class CreateContractDraftCommand {
    String loanApplicationRef;
    String deviceId;
}
