package ir.rahgozin.loan.retail.model.enumuration;

import java.util.Set;

public enum BFFConfigurationEnum {
    LOYALTY_CARD_PRODUCT_CODES(Set.of(ConfigGroupType.GENERAL)),
    LOYALTY_CARD_IMAGE(Set.of(ConfigGroupType.GENERAL)),
    LOYALTY_CARD_TITLE(Set.of(ConfigGroupType.GENERAL)),
    PRODUCT_BANNER_TITLE(Set.of(ConfigGroupType.GENERAL)),
    UPDATE_REQUIRED_ACTION_TITLE(Set.of(ConfigGroupType.GENERAL)),
    PRODUCT_AVAILABLE_CARD_ACTION_TITLE(Set.of(ConfigGroupType.GENERAL)),
    SECONDARY_PRODUCT_AVAILABLE_AND_NOT_AVAILABLE_CARD_TITLE(Set.of(ConfigGroupType.GENERAL)),
    PRODUCT_NOT_AVAILABLE_CARD_ACTION_TITLE(Set.of(ConfigGroupType.GENERAL)),
    LOYALTY_CARD_DEEP_LINK(Set.of(ConfigGroupType.GENERAL)),
    LOYALTY_CARD_MAXIMUM_AMOUNT(Set.of(ConfigGroupType.GENERAL)),
    LOYALTY_CARD_MAXIMUM_INSTALLMENTS(Set.of(ConfigGroupType.GENERAL)),
    LOYALTY_CARD_INTEREST_RATE(Set.of(ConfigGroupType.GENERAL)),
    LOYALTY_CARD_ACTIVATION_STATUS(Set.of(ConfigGroupType.GENERAL)),
    LOYALTY_CARD_ACTION_TITLE(Set.of(ConfigGroupType.GENERAL)),
    SCORING_DESCRIPTION_LINK(Set.of(ConfigGroupType.GENERAL)),
    BOX_INFO_TITLE(Set.of(ConfigGroupType.GENERAL)),
    BOX_INFO_DEEP_LINK(Set.of(ConfigGroupType.GENERAL)),
    BOX_LOGO_PATH(Set.of(ConfigGroupType.GENERAL)),
    APP_MIN_SUPPORTED_VERSION(Set.of(ConfigGroupType.GENERAL)),
    CAN_ACCESS_LOAN_SUMMARY_OVERVIEW_DATA(Set.of(ConfigGroupType.GENERAL)),
    DEFAULT_WHITE_LIST_PRODUCT_ACTION_URI(Set.of(ConfigGroupType.GENERAL)),
    DEFAULT_GRAY_LIST_PRODUCT_ACTION_URI(Set.of(ConfigGroupType.GENERAL)),
    UPDATE_REQUIRED_PRODUCT_ACTION_URI(Set.of(ConfigGroupType.GENERAL)),
    DEFAULT_PRODUCT_PLAN_IDS(Set.of(ConfigGroupType.GENERAL)),
    ACTION_REFERENCES_MAX_NUMBER(Set.of(ConfigGroupType.GENERAL)),
    LOAN_ESTABLISHED_ACTION_URI(Set.of(ConfigGroupType.GENERAL)),
    LOAN_DETAILS_ACTION_URI(Set.of(ConfigGroupType.GENERAL)),
    LOAN_APPLICATION_INQUIRY_REJECTED_DISABLED_MESSAGE(Set.of(ConfigGroupType.GENERAL)),
    DISABLED_REGISTER_GUARANTOR_BUTTON_TOAST(Set.of(ConfigGroupType.GENERAL)),
    NOT_DOWNLOADABLE_CONTRACT_PRODUCT_CODE(Set.of(ConfigGroupType.GENERAL)),
    APP_MIN_VERSION_REQUIRED_FOR_GETTING_ACCOUNT_NUMBER(Set.of(ConfigGroupType.GENERAL)),
    GUARANTEE_TEMPLATE_PAGE_DEEP_LINK(Set.of(ConfigGroupType.GENERAL)),
    LOAN_GUARANTEE_DETAILS_PAGE_DEEP_LINK(Set.of(ConfigGroupType.GENERAL)),
    GUARANTOR_REPAYMENT_DETAILS_PAGE_DEEP_LINK(Set.of(ConfigGroupType.GENERAL));

    private final Set<ConfigGroupType> eligibleGroupTypes;

    BFFConfigurationEnum(Set<ConfigGroupType> eligibleGroupTypes) {
        this.eligibleGroupTypes = eligibleGroupTypes;
    }

    public Set<ConfigGroupType> getEligibleGroupTypes() {
        return eligibleGroupTypes;
    }
}
