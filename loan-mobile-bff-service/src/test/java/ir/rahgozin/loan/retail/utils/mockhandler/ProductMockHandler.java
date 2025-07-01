package ir.rahgozin.loan.retail.utils.mockhandler;

import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.*;
import ir.rahgozin.loan.retail.repository.calculator.entity.ProductPlan;
import ir.rahgozin.loan.retail.repository.calculator.entity.ProductPlan.InstallmentsCalculationType;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate.State;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.repository.productproperty.entity.ProductProperty;
import ir.rahgozin.loan.retail.repository.productproperty.entity.ProductProperty.StyleType;
import ir.rahgozin.loan.retail.repository.productproperty.entity.ProductProperty.ValueType;
import ir.rahgozin.loan.retail.repository.section.entity.Section;
import ir.rahgozin.loan.retail.repository.section.entity.SectionItem;
import ir.rahgozin.loan.retail.service.condition.dto.CustomerProductDetailDTO;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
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
        product.setMinSupportedVersion("3.2.0");
        return product;
    }

    public ProductPlan mockProductPlan(BigDecimal fromAmount, BigDecimal toAmount, BigDecimal stepAmount,
                                       Integer fromInstallment, Integer toInstallment, String installmentDeterminer) {

        ProductPlan plan = new ProductPlan();
        plan.setProduct(new Product());
        plan.setFromAmount(fromAmount);
        plan.setToAmount(toAmount);
        plan.setAmountsValue(stepAmount);
        plan.setFromInstallment(fromInstallment);
        plan.setToInstallment(toInstallment);
        plan.setInstallmentsValue(installmentDeterminer);
        plan.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        plan.setInstallmentsCalculationType(ProductPlan.InstallmentsCalculationType.DIVIDER);
        plan.setEnabled(true);

        return plan;
    }

    public List<ProductPlan> mockProductPlanList() {
        List<ProductPlan> list = new ArrayList<>();

        ProductPlan plan1 = new ProductPlan();
        plan1.setProduct(new Product());
        plan1.setFromAmount(BigDecimal.valueOf(100_000L));
        plan1.setToAmount(BigDecimal.valueOf(300_000L));
        plan1.setAmountsValue(BigDecimal.valueOf(5));
        plan1.setFromInstallment(1);
        plan1.setToInstallment(6);
        plan1.setInstallmentsValue("3");
        plan1.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        plan1.setInstallmentsCalculationType(ProductPlan.InstallmentsCalculationType.DIVIDER);
        plan1.setEnabled(true);

        list.add(plan1);

        ProductPlan plan2 = new ProductPlan();
        plan2.setProduct(new Product());
        plan2.setFromAmount(BigDecimal.valueOf(300_000L));
        plan2.setToAmount(BigDecimal.valueOf(700_000L));
        plan2.setAmountsValue(BigDecimal.valueOf(2));
        plan2.setFromInstallment(1);
        plan2.setToInstallment(6);
        plan2.setInstallmentsValue("3");
        plan2.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        plan2.setInstallmentsCalculationType(ProductPlan.InstallmentsCalculationType.DIVIDER);
        plan2.setEnabled(true);

        list.add(plan2);


        ProductPlan plan3 = new ProductPlan();
        plan3.setProduct(new Product());
        plan3.setFromAmount(BigDecimal.valueOf(700_000L));
        plan3.setToAmount(BigDecimal.valueOf(1_000_000L));
        plan3.setAmountsValue(BigDecimal.valueOf(1));
        plan3.setFromInstallment(1);
        plan3.setToInstallment(12);
        plan3.setInstallmentsValue("6");
        plan3.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        plan3.setInstallmentsCalculationType(InstallmentsCalculationType.DIVIDER);
        plan3.setEnabled(true);

        list.add(plan3);

        return list;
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
        productStatusDto.setMinAmount(BigDecimal.valueOf(1_00_000));
        productStatusDto.setMinInstallmentCount(1);
        productStatusDto.setProductStatus(ProductAvailabilityStatus.NOT_AVAILABLE);
        productStatusDto.setMaxInstallmentCount(12);
        return productStatusDto;
    }

    public ProductStatusDto mockProductStatusDto(ProductAvailabilityStatus status, BigDecimal maxAmount, boolean isAssigned) {
        ProductStatusDto productStatusDto = new ProductStatusDto();
        productStatusDto.setCode("5");
        productStatusDto.setInterestRate(BigDecimal.valueOf(12.5));
        productStatusDto.setMaxAmount(maxAmount);
        productStatusDto.setMaxInstallmentCount(12);
        productStatusDto.setIsAssigned(isAssigned);
        productStatusDto.setProductStatus(status);
        return productStatusDto;
    }

    public List<Product> mockActiveVisibleProductListWithVisibleInLoanListTrue() {
        List<Product> productList = new ArrayList<>();
        Section section1 = new Section();
        section1.setId(1L);
        SectionItem sectionItem1 = new SectionItem();
        sectionItem1.setId(1L);
        sectionItem1.setVisible(true);
        sectionItem1.setPriority(1);
        sectionItem1.setSection(section1);
        Product product1 = new Product();
        product1.setId(1L);
        product1.setCode("10");
        product1.setSectionItem(sectionItem1);
        product1.setVisibleInLoanList(true);
        product1.setVisibleBanner(true);

        Section section2 = new Section();
        section2.setId(2L);
        SectionItem sectionItem2 = new SectionItem();
        sectionItem2.setId(2L);
        sectionItem2.setVisible(true);
        sectionItem2.setPriority(2);
        sectionItem2.setSection(section2);
        Product product2 = new Product();
        product2.setId(2L);
        product2.setCode("20");
        product2.setSectionItem(sectionItem2);
        product2.setVisibleInLoanList(true);
        product2.setVisibleBanner(true);

        productList.add(product1);
        productList.add(product2);
        return productList;
    }


    public List<Product> mockCustomActiveVisibleProductListWithVisibleInLoanListTrue(List<String> creditProductCodes) {
        List<Product> productList = new ArrayList<>();
        Section section1 = new Section();
        section1.setId(1L);
        SectionItem sectionItem1 = new SectionItem();
        sectionItem1.setId(1L);
        sectionItem1.setVisible(true);
        sectionItem1.setPriority(1);
        sectionItem1.setSection(section1);
        Product product1 = new Product();
        product1.setId(1L);
        product1.setCode(creditProductCodes.get(0));
        product1.setSectionItem(sectionItem1);
        product1.setVisibleInLoanList(true);
        product1.setVisibleBanner(true);
        productList.add(product1);

        if (creditProductCodes.size() > 1 ) {
            Section section2 = new Section();
            section2.setId(2L);
            SectionItem sectionItem2 = new SectionItem();
            sectionItem2.setId(2L);
            sectionItem2.setVisible(true);
            sectionItem2.setPriority(2);
            sectionItem2.setSection(section2);
            Product product2 = new Product();
            product2.setId(2L);
            product2.setCode(creditProductCodes.get(1));
            product2.setSectionItem(sectionItem2);
            product2.setVisibleInLoanList(true);
            product2.setVisibleBanner(true);
            productList.add(product2);
        }
        return productList;
    }

    public List<Product> mockActiveVisibleProductListWithVisibleInLoanListFalseAndWhiteList() {
        List<Product> productList = new ArrayList<>();
        Section section1 = new Section();
        section1.setId(1L);
        section1.setType(SectionType.PRIMARY);
        SectionItem sectionItem1 = new SectionItem();
        sectionItem1.setId(1L);
        sectionItem1.setVisible(true);
        sectionItem1.setPriority(1);
        sectionItem1.setSection(section1);
        Product product1 = new Product();
        product1.setId(1L);
        product1.setCode("10");
        product1.setSectionItem(sectionItem1);
        product1.setVisibleInLoanList(false);
        product1.setVisibleBanner(true);
        List<ProductProperty> productPropertyList1 = new ArrayList<>();
        ProductProperty productProperty1 = new ProductProperty();
        productProperty1.setId(1L);
        productProperty1.setName("property1");
        productProperty1.setValue("value1");
        productProperty1.setValueType(ProductProperty.ValueType.FIXED);
        productProperty1.setStyleType(ProductProperty.StyleType.PROMINENT);
        productPropertyList1.add(productProperty1);
        product1.setProperties(productPropertyList1);

        Section section2 = new Section();
        section2.setId(2L);
        section2.setType(SectionType.SECONDARY);
        SectionItem sectionItem2 = new SectionItem();
        sectionItem2.setId(2L);
        sectionItem2.setVisible(true);
        sectionItem2.setPriority(2);
        sectionItem2.setSection(section2);
        Product product2 = new Product();
        product2.setId(2L);
        product2.setCode("20");
        product2.setSectionItem(sectionItem2);
        product2.setVisibleInLoanList(false);
        product2.setVisibleBanner(true);
        List<ProductProperty> productPropertyList2 = new ArrayList<>();
        ProductProperty productProperty2 = new ProductProperty();
        productProperty2.setId(2L);
        productProperty2.setName("property2");
        productProperty2.setValue("value2");
        productProperty2.setValueType(ProductProperty.ValueType.FIXED);
        productProperty2.setStyleType(ProductProperty.StyleType.PROMINENT);
        productPropertyList2.add(productProperty2);
        product2.setProperties(productPropertyList2);

        productList.add(product1);
        productList.add(product2);
        return productList;
    }

    public List<Product> mockActiveVisibleProductListWithVisibleInLoanListFalseAndGrayList() {
        List<Product> productList = new ArrayList<>();
        Section section1 = new Section();
        section1.setId(1L);
        section1.setType(SectionType.PRIMARY);
        SectionItem sectionItem1 = new SectionItem();
        sectionItem1.setId(1L);
        sectionItem1.setVisible(true);
        sectionItem1.setPriority(1);
        sectionItem1.setSection(section1);
        Product product1 = new Product();
        product1.setId(1L);
        product1.setCode("10");
        product1.setSectionItem(sectionItem1);
        product1.setVisibleInLoanList(false);
        product1.setVisibleBanner(true);
        List<ProductProperty> productPropertyList1 = new ArrayList<>();
        ProductProperty productProperty1 = new ProductProperty();
        productProperty1.setId(1L);
        productProperty1.setName("property1");
        productProperty1.setValue("value1");
        productProperty1.setValueType(ProductProperty.ValueType.FIXED);
        productProperty1.setStyleType(ProductProperty.StyleType.PROMINENT);
        productPropertyList1.add(productProperty1);
        product1.setProperties(productPropertyList1);
        product1.setGrayListCheckingType(GrayListCheckingType.NONE);

        Section section2 = new Section();
        section2.setId(2L);
        section2.setType(SectionType.SECONDARY);
        SectionItem sectionItem2 = new SectionItem();
        sectionItem2.setId(2L);
        sectionItem2.setVisible(true);
        sectionItem2.setPriority(2);
        sectionItem2.setSection(section2);
        Product product2 = new Product();
        product2.setId(2L);
        product2.setCode("20");
        product2.setSectionItem(sectionItem2);
        product2.setVisibleInLoanList(false);
        product2.setVisibleBanner(true);
        List<ProductProperty> productPropertyList2 = new ArrayList<>();
        ProductProperty productProperty2 = new ProductProperty();
        productProperty2.setId(2L);
        productProperty2.setName("property2");
        productProperty2.setValue("value2");
        productProperty2.setValueType(ProductProperty.ValueType.FIXED);
        productProperty2.setStyleType(ProductProperty.StyleType.PROMINENT);
        productPropertyList2.add(productProperty2);
        product2.setProperties(productPropertyList2);
        product1.setGrayListCheckingType(GrayListCheckingType.NONE);

        productList.add(product1);
        productList.add(product2);
        return productList;
    }

    public List<ProductStatusDto> mockProductStatusDtoList() {
        List<ProductStatusDto> productStatusDtoList = new ArrayList<>();
        ProductStatusDto productStatusDto1 = new ProductStatusDto();
        productStatusDto1.setCode("10");
        productStatusDto1.setName("test1");
        productStatusDto1.setSettlementFullyGrantMonth(10);
        productStatusDto1.setMaxInstallmentCount(9);
        productStatusDto1.setMinInstallmentCount(6);
        productStatusDto1.setInstallmentType(ProductStatusDto.InstallmentType.MULTIPLE_EQUAL);
        productStatusDto1.setInterestRate(BigDecimal.valueOf(8.5));
        productStatusDto1.setProductStatus(ProductAvailabilityStatus.AVAILABLE);
        productStatusDto1.setMaxAmount(BigDecimal.valueOf(400_000_000));
        productStatusDto1.setMinAmount(BigDecimal.valueOf(100_000_000));
        productStatusDto1.setIntervalAmount(BigDecimal.valueOf(50_000_000));

        ProductStatusDto productStatusDto2 = new ProductStatusDto();
        productStatusDto2.setCode("20");
        productStatusDto2.setName("test2");
        productStatusDto2.setMaxInstallmentCount(9);
        productStatusDto2.setMinInstallmentCount(6);
        productStatusDto2.setInstallmentType(ProductStatusDto.InstallmentType.MULTIPLE_EQUAL);
        productStatusDto2.setInterestRate(BigDecimal.valueOf(8.5));
        productStatusDto2.setProductStatus(ProductAvailabilityStatus.AVAILABLE);
        productStatusDto2.setMaxAmount(BigDecimal.valueOf(400_000_000));
        productStatusDto2.setMinAmount(BigDecimal.valueOf(100_000_000));
        productStatusDto1.setIntervalAmount(BigDecimal.valueOf(50_000_000));

        productStatusDtoList.add(productStatusDto1);
        productStatusDtoList.add(productStatusDto2);
        return productStatusDtoList;
    }

    public static List<ProductStatusDto> mockProductStatusDtoListForWhiteList() {
        List<ProductStatusDto> productStatusDtoList = new ArrayList<>();
        ProductStatusDto productStatusDto1 = new ProductStatusDto();
        productStatusDto1.setCode("10");
        productStatusDto1.setName("test1");
        productStatusDto1.setSettlementFullyGrantMonth(10);
        productStatusDto1.setMaxInstallmentCount(10);
        productStatusDto1.setMinInstallmentCount(3);
        productStatusDto1.setInstallmentType(ProductStatusDto.InstallmentType.MULTIPLE_EQUAL);
        productStatusDto1.setInterestRate(BigDecimal.valueOf(12.5));
        productStatusDto1.setProductStatus(ProductAvailabilityStatus.AVAILABLE);
        productStatusDto1.setMaxAmount(BigDecimal.valueOf(1_000_000));
        productStatusDto1.setMinAmount(BigDecimal.valueOf(500_000));
        productStatusDto1.setRegistrationDueDate(CurrentDateUtils.getCurrentLocalDateTime().plusMonths(1));
        productStatusDto1.setIntervalAmount(BigDecimal.valueOf(100_000));
        ProductStatusDto productStatusDto2 = new ProductStatusDto();
        productStatusDto2.setCode("20");
        productStatusDto2.setName("test2");
        productStatusDto2.setMaxInstallmentCount(12);
        productStatusDto2.setMinInstallmentCount(3);
        productStatusDto2.setInstallmentType(ProductStatusDto.InstallmentType.MULTIPLE_EQUAL);
        productStatusDto2.setInterestRate(BigDecimal.valueOf(12.5));
        productStatusDto2.setProductStatus(ProductAvailabilityStatus.AVAILABLE);
        productStatusDto2.setMaxAmount(BigDecimal.valueOf(1_000_000));
        productStatusDto2.setMinAmount(BigDecimal.valueOf(500_000));
        productStatusDto2.setRegistrationDueDate(CurrentDateUtils.getCurrentLocalDateTime().plusMonths(1));
        productStatusDto1.setIntervalAmount(BigDecimal.valueOf(100_000));
        productStatusDtoList.add(productStatusDto1);
        productStatusDtoList.add(productStatusDto2);
        return productStatusDtoList;
    }

    public static List<ProductStatusDto> mockProductStatusDtoListForGrayList() {
        List<ProductStatusDto> productStatusDtoList = new ArrayList<>();
        ProductStatusDto productStatusDto1 = new ProductStatusDto();
        productStatusDto1.setCode("10");
        productStatusDto1.setName("test1");
        productStatusDto1.setSettlementFullyGrantMonth(10);
        productStatusDto1.setMaxInstallmentCount(10);
        productStatusDto1.setMinInstallmentCount(1);
        productStatusDto1.setInterestRate(BigDecimal.valueOf(12.5));
        productStatusDto1.setProductStatus(ProductAvailabilityStatus.NOT_AVAILABLE);
        productStatusDto1.setMaxAmount(BigDecimal.valueOf(1_000_000));
        productStatusDto1.setMinAmount(BigDecimal.valueOf(500_000));
        productStatusDto1.setIntervalAmount(BigDecimal.valueOf(100_000));
        productStatusDto1.setInstallmentType(ProductStatusDto.InstallmentType.MULTIPLE_EQUAL);
        productStatusDto1.setRegistrationDueDate(CurrentDateUtils.getCurrentLocalDateTime().plusMonths(1));
        ProductStatusDto productStatusDto2 = new ProductStatusDto();
        productStatusDto2.setCode("20");
        productStatusDto2.setName("test2");
        productStatusDto2.setMaxInstallmentCount(12);
        productStatusDto2.setMinInstallmentCount(1);
        productStatusDto2.setInterestRate(BigDecimal.valueOf(12.5));
        productStatusDto2.setProductStatus(ProductAvailabilityStatus.NOT_AVAILABLE);
        productStatusDto2.setMaxAmount(BigDecimal.valueOf(1_000_000));
        productStatusDto2.setRegistrationDueDate(CurrentDateUtils.getCurrentLocalDateTime().plusMonths(1));
        productStatusDtoList.add(productStatusDto1);
        productStatusDtoList.add(productStatusDto2);
        return productStatusDtoList;
    }

    public static Product mockProductForInstallmentType() {
        Product product = new Product();
        product.setInstallmentLayoutType(LoanLayoutType.REGULAR);
        return product;
    }

    public Product mockProductForCondition(State state, boolean isCreditEngineInquiryRequired) {
        Product product = new Product();
        product.setId(0L);
        product.setCode("123");
        product.setHintProfileId(0L);
        product.setVisibleInLoanList(true);
        product.setVisibleBanner(true);
        product.setInstallmentLayoutType(LoanLayoutType.REGULAR);
        product.setCancelable(true);
        product.setCreditEngineInquiryRequired(isCreditEngineInquiryRequired);

        SectionItem sectionItem = new SectionItem();
        sectionItem.setId(0L);
        sectionItem.setPriority(0);
        sectionItem.setVisible(true);
        Section section = new Section();
        section.setId(0L);
        section.setTitle("test section");
        section.setType(SectionType.PRIMARY);
        section.setPriority(0);
        section.setStatus(SectionStatus.ACTIVE);
        sectionItem.setSection(section);
        product.setSectionItem(sectionItem);

        List<ProductProperty> productPropertyList = new ArrayList<>();
        ProductProperty productProperty = new ProductProperty();
        productProperty.setId(0L);
        productProperty.setName("first property");
        productProperty.setStyleType(StyleType.PROMINENT);
        productProperty.setValueType(ValueType.FIXED);
        productProperty.setValue("4");
        productPropertyList.add(productProperty);
        product.setProperties(productPropertyList);
        product.setMinSupportedVersion("0");

        Set<ConditionTemplate> templates = new HashSet<>();
        ConditionTemplate conditionTemplate = new ConditionTemplate();
        conditionTemplate.setId(0L);
        conditionTemplate.setCode("1");
        conditionTemplate.setTitle("first condition template test");
        conditionTemplate.setDescription("it's a test for condition template");
        conditionTemplate.setType(ConditionTemplate.Type.MAIN);
        conditionTemplate.setState(state);
        templates.add(conditionTemplate);

        product.setConditionTemplates(templates);
        product.setGrayListCheckingType(GrayListCheckingType.INTERNAL_LIST);
        product.setActionUri("test:action");
        product.setCreditEngineInquiryRequired(true);
        return product;
    }

    public List<ProductStatusDto> mockProductStatusDtoListContainsOverDueRegistrationDateForWhiteList() {
        List<ProductStatusDto> productStatusDtoList = new ArrayList<>();
        ProductStatusDto productStatusDto1 = new ProductStatusDto();
        productStatusDto1.setCode("10");
        productStatusDto1.setName("test1");
        productStatusDto1.setSettlementFullyGrantMonth(10);
        productStatusDto1.setMaxInstallmentCount(10);
        productStatusDto1.setMinInstallmentCount(3);
        productStatusDto1.setInstallmentType(ProductStatusDto.InstallmentType.MULTIPLE_EQUAL);
        productStatusDto1.setInterestRate(BigDecimal.valueOf(12.5));
        productStatusDto1.setProductStatus(ProductAvailabilityStatus.AVAILABLE);
        productStatusDto1.setMaxAmount(BigDecimal.valueOf(1_000_000));
        productStatusDto1.setMinAmount(BigDecimal.valueOf(500_000));
        productStatusDto1.setIntervalAmount(BigDecimal.valueOf(100_000));
        productStatusDto1.setRegistrationDueDate(CurrentDateUtils.getCurrentLocalDateTime().minusDays(1));
        ProductStatusDto productStatusDto2 = new ProductStatusDto();
        productStatusDto2.setCode("20");
        productStatusDto2.setName("test2");
        productStatusDto2.setMaxInstallmentCount(12);
        productStatusDto2.setMinInstallmentCount(0);
        productStatusDto2.setInstallmentType(ProductStatusDto.InstallmentType.MULTIPLE_EQUAL);
        productStatusDto2.setInterestRate(BigDecimal.valueOf(12.5));
        productStatusDto2.setProductStatus(ProductAvailabilityStatus.AVAILABLE);
        productStatusDto2.setMaxAmount(BigDecimal.valueOf(1_000_000));
        productStatusDto2.setMinAmount(BigDecimal.valueOf(500_000));
        productStatusDto2.setIntervalAmount(BigDecimal.valueOf(100_000));
        productStatusDto2.setRegistrationDueDate(CurrentDateUtils.getCurrentLocalDateTime().plusMonths(1));
        ProductStatusDto productStatusDto3 = new ProductStatusDto();
        productStatusDto3.setCode("10");
        productStatusDto3.setName("test3");
        productStatusDto3.setMaxInstallmentCount(12);
        productStatusDto3.setMinInstallmentCount(3);
        productStatusDto3.setInstallmentType(ProductStatusDto.InstallmentType.MULTIPLE_EQUAL);
        productStatusDto3.setInterestRate(BigDecimal.valueOf(12.5));
        productStatusDto3.setProductStatus(ProductAvailabilityStatus.AVAILABLE);
        productStatusDto3.setMaxAmount(BigDecimal.valueOf(1_000_000));
        productStatusDto3.setMinAmount(BigDecimal.valueOf(500_000));
        productStatusDto3.setIntervalAmount(BigDecimal.valueOf(100_000));
        productStatusDto3.setRegistrationDueDate(CurrentDateUtils.getCurrentLocalDateTime().plusMonths(1));
        ProductStatusDto productStatusDto4 = new ProductStatusDto();
        productStatusDto4.setCode("10");
        productStatusDto4.setName("test4");
        productStatusDto4.setMaxInstallmentCount(12);
        productStatusDto4.setMinInstallmentCount(3);
        productStatusDto4.setInstallmentType(ProductStatusDto.InstallmentType.MULTIPLE_EQUAL);
        productStatusDto4.setInterestRate(BigDecimal.valueOf(12.5));
        productStatusDto4.setProductStatus(ProductAvailabilityStatus.AVAILABLE);
        productStatusDto4.setMaxAmount(BigDecimal.valueOf(1_000_000));
        productStatusDto4.setMinAmount(BigDecimal.valueOf(500_000));
        productStatusDto4.setIntervalAmount(BigDecimal.valueOf(100_000));
        productStatusDto4.setRegistrationDueDate(CurrentDateUtils.getCurrentLocalDateTime().minusDays(1));
        productStatusDtoList.add(productStatusDto1);
        productStatusDtoList.add(productStatusDto2);
        productStatusDtoList.add(productStatusDto3);
        productStatusDtoList.add(productStatusDto4);
        return productStatusDtoList;
    }

    public List<ProductPlan> mockProductPlans() {
        List<ProductPlan> productPlans = new ArrayList<>();
        ProductPlan productPlan1 = new ProductPlan();
        productPlan1.setId(1L);
        productPlan1.setFromAmount(BigDecimal.valueOf(10_000_000));
        productPlan1.setToAmount(BigDecimal.valueOf(30_000_000));
        productPlan1.setAmountsValue(BigDecimal.valueOf(4));
        productPlan1.setFromInstallment(1);
        productPlan1.setToInstallment(4);
        productPlan1.setInstallmentsValue("1,2,3,4");
        productPlan1.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        productPlan1.setEnabled(true);
        productPlan1.setInstallmentsCalculationType(ProductPlan.InstallmentsCalculationType.FIXED);
        productPlans.add(productPlan1);

        ProductPlan productPlan2 = new ProductPlan();
        productPlan2.setId(2L);
        productPlan2.setFromAmount(BigDecimal.valueOf(40_000_000));
        productPlan2.setToAmount(BigDecimal.valueOf(200_000_000));
        productPlan2.setAmountsValue(BigDecimal.valueOf(4));
        productPlan2.setFromInstallment(1);
        productPlan2.setToInstallment(4);
        productPlan2.setInstallmentsValue("4");
        productPlan2.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        productPlan2.setEnabled(true);
        productPlan2.setInstallmentsCalculationType(ProductPlan.InstallmentsCalculationType.DIVIDER);
        productPlans.add(productPlan2);

        ProductPlan productPlan3 = new ProductPlan();
        productPlan3.setId(3L);
        productPlan3.setFromAmount(BigDecimal.valueOf(220_000_000));
        productPlan3.setToAmount(BigDecimal.valueOf(400_000_000));
        productPlan3.setAmountsValue(BigDecimal.valueOf(3));
        productPlan3.setFromInstallment(3);
        productPlan3.setToInstallment(5);
        productPlan3.setInstallmentsValue("3,4,5");
        productPlan3.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        productPlan3.setEnabled(true);
        productPlan3.setInstallmentsCalculationType(InstallmentsCalculationType.FIXED);
        productPlans.add(productPlan3);

        return productPlans;
    }

    public static List<ProductStatusDto> mockProductStatus() {
        List<ProductStatusDto> productStatusDtos = new ArrayList<>();
        var first = new ProductStatusDto();
        first.setInterestRate(BigDecimal.valueOf(12.5));
        first.setCode("5");
        first.setName("test");
        first.setMinAmount(BigDecimal.valueOf(10_000_000));
        first.setMaxAmount(BigDecimal.valueOf(100_000_000));
        first.setMinInstallmentCount(6);
        first.setMaxInstallmentCount(9);
        first.setProductStatus(ProductAvailabilityStatus.NOT_AVAILABLE);
        productStatusDtos.add(first);

        var second = new ProductStatusDto();
        second.setCode("5");
        second.setInterestRate(BigDecimal.valueOf(12.5));
        second.setMinAmount(BigDecimal.valueOf(20_000_000));
        second.setMaxAmount(BigDecimal.valueOf(100_000_000));
        second.setMinInstallmentCount(6);
        second.setMaxInstallmentCount(18);
        second.setProductStatus(ProductAvailabilityStatus.NOT_AVAILABLE);
        productStatusDtos.add(second);

        var third = new ProductStatusDto();
        third.setCode("5");
        third.setInterestRate(BigDecimal.valueOf(12.5));
        third.setMinAmount(BigDecimal.valueOf(50_000));
        third.setMaxAmount(BigDecimal.valueOf(150_000_000));
        third.setMinInstallmentCount(1);
        third.setMaxInstallmentCount(9);
        third.setProductStatus(ProductAvailabilityStatus.NOT_AVAILABLE);
        productStatusDtos.add(third);

        var fourth = new ProductStatusDto();
        fourth.setCode("5");
        fourth.setInterestRate(BigDecimal.valueOf(12.5));
        fourth.setMinAmount(BigDecimal.valueOf(50_000));
        fourth.setMaxAmount(BigDecimal.valueOf(150_000_000));
        fourth.setMinInstallmentCount(6);
        fourth.setMaxInstallmentCount(9);
        fourth.setProductStatus(ProductAvailabilityStatus.NOT_AVAILABLE);
        productStatusDtos.add(fourth);

        var fifth = new ProductStatusDto();
        fifth.setCode("5");
        fifth.setInterestRate(BigDecimal.valueOf(12.5));
        fifth.setMinAmount(BigDecimal.valueOf(50_000));
        fifth.setMaxAmount(BigDecimal.valueOf(400_000_000));
        fifth.setMinInstallmentCount(6);
        fifth.setMaxInstallmentCount(9);
        fifth.setProductStatus(ProductAvailabilityStatus.NOT_AVAILABLE);
        productStatusDtos.add(fifth);

        var last = new ProductStatusDto();
        last.setCode("5");
        last.setInterestRate(BigDecimal.valueOf(12.5));
        last.setMinAmount(BigDecimal.valueOf(50_000));
        last.setMaxAmount(BigDecimal.valueOf(300_000_000));
        last.setMinInstallmentCount(6);
        last.setMaxInstallmentCount(9);
        last.setProductStatus(ProductAvailabilityStatus.NOT_AVAILABLE);
        productStatusDtos.add(last);

        return productStatusDtos;
    }

    public static ProductPlan mockProductPlan(ProductStatusDto productStatusDto) {
        Integer amountDivider = productStatusDto.getMaxAmount().subtract(productStatusDto.getMinAmount()).divide(productStatusDto.getIntervalAmount(), RoundingMode.DOWN).intValue();
        ProductPlan productPlan = new ProductPlan();
        productPlan.setId(0L);
        productPlan.setProduct(new Product());
        productPlan.setFromAmount(productStatusDto.getMinAmount());
        productPlan.setToAmount(productStatusDto.getMaxAmount());
        productPlan.setAmountsValue(BigDecimal.valueOf(amountDivider));
        productPlan.setFromInstallment(productStatusDto.getMinInstallmentCount());
        productPlan.setToInstallment(productStatusDto.getMaxInstallmentCount());
        productPlan.setInstallmentsValue(String.valueOf(Math.max(productStatusDto.getMaxInstallmentCount() - productStatusDto.getMinInstallmentCount(), 1)));
        productPlan.setAmountsCalculationType(ProductPlan.AmountsCalculationType.DIVIDER);
        productPlan.setEnabled(true);
        productPlan.setInstallmentsCalculationType(InstallmentsCalculationType.DIVIDER);
        return productPlan;
    }

    public CustomerProductDetailDTO mockCustomerProductDetailDto(boolean isWhiteList, String productCode) {
        CustomerProductDetailDTO customerProductDetailDTO = new CustomerProductDetailDTO();
        customerProductDetailDTO.setWhiteList(isWhiteList);
        customerProductDetailDTO.setGrayList(!isWhiteList);
        customerProductDetailDTO.setProductCode(productCode);
        customerProductDetailDTO.setCreditEngineInquiryRequired(true);
        return customerProductDetailDTO;
    }

    public Product mockProductWithPreInitiateState() {
        Section section1 = new Section();
        section1.setId(1L);
        section1.setType(SectionType.PRIMARY);
        SectionItem sectionItem1 = new SectionItem();
        sectionItem1.setId(1L);
        sectionItem1.setVisible(true);
        sectionItem1.setPriority(1);
        sectionItem1.setSection(section1);
        Product product = new Product();
        product.setId(1L);
        product.setCode("10");
        product.setSectionItem(sectionItem1);
        product.setVisibleInLoanList(false);
        product.setVisibleBanner(true);
        product.setHasPreInitiate(true);
        product.setCreditEngineInquiryRequired(false);
        List<ProductProperty> productPropertyList1 = new ArrayList<>();
        ProductProperty productProperty1 = new ProductProperty();
        productProperty1.setId(1L);
        productProperty1.setName("property1");
        productProperty1.setValue("value1");
        productProperty1.setValueType(ProductProperty.ValueType.FIXED);
        productProperty1.setStyleType(ProductProperty.StyleType.PROMINENT);
        productPropertyList1.add(productProperty1);
        product.setProperties(productPropertyList1);

        return product;
    }

    public static CustomerProductDetailDTO mockCustomerProductDetailDto(List<String> guarantors) {
        CustomerProductDetailDTO customerProductDetailDTO = new CustomerProductDetailDTO();
        customerProductDetailDTO.setWhiteList(true);
        customerProductDetailDTO.setGrayList(false);
        customerProductDetailDTO.setProductCode("10");
        customerProductDetailDTO.setCreditEngineInquiryRequired(false);
        HashMap<String, CustomerInfoDTO> guarantorsInfo = new HashMap<>();
        guarantors.forEach(s -> guarantorsInfo.put(s, PartyMockHandler.mockCustomer(s)));
        customerProductDetailDTO.setGuarantorsInfo(guarantorsInfo);
        return customerProductDetailDTO;
    }
}
