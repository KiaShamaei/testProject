package ir.rahgozin.loan.mobilebff.model.command;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GetHierarchicalConfigCommand {
    String loanApplicationReference;
    String creditProductCode;
    String thirdParty;
    String productCode;

    public static GetHierarchicalConfigCommand ofProduct(String productCode) {
        GetHierarchicalConfigCommand command = new GetHierarchicalConfigCommand();
        command.setCreditProductCode(productCode);
        return command;
    }
}
