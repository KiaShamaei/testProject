package ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy;

public enum CreditStateStrategyName {
    // For product's that depends on credit engine call
    BLOCK, WAITING, IN_PROGRESS, COMPLETED,
    // For product's that don't need to call credit engine
    GRAY_LIST, WHITE_LIST
}
