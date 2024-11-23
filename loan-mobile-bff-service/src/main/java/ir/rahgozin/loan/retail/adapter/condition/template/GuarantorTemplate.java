package ir.rahgozin.loan.retail.adapter.condition.template;

import ir.rahgozin.loan.retail.infrastructure.utils.messagetemplate.MessageTemplateDto;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GuarantorTemplate implements MessageTemplateDto {
    int index;

    @Override
    public String message() {
        return String.valueOf(index);
    }

    @Override
    public String prefix() {
        return "guarantors.index.persian.word.";
    }
}
