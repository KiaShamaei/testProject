package ir.rahgozin.loan.retail.service.whatif;

import solutions.saman.bluebank.services.LoanInitiateApplicationRequest;
import solutions.saman.bluebank.services.LoanInitiateApplicationResponse;

public interface WhatIfService {
    LoanInitiateApplicationResponse whatIf(LoanInitiateApplicationRequest request);
}
