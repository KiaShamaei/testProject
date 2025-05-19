package ir.rahgozin.loan.retail.service.guarantor;

import solutions.saman.bluebank.services.*;

public interface GuarantorService {
    LoanApplicationAddGuarantorResponse addGuarantor(String requestId, LoanApplicationAddGuarantorRequest request);

    LoanApplicationRegisterGuarantorResponse register(String requestId, LoanApplicationRegisterGuarantorRequest request);

    LoanApplicationDeleteGuarantorResponse deleteGuarantor(String requestId, LoanApplicationDeleteGuarantorRequest request);
}
