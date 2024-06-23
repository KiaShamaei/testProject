package ir.rahgozin.loan.retail.model.enumuration;

import lombok.Getter;

public enum BannerColorEnum {
    BLUE("blue"),

    RED("red");

    @Getter
    private final String bannerColor;

    BannerColorEnum(String bannerColor) {
        this.bannerColor = bannerColor;
    }


}
