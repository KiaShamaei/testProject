package ir.rahgozin.loan.mobilebff.service.creditstate;

import solutions.saman.bluebank.services.GetLoanProductCreditStateRequest;
import solutions.saman.bluebank.services.GetLoanProductCreditStateResponse;

public interface ProductCreditStateManagementService {
    GetLoanProductCreditStateResponse getConditionCreditState(GetLoanProductCreditStateRequest request);
}
