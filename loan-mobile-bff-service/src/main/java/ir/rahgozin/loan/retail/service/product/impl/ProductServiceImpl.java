package ir.rahgozin.loan.retail.service.product.impl;

import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.infrastructure.config.cacheconfig.ProductCacheConfig;
import ir.rahgozin.loan.retail.model.enumuration.SectionType;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.repository.product.ProductRepository;
import ir.rahgozin.loan.retail.repository.product.ProductTermRepository;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.repository.product.entity.ProductTerm;
import ir.rahgozin.loan.retail.service.hint.HintProfileService;
import ir.rahgozin.loan.retail.service.product.ProductService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
//TODO:Refactor this service in order to fetch only products
public class ProductServiceImpl implements ProductService {

    final ProductRepository repository;
    final HintProfileService hintProfileService;
    final ProductTermRepository productTermRepository;

    @Deprecated
    @Override
    public List<Hint> getProductHints(String code) {
        Product product = repository.findByCode(code).orElseThrow(() ->
            new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));
        return hintProfileService.getHints(product.getHintProfileId());
    }

    @Override
    public List<Hint> getProductHintsByPages(String code, List<Hint.Page> pages) {
        Product product = repository.findByCode(code).orElseThrow(() ->
                new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));
        return hintProfileService.getHintsByPages(product.getHintProfileId(), pages);
    }

    @Override
    public List<Hint> getProductHintsByHintProfileIdAndPages(Long hintProfileId, List<Hint.Page> pages) {
        return hintProfileService.getHintsByPages(hintProfileId, pages);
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
    @Cacheable(value = ProductCacheConfig.PRODUCT_WITH_TEMPLATES, key = "{#creditProductCode}")
    public Product getByCode(String creditProductCode) {
        return repository.findByCode(creditProductCode).orElseThrow(() ->
            new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));
    }

    @Override
    @Cacheable(value = ProductCacheConfig.PRODUCT_LISTS, key = "#root.methodName")
    public List<Product> getAllVisibleProductsByActiveSectionTypes(List<SectionType> sectionTypes) {
        return repository.findAllVisibleProductsByActiveSectionTypes(sectionTypes);
    }

    @Override
    public String getMinSupportedVersion(String code) {
        Product product = repository.findByCode(code).orElseThrow(() ->
            new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));
        return product.getMinSupportedVersion();
    }

    @Override
    public Optional<ProductTerm> getByProduct(Product product) {
        return productTermRepository.findByProduct(product);
    }
}
