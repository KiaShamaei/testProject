package ir.rahgozin.loan.mobilebff.service.creditstate.dto;

import ir.rahgozin.loan.mobilebff.infrastructure.utils.messagetemplate.MessageTemplateDto;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CreditMessageTemplateDto implements MessageTemplateDto {
    private String status;
    private String reason;
    private String key;

    @Override
    public String message() {
        return status.toLowerCase().concat(".").concat(reason).toLowerCase().concat(".").concat(key);
    }

    @Override
    public String prefix() {
        return "condition.credit.state.";
    }
}
