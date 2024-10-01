package ir.rahgozin.loan.retail.service.creditstate.dto;

import ir.rahgozin.loan.retail.infrastructure.utils.messagetemplate.MessageTemplateDto;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BadgeMessageTemplateDto implements MessageTemplateDto {
    private String key;

    @Override
    public String message() {
        return key.toLowerCase();
    }

    @Override
    public String prefix() {
        return "condition.credit.state.badge";
    }
}
