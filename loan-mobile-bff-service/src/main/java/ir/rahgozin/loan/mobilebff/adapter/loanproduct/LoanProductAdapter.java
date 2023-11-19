package ir.rahgozin.loan.mobilebff.adapter.loanproduct;

import ir.rahgozin.loan.loaninterface.onboarding.dto.ProductStatusDto;
import ir.rahgozin.loan.mobilebff.entity.Product;
import solutions.saman.bluebank.LoanProduct;

import java.util.Optional;

public interface LoanProductAdapter {

    Optional<LoanProduct> adaptLoanProduct(ProductStatusDto productStatusDto, Product product, String appVersion);
}
