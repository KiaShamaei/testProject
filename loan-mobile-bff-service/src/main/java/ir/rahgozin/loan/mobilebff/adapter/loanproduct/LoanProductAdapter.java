package ir.rahgozin.loan.mobilebff.adapter.loanproduct;

import ir.rahgozin.loan.loaninterface.onboarding.dto.ProductStatusDto;
import ir.rahgozin.loan.mobilebff.repository.product.entity.Product;
import solutions.saman.bluebank.LoanProduct;

public interface LoanProductAdapter {

    LoanProduct adaptGrayListLoanProduct(ProductStatusDto productStatusDto, Product product);

    LoanProduct adaptWhiteListLoanProduct(ProductStatusDto productStatusDto, Product product);

    LoanProduct adaptUpdateRequiredLoanProduct(ProductStatusDto productStatusDto, Product product);
}
