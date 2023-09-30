package ir.rahgozin.loan.mobilebff.service.product.impl;

import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.mobilebff.model.entity.Hint;
import ir.rahgozin.loan.mobilebff.model.entity.Product;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionType;
import ir.rahgozin.loan.mobilebff.repository.ProductRepository;
import ir.rahgozin.loan.mobilebff.service.HintProfileService;
import ir.rahgozin.loan.mobilebff.service.product.ProductService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductServiceImpl implements ProductService {

    final ProductRepository repository;
    final HintProfileService hintProfileService;

    @Override
    public List<Hint> getProductHints(String code) {
        Product product = repository.findByCode(code).orElseThrow(() ->
            new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));
        return hintProfileService.getHints(product.getHintProfileId());
    }

    @Override
    public List<Product> getVisibleInListProductCodes() {
        return repository.findAllByVisibleInLoanListIsTrue();
    }

    @Override
    public List<Product> getVisibleBannerProductCodes() {
        return repository.findAllByVisibleBannerIsTrue();
    }

    @Override
    public Product getByCode(String creditProductCode) {
        return repository.findByCode(creditProductCode).orElseThrow(() ->
            new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));
    }

    @Override
    public List<Product> getAllVisibleProductsByActiveSectionTypes(List<SectionType> sectionTypes) {
        return repository.findAllVisibleProductsByActiveSectionTypes(sectionTypes);
    }

    @Override
    public String getMinSupportedVersion(String code) {
        Product product = repository.findByCode(code).orElseThrow(() ->
            new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));
        return product.getMinSupportedVersion();
    }
}
