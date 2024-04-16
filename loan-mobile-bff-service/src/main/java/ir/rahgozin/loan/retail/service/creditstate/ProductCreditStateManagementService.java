package ir.rahgozin.loan.retail.service.creditstate;

import solutions.saman.bluebank.services.GetLoanProductCreditStateRequest;
import solutions.saman.bluebank.services.GetLoanProductCreditStateResponse;

public interface ProductCreditStateManagementService {
    GetLoanProductCreditStateResponse getConditionCreditState(GetLoanProductCreditStateRequest request);
}
