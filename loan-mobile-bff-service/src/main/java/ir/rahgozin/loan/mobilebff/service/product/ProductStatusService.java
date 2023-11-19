package ir.rahgozin.loan.mobilebff.service.product;

import ir.rahgozin.loan.loaninterface.onboarding.dto.ProductStatusDto;

public interface ProductStatusService {

    boolean isWhiteList(ProductStatusDto productStatusDto);
}
