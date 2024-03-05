package ir.rahgozin.loan.mobilebff.client.creditengine.model;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class LoanProductCreditStateDto {
    String key;
    String value;
    Status status;

    public enum Status {
        PASSED, INPROGRESS, FAILED, PENDING
    }
}
