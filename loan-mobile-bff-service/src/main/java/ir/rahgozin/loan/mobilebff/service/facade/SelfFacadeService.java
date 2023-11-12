package ir.rahgozin.loan.mobilebff.service.facade;

import solutions.saman.bluebank.services.*;

public interface SelfFacadeService {
    LoanListAllResponse getCustomerLoans(LoanListAllRequest request);

    LoanListAllResponse getCustomerLoans();

    LoanListAllResponse getCustomerLoanByLoanAccountNumber(String loanAccountNumber);

    LoanListAllResponse getCustomerLoanByLoanApplicationReference(String loanApplicationReference);

    LoanListProductsResponse getCustomerProducts(LoanListProductsRequest request);

    LoanCancelApplicationResponse cancelLoanApplication(String requestId, LoanCancelApplicationRequest request);

    LoanInitiateApplicationResponse getWhatIfDataList(LoanInitiateApplicationRequest request);

    LoanInquiryApplicationResponse reInquiryLoanApplication(String requestId, LoanInquiryApplicationRequest request);

    LoanListInstallmentsResponse getListInstallments(LoanListInstallmentsRequest request);

    LoanRegisterApplicationResponse registerLoanApplication(String requestId, LoanRegisterApplicationRequest request);

    LoanSignContractResponse signContract(String requestId, LoanSignContractRequest request);

    ContractGetTermsResponse getContractTerms(String requestId, ContractGetTermsRequest request);

    LoanGetSignatureDataResponse getPdfContractHash(String requestId, LoanGetSignatureDataRequest request);

    GetSectionsResponse mockSectionList();
}
