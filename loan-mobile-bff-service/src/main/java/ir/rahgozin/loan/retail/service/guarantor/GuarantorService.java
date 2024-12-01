package ir.rahgozin.loan.retail.service.guarantor;

import solutions.saman.bluebank.services.LoanApplicationAddGuarantorRequest;
import solutions.saman.bluebank.services.LoanApplicationAddGuarantorResponse;
import solutions.saman.bluebank.services.LoanApplicationRegisterGuarantorRequest;
import solutions.saman.bluebank.services.LoanApplicationRegisterGuarantorResponse;

public interface GuarantorService {
    LoanApplicationAddGuarantorResponse addGuarantor(String requestId, LoanApplicationAddGuarantorRequest request);

    LoanApplicationRegisterGuarantorResponse register(String requestId, LoanApplicationRegisterGuarantorRequest request);
}
