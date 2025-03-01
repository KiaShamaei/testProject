package ir.rahgozin.loan.retail.model.dto;

import ir.rahgozin.loan.retail.model.enumuration.ActionStatusEnum;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@ToString
public class DetailedInquiryStatus {

    ActionStatusEnum samat;
    ActionStatusEnum mortgage;
    ActionStatusEnum relativeMortgage;
    ActionStatusEnum score;
    ActionStatusEnum bouncedCheque;
    ActionStatusEnum blackList;
}
