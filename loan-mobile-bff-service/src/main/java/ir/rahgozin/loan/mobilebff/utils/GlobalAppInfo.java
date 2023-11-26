package ir.rahgozin.loan.mobilebff.utils;

import ir.rahgozin.loan.mobilebff.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.mobilebff.service.configuration.BFFConfigurationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GlobalAppInfo {
    final BFFConfigurationService bffConfigurationService;
    String productCardBaseImagePath;

    @PostConstruct
    public void init() {
        productCardBaseImagePath = bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.PRODUCT_CARD_IMAGE_PATH).getStringValue();
    }

    public String getProductCardBaseImagePath() {
        return productCardBaseImagePath;
    }
}
