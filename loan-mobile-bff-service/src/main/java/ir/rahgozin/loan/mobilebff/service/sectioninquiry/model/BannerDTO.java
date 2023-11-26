package ir.rahgozin.loan.mobilebff.service.sectioninquiry.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BannerDTO {
    String title;
    String deepLink;
    BackgroundType backgroundType;
    String backgroundValue;
    String iconPath;

    public enum BackgroundType {
        GRADIENT,
        IMAGE
    }
}
