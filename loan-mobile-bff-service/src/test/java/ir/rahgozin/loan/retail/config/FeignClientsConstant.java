package ir.rahgozin.loan.retail.config;

public class FeignClientsConstant {

    //    CREDIT ENGINE
    public static final String CREDIT_ENGINE_GET_CUSTOMER_ACTIONS = "/credit-engine-api/blu/loan/actions.*";
    public static final String CREDIT_ENGINE_GET_CREDIT_STATUS = "/credit-engine-api/blu/ResponseCreditEngine.*";

    //    LOAN
    public static final String LOAN_GET_PRODUCT_STATUS = "/api/v1/products/{cif}/status.*";
    public static final String LOAN_GET_VALIDATE_PRODUCT = "/api/v1/products/{productCode}/validate.*";
    public static final String LOAN_POST_BULK_DECISION = "/api/v1/products/bulk-decision";
    public static final String LOAN_GET_LOAN_APPLICATION = "/api/v1/loan-applications/{loanApplicationReference}.*";
    public static final String LOAN_GET_INQUIRY_COOL_DOWN_CONFIG = "/api/v1/configurations/inquiry-cool-down";

}



