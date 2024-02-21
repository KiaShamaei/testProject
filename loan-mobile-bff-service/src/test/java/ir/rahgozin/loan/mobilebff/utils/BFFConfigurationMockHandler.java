package ir.rahgozin.loan.mobilebff.utils;

import ir.rahgozin.loan.mobilebff.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.ConfigGroupType;
import ir.rahgozin.loan.mobilebff.repository.bffconfiguration.entity.BFFConfiguration;
import org.springframework.context.annotation.Profile;

@Profile("test")
public class BFFConfigurationMockHandler {
    public BFFConfiguration mockBFFConfigurationForUPDATE_REQUIRED_PRODUCT_ACTION_URI() {
        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setId(1L);
        bffConfiguration.setKey(BFFConfigurationEnum.UPDATE_REQUIRED_PRODUCT_ACTION_URI);
        bffConfiguration.setValue("blubank://app/navigate?page=settings/update");
        bffConfiguration.setGroupType(ConfigGroupType.GENERAL);
        bffConfiguration.setGroupKey("GENERAL");
        return bffConfiguration;
    }

    public BFFConfiguration mockBFFConfigurationForDEFAULT_PRODUCT_ACTION_URI() {
        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setId(1L);
        bffConfiguration.setKey(BFFConfigurationEnum.DEFAULT_PRODUCT_ACTION_URI);
        bffConfiguration.setValue("blubank://app/navigate?page=loan/condition/sections&product_id={{ product.code }}");
        bffConfiguration.setGroupType(ConfigGroupType.GENERAL);
        bffConfiguration.setGroupKey("GENERAL");
        return bffConfiguration;
    }

    public BFFConfiguration mockScoringDescriptionLink() {
        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setId(1L);
        bffConfiguration.setKey(BFFConfigurationEnum.SCORING_DESCRIPTION_LINK);
        bffConfiguration.setValue("https://blubank.sb24.ir/");
        bffConfiguration.setGroupType(ConfigGroupType.GENERAL);
        return bffConfiguration;
    }
}
