package ir.rahgozin.loan.mobilebff.service.creditstate.dto;

import ir.rahgozin.loan.mobilebff.model.enumuration.MessageKey;
import ir.rahgozin.loan.mobilebff.utils.messagetemplate.MessageTemplateDto;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CreditMessageTemplateDto implements MessageTemplateDto {
    private String status;
    private String reason;
    private MessageKey key;

    @Override
    public String message() {
        return status.toLowerCase().concat(".").concat(reason).toLowerCase().concat(".").concat(key.getKey());
    }

    @Override
    public String prefix() {
        return "condition.credit.state.";
    }
}
