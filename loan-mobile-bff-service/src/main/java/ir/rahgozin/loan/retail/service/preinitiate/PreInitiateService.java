package ir.rahgozin.loan.retail.service.preinitiate;


import solutions.saman.bluebank.services.LoanApplicationPreInitiateRequest;
import solutions.saman.bluebank.services.LoanApplicationPreInitiateResponse;

public interface PreInitiateService {
    LoanApplicationPreInitiateResponse preInitiate(LoanApplicationPreInitiateRequest request);
}
