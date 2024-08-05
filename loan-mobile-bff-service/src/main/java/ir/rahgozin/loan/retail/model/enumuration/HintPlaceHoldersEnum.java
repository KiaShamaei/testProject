package ir.rahgozin.loan.retail.model.enumuration;

public enum HintPlaceHoldersEnum {

    PRODUCT_NAME,
    PRODUCT_MAX_AMOUNT,
    PRODUCT_MAX_INSTALLMENT,
    CREDIT_STATE_CURRENT_STEP_AMOUNT;

    public static HintPlaceHoldersEnum convertToHintProfileEnum(String hintProfileStringEnum) {
        return switch (hintProfileStringEnum) {
            case "PRODUCT_NAME":
                yield PRODUCT_NAME;
            case "PRODUCT_MAX_AMOUNT":
                yield PRODUCT_MAX_AMOUNT;
            case "PRODUCT_MAX_INSTALLMENT":
                yield PRODUCT_MAX_INSTALLMENT;
            case "CREDIT_STATE_CURRENT_STEP_AMOUNT":
                yield CREDIT_STATE_CURRENT_STEP_AMOUNT;
            default:
                throw new IllegalArgumentException("invalid hint profile status " + hintProfileStringEnum);
        };
    }

}
