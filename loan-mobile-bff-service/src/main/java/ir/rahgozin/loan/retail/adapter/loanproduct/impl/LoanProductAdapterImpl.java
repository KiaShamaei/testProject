package ir.rahgozin.loan.retail.adapter.loanproduct.impl;

import ir.rahgozin.loan.retail.adapter.loanproduct.LoanProductAdapter;
import ir.rahgozin.loan.retail.adapter.loanproduct.mapper.LoanProductMapper;
import ir.rahgozin.loan.retail.adapter.loanproduct.template.LoanProductTemplate;
import ir.rahgozin.loan.retail.infrastructure.constants.GlobalSystemConstant;
import ir.rahgozin.loan.retail.infrastructure.constants.MessageConstant;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.*;
import ir.rahgozin.loan.retail.model.enumuration.SectionType;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.repository.productproperty.entity.ProductProperty;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapper;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.PlaceHolderUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.base.URI;
import solutions.saman.bluebank.*;

import java.math.BigDecimal;
import java.util.*;

@Log4j2
@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanProductAdapterImpl implements LoanProductAdapter {
    final LoanProductMapper loanProductBuilderMapper;
    final BFFConfigurationService bffConfigurationService;
    final ProductService productService;
    final PlaceHolderUtil placeHolderUtil;
    final ImageAssetFactory imageAssetFactory;
    final GlobalAppInfo globalAppInfo;
    final HintMapper hintMapper;

    @Override
    public LoanProduct adaptGrayListLoanProduct(ProductStatusDto productStatusDto, Product product) {

        LoanProduct.Builder loanProductBuilder = loanProductBuilderMapper.toLoanProduct(productStatusDto, productStatusDto.getMaxAmount()).toBuilder();
        addLoanProductProperties(product, loanProductBuilder, productStatusDto);
        setProductHint(loanProductBuilder, productStatusDto.getCode());
        loanProductBuilder.setIcon(imageAssetFactory.createImagePath(globalAppInfo.getGrayListProductImagePath().concat(productStatusDto.getCode()), productStatusDto.getCode()));
        LoanProductAction loanProductAction = LoanProductAction.newBuilder()
            .setTitle(MessageUtil.getMessage(LoanProductTemplate.builder()
                .type(product.getSectionItem().getSection().getType().name())
                .status(MessageConstant.GRAY_LIST)
                .key(MessageConstant.TITLE)
                .build()))
            .setActionUri(URI.newBuilder().setAbsoluteString(getProductActionUri(product, false)).build())
            .setEnabled(false)
            .build();
        loanProductBuilder.setAction(loanProductAction);
        return loanProductBuilder.build();
    }

    @Override
    public LoanProduct adaptWhiteListLoanProduct(ProductStatusDto productStatusDto, Product product) {
        LoanProduct.Builder loanProductBuilder = loanProductBuilderMapper.toLoanProduct(productStatusDto, productStatusDto.getMaxAmount()).toBuilder();
        addLoanProductProperties(product, loanProductBuilder, productStatusDto);
        setProductHint(loanProductBuilder, productStatusDto.getCode());
        loanProductBuilder.setIcon(imageAssetFactory.createImagePath(globalAppInfo.getWhiteListProductImagePath().concat(productStatusDto.getCode()), productStatusDto.getCode()));
        LoanProductAction loanProductAction = LoanProductAction.newBuilder()
            .setTitle(MessageUtil.getMessage(LoanProductTemplate.builder()
                .type(product.getSectionItem().getSection().getType().name())
                .status(MessageConstant.WHITE_LIST)
                .key(MessageConstant.TITLE)
                .build()))
            .setEnabled(true)
            .setActionUri(URI.newBuilder().setAbsoluteString(getProductActionUri(product, true)).build())
            .build();
        loanProductBuilder.setAction(loanProductAction);
        return loanProductBuilder.build();
    }

    @Override
    public LoanProduct adaptUpdateRequiredLoanProduct(ProductStatusDto productStatusDto, Product product) {
        SectionType sectionType = product.getSectionItem().getSection().getType();
        LoanProduct.Builder loanProductBuilder = loanProductBuilderMapper.toLoanProduct(productStatusDto, productStatusDto.getMaxAmount()).toBuilder();
        loanProductBuilder.setIcon(imageAssetFactory.createImagePath(globalAppInfo.getWhiteListProductImagePath().concat(productStatusDto.getCode()), productStatusDto.getCode()));
        String updateRequiredActionUri = bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.UPDATE_REQUIRED_PRODUCT_ACTION_URI).getStringValue();
        LoanProductAction loanProductAction = LoanProductAction.newBuilder()
            .setTitle(MessageUtil.getMessage(LoanProductTemplate.builder()
                .type(product.getSectionItem().getSection().getType().name())
                .status(MessageConstant.UPDATE_REQUIRED)
                .key(MessageConstant.TITLE)
                .build()))
            .setActionUri(URI.newBuilder().setAbsoluteString(updateRequiredActionUri).build())
            .setEnabled(true)
            .build();
        loanProductBuilder.setAction(loanProductAction);

        var updateMessageKey = sectionType == SectionType.SECONDARY ? MessageKey.SECONDARY_PRODUCT_REQUIRED_UPDATE : MessageKey.PRIMARY_PRODUCT_REQUIRED_UPDATE;
        loanProductBuilder.setAlert(LoanAlert.newBuilder()
            .setMessage(MessageUtil.getMessage(updateMessageKey))
            .setLevel(LoanAlertLevel.LOAN_ALERT_LEVEL_WARNING)
            .build());

        return loanProductBuilder.build();
    }


    private void setLoanProductPropertyValueForInterestType(LoanProductProperty.Builder loanProductProperty, BigDecimal interestRate, String originalValue) {
        List<String> placeHolders = new ArrayList<>();
        placeHolders.add(interestRate.toString());
        loanProductProperty.setValue(String.format(originalValue, placeHolders.toArray()));
    }

    private void setProductHint(LoanProduct.Builder loanProductBuilder, String productCode) {
        List<Hint> productHints = productService.getProductHintsByPages(productCode,
                hintMapper.toHintPages(List.of(HintPage.HOME_PAGE)));
        productHints.stream()
            .filter(hint -> hint.getType().equals(HintTypeEnum.HOME_PAGE)).findFirst().ifPresent(hint -> {
                loanProductBuilder.setHint(hintMapper.mapLoanHint(hint));
            });
    }

    private void addLoanProductProperties(Product product, LoanProduct.Builder loanProductBuilder, ProductStatusDto productStatusDto) {
        product.getProperties().sort(Comparator.comparing(property -> property.getStyleType().equals(ProductProperty.StyleType.PROMINENT)));
        Collections.reverse(product.getProperties());
        product.getProperties().forEach(productProperty -> {
            LoanProductProperty.Builder loanProductProperty = LoanProductProperty.newBuilder();
            loanProductBuilder.addProperties(initializeLoanProductPropertyByType(loanProductProperty, productProperty, productStatusDto));
        });
    }

    private LoanProductProperty initializeLoanProductPropertyByType(LoanProductProperty.Builder loanProductProperty, ProductProperty productProperty, ProductStatusDto productStatusDto) {
        switch (productProperty.getStyleType()) {
            case PLAIN -> loanProductProperty.setType(LoanProductPropertyType.LOAN_PRODUCT_PROPERTY_TYPE_PLAIN);
            case PROMINENT -> loanProductProperty.setType(LoanProductPropertyType.LOAN_PRODUCT_PROPERTY_TYPE_PROMINENT);
        }
        switch (productProperty.getValueType()) {
            case FIXED -> loanProductProperty.setValue(productProperty.getValue());
            case INTEREST -> setLoanProductPropertyValueForInterestType(loanProductProperty, productStatusDto.getInterestRate(), productProperty.getValue());
        }
        return loanProductProperty.build();
    }

    private String getProductActionUri(Product product, boolean isWhiteList) {
        String productUri;
        if (isWhiteList) {
            productUri = Optional.ofNullable(product.getActionUri())
                    .orElseGet(() -> bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.DEFAULT_WHITE_LIST_PRODUCT_ACTION_URI).getStringValue());
        } else {
            productUri = Optional.ofNullable(product.getActionUri())
                    .orElseGet(() -> bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.DEFAULT_GRAY_LIST_PRODUCT_ACTION_URI).getStringValue());
        }
        productUri = GlobalSystemConstant.BASE_ACTION_URI.concat(productUri);

        return placeHolderUtil.render(productUri, Map.of("product", product));
    }

}
