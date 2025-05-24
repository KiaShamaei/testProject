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

    ActionStatusEnum samat; //وام معوق
    ActionStatusEnum mortgage;
    ActionStatusEnum relativeMortgage;
    ActionStatusEnum score;//امتیاز اعتباری
    ActionStatusEnum bouncedCheque;// چک برگشتی
    ActionStatusEnum blackList;// بلو بلک لیست
}
