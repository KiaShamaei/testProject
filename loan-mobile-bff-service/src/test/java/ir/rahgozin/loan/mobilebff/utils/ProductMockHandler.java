package ir.rahgozin.loan.mobilebff.utils;

import ir.rahgozin.loan.loaninterface.onboarding.dto.ProductStatusDto;
import ir.rahgozin.loan.loaninterface.onboarding.enumeration.ProductAvailabilityStatus;
import ir.rahgozin.loan.mobilebff.entity.Product;
import ir.rahgozin.loan.mobilebff.entity.ProductProperty;
import ir.rahgozin.loan.mobilebff.entity.Section;
import ir.rahgozin.loan.mobilebff.entity.SectionItem;
import ir.rahgozin.loan.mobilebff.model.enumuration.GrayListCheckingType;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionType;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Profile("test")
public class ProductMockHandler {
    public Product mockProduct(SectionType sectionType) {
        Section section = new Section();
        section.setType(sectionType);
        SectionItem sectionItem = new SectionItem();
        sectionItem.setSection(section);
        Product product = new Product();
        product.setProperties(mockProductProperty());
        product.setSectionItem(sectionItem);
        product.setActionUri("www.test.com");
        return product;
    }

    public Product mockProduct(SectionType sectionType, GrayListCheckingType grayListCheckingType) {
        Section section = new Section();
        section.setType(sectionType);
        SectionItem sectionItem = new SectionItem();
        sectionItem.setSection(section);
        Product product = new Product();
        product.setCode("123");
        product.setProperties(mockProductProperty());
        product.setSectionItem(sectionItem);
        product.setActionUri("www.test.com");
        product.setGrayListCheckingType(grayListCheckingType);
        return product;
    }

    public List<ProductProperty> mockProductProperty() {
        ProductProperty productProperty = new ProductProperty();
        productProperty.setId(1L);
        productProperty.setName("property");
        productProperty.setValue("property value");
        productProperty.setValueType(ProductProperty.ValueType.FIXED);
        productProperty.setStyleType(ProductProperty.StyleType.PROMINENT);
        List<ProductProperty> productPropertyList = new ArrayList<>();
        productPropertyList.add(productProperty);
        return productPropertyList;
    }

    public ProductStatusDto mockProductStatusDto() {
        ProductStatusDto productStatusDto = new ProductStatusDto();
        productStatusDto.setCode("5");
        productStatusDto.setName("test");
        productStatusDto.setInterestRate(BigDecimal.valueOf(12.5));
        productStatusDto.setMaxAmount(BigDecimal.valueOf(1_000_000));
        productStatusDto.setMaxProductAmount(BigDecimal.valueOf(1_000_000));
        productStatusDto.setMaxInstallmentCount(12);
        return productStatusDto;
    }

    public ProductStatusDto mockProductStatusDto(ProductAvailabilityStatus status, BigDecimal maxAmount, boolean isAssigned) {
        ProductStatusDto productStatusDto = new ProductStatusDto();
        productStatusDto.setCode("5");
        productStatusDto.setInterestRate(BigDecimal.valueOf(12.5));
        productStatusDto.setMaxAmount(maxAmount);
        productStatusDto.setMaxProductAmount(BigDecimal.valueOf(1_000_000));
        productStatusDto.setMaxInstallmentCount(12);
        productStatusDto.setIsAssigned(isAssigned);
        productStatusDto.setProductStatus(status);
        return productStatusDto;
    }
}
