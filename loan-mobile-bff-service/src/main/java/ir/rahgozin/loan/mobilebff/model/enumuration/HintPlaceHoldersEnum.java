package ir.rahgozin.loan.mobilebff.model.enumuration;

public enum HintPlaceHoldersEnum {

    PRODUCT_NAME,
    PRODUCT_MAX_AMOUNT,
    PRODUCT_MAX_INSTALLMENT,
    SETTLEMENT_FULLY_GRANT_MONTH;

    public static HintPlaceHoldersEnum convertToHintProfileEnum(String hintProfileStringEnum) {
        return switch (hintProfileStringEnum) {
            case "PRODUCT_NAME":
                yield PRODUCT_NAME;
            case "PRODUCT_MAX_AMOUNT":
                yield PRODUCT_MAX_AMOUNT;
            case "PRODUCT_MAX_INSTALLMENT":
                yield PRODUCT_MAX_INSTALLMENT;
            case "SETTLEMENT_FULLY_GRANT_MONTH":
                yield SETTLEMENT_FULLY_GRANT_MONTH;
            default:
                throw new IllegalStateException("Unexpected value: " + hintProfileStringEnum);
        };
    }

}
