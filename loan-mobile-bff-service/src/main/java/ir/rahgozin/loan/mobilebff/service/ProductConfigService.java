package ir.rahgozin.loan.mobilebff.service;

import ir.rahgozin.loan.mobilebff.model.entity.Hint;
import ir.rahgozin.loan.mobilebff.model.entity.ProductConfig;

import java.util.List;

public interface ProductConfigService {

    List<Hint> getProductHints(String code);

    List<ProductConfig> getVisibleInListProductCodes();

    List<ProductConfig> getVisibleBannerProductCodes();

    ProductConfig getByCode(String creditProductCode);
}
