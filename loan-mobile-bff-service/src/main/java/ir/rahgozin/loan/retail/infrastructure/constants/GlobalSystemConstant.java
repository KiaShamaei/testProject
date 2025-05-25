package ir.rahgozin.loan.retail.infrastructure.constants;

import java.util.regex.Pattern;

public class GlobalSystemConstant {
    public static final String BASE_ACTION_URI = "blubank://app/navigate?page=";
    public static final Pattern BLU_IBAN = Pattern.compile("^(IR)(\\d{2})(056)\\d(6118\\d{14})$");
    public static final Pattern BLU_PAN = Pattern.compile("^621986(\\d{1}[89])(\\d{7})(\\d{1})$");
    public static final String ACCOUNT_ATTRIBUTE_KEY = "ACCOUNT_ATTRIBUTE_KEY";
}
