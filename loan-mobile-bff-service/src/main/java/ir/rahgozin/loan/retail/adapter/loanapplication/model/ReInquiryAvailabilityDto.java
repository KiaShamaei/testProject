package ir.rahgozin.loan.retail.adapter.loanapplication.model;

import lombok.*;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReInquiryAvailabilityDto {
    boolean isAvailable;
    String disabledMessage;
}