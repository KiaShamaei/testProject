package ir.rahgozin.loan.mobilebff.adapter.loanproduct.template;

import ir.rahgozin.loan.mobilebff.infrastructure.utils.messagetemplate.MessageTemplateDto;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanProductTemplate implements MessageTemplateDto {
    String type;
    String status;
    String key;

    @Override
    public String message() {
        return type.toLowerCase().concat(".").concat(status).concat(".").concat(key);
    }

    @Override
    public String prefix() {
        return "loan.product.homepage.";
    }
}
