package ir.rahgozin.loan.retail.model.enumuration;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum CreditEngineReason {
    // reasons with block status
    BAD_USER("bad_user"),
    IN_PROGRESS_LOAN("in_progress_loan"),
    WHITELIST_LOAN("whitelist_loan"),
    OPEN_LOAN("open_loan"),
    BLACK_LIST("black_list"),

    // reasons with completed status
    VIP("vip"),
    SETTLEMENT_LOAN_BY_GOOD_CUSTOMER("settlement_loan_by_good_customer"),
    STEP_PASS("step_pass"),

    // reasons with in progress status
    TWO_STEP_PASSED_CURRENT_STEP_PASS("2_step_passed_current_step_pass"),
    TWO_STEP_PASSED_CURRENT_STEP_NOT_PASS("2_step_passed_current_step_not_pass"),
    ONE_STEP_PASSED_CURRENT_STEP_PASS("1_step_passed_current_step_pass"),
    ONE_STEP_PASSED_CURRENT_STEP_NOT_PASS("1_step_passed_current_step_not_pass"),
    ZERO_STEP_PASSED_CURRENT_STEP_PASS("0_step_passed_current_step_pass"),
    ZERO_STEP_PASSED_CURRENT_STEP_NOT_PASS("0_step_passed_current_step_not_pass"),

    // this reason is common between complete and waiting status
    PENDING_WHITELIST("pending_whitelist");

    CreditEngineReason(String reason) {
        this.reason = reason;
    }

    private final String reason;

    private static final Map<String, CreditEngineReason> map = new HashMap<>(values().length, 1);

    static {
        for (CreditEngineReason c : values()) map.put(c.reason, c);
    }


    public static CreditEngineReason of(String reason) {
        CreditEngineReason result = map.get(reason);
        if (result == null) {
            throw new IllegalArgumentException("Invalid CreditEngineReason for reason: " + reason);
        }
        return result;
    }
}
