package ir.rahgozin.loan.mobilebff.mapper.loanproduct;

import ir.rahgozin.loan.loaninterface.onboarding.dto.ProductStatusDto;
import ir.rahgozin.loan.mobilebff.model.entity.Product;
import solutions.saman.bluebank.LoanProduct;

import java.util.Optional;

public interface LoanProductBuilder {

    Optional<LoanProduct> buildLoanProduct(ProductStatusDto productStatusDto, Product product, String appVersion);
}
