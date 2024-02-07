package ir.rahgozin.loan.mobilebff.utils;

import ir.rahgozin.loan.mobilebff.entity.BFFConfiguration;
import ir.rahgozin.loan.mobilebff.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.ConfigGroupType;
import org.springframework.context.annotation.Profile;

@Profile("test")
public class BFFConfigurationMockHandler {
    public BFFConfiguration mockBFFConfiguration() {
        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setId(1L);
        bffConfiguration.setKey(BFFConfigurationEnum.UPDATE_REQUIRED_PRODUCT_ACTION_URI);
        bffConfiguration.setValue("blubank://app/navigate?page=settings/update");
        bffConfiguration.setGroupType(ConfigGroupType.GENERAL);
        bffConfiguration.setGroupKey("GENERAL");
        return bffConfiguration;
    }
}
