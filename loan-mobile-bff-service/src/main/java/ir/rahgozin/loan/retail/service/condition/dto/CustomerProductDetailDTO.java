package ir.rahgozin.loan.retail.service.condition.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class CustomerProductDetailDTO {
    boolean isGrayList;
    boolean isWhiteList;
    boolean isCreditEngineInquiryRequired;
    boolean cancelLoanDisabled;
    boolean isExternalInquiryFailed;
}
