package ir.rahgozin.loan.mobilebff.adapter.loansummary.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import solutions.saman.bluebank.LoanAlertLevel;
import solutions.saman.presentation.ImageAsset;

import java.util.List;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanSummaryDto {
    LoanAlertLevel alertLevel;
    String alertMessage;
    String subtitle;
    String title;
    List<ImageAsset> productIcons;
}
