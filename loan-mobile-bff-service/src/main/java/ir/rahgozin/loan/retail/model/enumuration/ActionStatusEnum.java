package ir.rahgozin.loan.retail.model.enumuration;

public enum ActionStatusEnum {
    /** @Big Note: Please pay attention that this Status is going to be used only if related LoanApplication
     * inquiry flow is done, therefore all status are final, so we have just DONE or FAILED **/

    DONE,
    FAILED
}
