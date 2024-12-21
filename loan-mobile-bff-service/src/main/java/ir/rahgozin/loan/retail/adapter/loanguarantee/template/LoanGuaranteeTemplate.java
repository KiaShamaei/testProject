package ir.rahgozin.loan.retail.adapter.loanguarantee.template;

import ir.rahgozin.loan.retail.infrastructure.utils.messagetemplate.MessageTemplateDto;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanGuaranteeTemplate implements MessageTemplateDto {
    Page page;
    GuarantorDTO.GuarantorStatus status;

    @Override
    public String message() {
        return page.name().concat(".").concat(status.name()).toLowerCase();
    }

    @Override
    public String prefix() {
        return "loan.guarantee.";
    }

    public enum Page {
        HOMEPAGE
    }
}
