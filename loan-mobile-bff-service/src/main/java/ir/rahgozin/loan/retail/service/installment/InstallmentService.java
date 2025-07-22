package ir.rahgozin.loan.retail.service.installment;

import solutions.saman.bluebank.services.LoanInstallmentRepaymentDetailsRequest;
import solutions.saman.bluebank.services.LoanInstallmentRepaymentDetailsResponse;

public interface InstallmentService {

    LoanInstallmentRepaymentDetailsResponse getInstallmentRepaymentDetail(String requestId, LoanInstallmentRepaymentDetailsRequest request);

}
