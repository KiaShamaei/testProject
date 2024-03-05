package ir.rahgozin.loan.mobilebff.model.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PUBLIC)
public class DraftContractDto {
    String downloadLink;
    String hash;
}
