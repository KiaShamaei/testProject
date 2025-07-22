package ir.rahgozin.loan.retail.utils.mockhandler;

import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.enumuration.ConfigGroupType;
import ir.rahgozin.loan.retail.repository.bffconfiguration.entity.BFFConfiguration;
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
        bffConfiguration.setKey(BFFConfigurationEnum.DEFAULT_WHITE_LIST_PRODUCT_ACTION_URI);
        bffConfiguration.setValue("blubank://app/navigate?page=loan/condition/sections&product_id={{ product.code }}");
        bffConfiguration.setGroupType(ConfigGroupType.GENERAL);
        bffConfiguration.setGroupKey("GENERAL");
        return bffConfiguration;
    }

    public BFFConfiguration mockGeneralConfig(BFFConfigurationEnum key, String value) {
        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setId(1L);
        bffConfiguration.setKey(key);
        bffConfiguration.setValue(value);
        bffConfiguration.setGroupType(ConfigGroupType.GENERAL);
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
    public BFFConfiguration mockBFFConfigurationForLOAN_GUARANTEE_DETAILS_PAGE_DEEP_LINK() {
        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setId(1L);
        bffConfiguration.setDescription("test");
        bffConfiguration.setKey(BFFConfigurationEnum.LOAN_GUARANTEE_DETAILS_PAGE_DEEP_LINK);
        bffConfiguration.setValue("loan/guarantee/details&guarantee_id={{loanGuaranteeRequest.guaranteeId}}");
        bffConfiguration.setGroupType(ConfigGroupType.GENERAL);
        bffConfiguration.setGroupKey("GENERAL");
        return bffConfiguration;
    }

    public BFFConfiguration mockBFFConfigurationForGUARANTEE_TEMPLATE_PAGE_DEEP_LINK() {
        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setId(1L);
        bffConfiguration.setDescription("test");
        bffConfiguration.setKey(BFFConfigurationEnum.GUARANTEE_TEMPLATE_PAGE_DEEP_LINK);
        bffConfiguration.setValue("loan/guarantee/sections&guarantee_id={{loanGuaranteeRequest.guaranteeId}}");
        bffConfiguration.setGroupType(ConfigGroupType.GENERAL);
        bffConfiguration.setGroupKey("GENERAL");
        return bffConfiguration;
    }

    public BFFConfiguration mockBFFConfigurationForGUARANTOR_REPAYMENT_DETAILS_PAGE_DEEP_LINK() {
        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setId(1L);
        bffConfiguration.setDescription("test");
        bffConfiguration.setKey(BFFConfigurationEnum.GUARANTOR_REPAYMENT_DETAILS_PAGE_DEEP_LINK);
        bffConfiguration.setValue("loan/installment/repayment/details?amp;account_id={{accountNumber}}&amp;repayment_number={{repaymentNumber}}");
        bffConfiguration.setGroupType(ConfigGroupType.GENERAL);
        bffConfiguration.setGroupKey("GENERAL");
        return bffConfiguration;
    }

}
