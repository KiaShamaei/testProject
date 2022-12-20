package ir.rahgozin.loan.mobilebff.service;

import solutions.saman.bluebank.services.*;

public interface SelfFacadeService {
    LoanListAllResponse getCustomerLoans(LoanListAllRequest request);
    LoanListProductsResponse getCustomerProducts(LoanListProductsRequest request);

    LoanCancelApplicationResponse cancelLoanApplication(String requestId, LoanCancelApplicationRequest request);

    LoanInitiateApplicationResponse getLoanScheduleDataList(LoanInitiateApplicationRequest request);

    LoanInquiryApplicationResponse reInquiryLoanApplication(String requestId, LoanInquiryApplicationRequest request);

    LoanListInstallmentsResponse getListInstallments(LoanListInstallmentsRequest request);

    LoanRegisterApplicationResponse registerLoanApplication(String requestId, LoanRegisterApplicationRequest request);

    LoanSignContractResponse signContract(String requestId, LoanSignContractRequest request);

    ContractGetTermsResponse getContractTerms(String requestId, ContractGetTermsRequest request);

    LoanGetSignatureDataResponse getPdfContractHash(String requestId, LoanGetSignatureDataRequest request);
}
