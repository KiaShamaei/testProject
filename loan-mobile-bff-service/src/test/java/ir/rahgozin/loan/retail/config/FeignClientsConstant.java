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
    public static final String LOAN_GET_IN_PROGRESS_LOAN_APPLICATION = "/api/v1/loan-applications?q=inProgress&cif={cif}";
    public static final String LOAN_POST_CONFIG_IS_DIGITAL_SIGN_REQUIRED = "/api/v1/configurations/is-digital-signature-required.*";
    public static final String LOAN_GET_LOAN_SUMMARIES = "/api/v1/loan-summaries.*";
    public static final String LOAN_GET_LOAN_GUARANTEE_REQUESTS = "/api/v1/guarantors/loan-applications";
    public static final String LOAN_GET_LOAN_GUARANTEE = "/api/v1/guarantors/guarantees.*";
    public static final String LOAN_POST_ACCEPT_LOAN_GUARANTEE = "/api/v1/guarantors/guarantees/{guaranteeId}/accept";
    public static final String LOAN_POST_REJECT_LOAN_GUARANTEE = "/api/v1/guarantors/guarantees/{guaranteeId}/reject";
    public static final String LOAN_DELETE_LOAN_GUARANTOR = "/api/v1/loan-applications/{loanApplicationReference}/guarantors/{guarantorCif}";
    public static final String LOAN_GUARANTEE_DETAILS = "/api/v1/guarantors/guarantees/{guaranteeId}/details";
    public static final String LOAN_GUARANTEE_DETAILS_WITH_SETTLED_DATE = "/api/v1/loans/{loanApplicationReference}/detail";
    public static final String LOAN_INSTALLMENT_REPAYMENT_DETAIL = "/api/v1/loans/{loanAccountNumber}/installments/{installmentNumber}/repayment/detail";

    //    ACCOUNT
    public static final String ACCOUNT_POST_CUSTOMER_INQUIRY = "/account/api/v3/customers/inquiry";

    //    PARTY
    public static final String PARTY_GET_CLIENT_INFO = "/party/api/v1/clients/clientnumber.*";

}



