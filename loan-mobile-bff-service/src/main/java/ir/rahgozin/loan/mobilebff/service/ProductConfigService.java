package ir.rahgozin.loan.mobilebff.service;

import ir.rahgozin.loan.loaninterface.config.model.enumuration.LoanLayoutType;
import ir.rahgozin.loan.mobilebff.model.entity.Hint;
import ir.rahgozin.loan.mobilebff.model.entity.ProductConfig;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface ProductConfigService {

    Set<Hint> getProductHints(String code);

    List<ProductConfig> getVisibleInListProductCodes();

    List<ProductConfig> getVisibleBannerProductCodes();

    ProductConfig getByCode(String creditProductCode);
}
