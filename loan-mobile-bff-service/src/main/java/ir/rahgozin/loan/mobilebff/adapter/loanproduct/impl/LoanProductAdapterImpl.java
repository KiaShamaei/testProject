package ir.rahgozin.loan.mobilebff.adapter.loanproduct.impl;

import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.loaninterface.onboarding.dto.ProductStatusDto;
import ir.rahgozin.loan.loaninterface.onboarding.enumeration.ProductAvailabilityStatus;
import ir.rahgozin.loan.mobilebff.adapter.loanproduct.LoanProductAdapter;
import ir.rahgozin.loan.mobilebff.adapter.loanproduct.mapper.LoanProductMapper;
import ir.rahgozin.loan.mobilebff.entity.Hint;
import ir.rahgozin.loan.mobilebff.entity.Product;
import ir.rahgozin.loan.mobilebff.entity.ProductProperty;
import ir.rahgozin.loan.mobilebff.model.ProductHint;
import ir.rahgozin.loan.mobilebff.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.HintTypeEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.MessageKey;
import ir.rahgozin.loan.mobilebff.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.mobilebff.service.hint.HintProfileService;
import ir.rahgozin.loan.mobilebff.service.product.ProductService;
import ir.rahgozin.loan.mobilebff.utils.MessageUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.bluebank.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

@Log4j2
@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanProductAdapterImpl implements LoanProductAdapter {
    final LoanProductMapper loanProductBuilderMapper;
    final BFFConfigurationService bffConfigurationService;
    final ProductService productService;

    @Override
    public Optional<LoanProduct> adaptLoanProduct(ProductStatusDto productStatusDto, Product product, String appVersion) {
        if (BigDecimalUtils.isLessThanOrEqual(Optional.ofNullable(productStatusDto.getMaxAmount()).orElse(BigDecimal.ZERO), BigDecimal.ZERO)) {
            return Optional.empty();
        }
        String minRequiredVersion = productService.getMinSupportedVersion(product.getCode());
        String productBannerImagePath = bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.PRODUCT_CARD_IMAGE_PATH).getStringValue();
        LoanProduct.Builder loanProductBuilder = loanProductBuilderMapper.toLoanProduct(productStatusDto).toBuilder();
        setLoanProductImage(loanProductBuilder, productStatusDto.getProductStatus(), productBannerImagePath, productStatusDto.getCode());
        addLoanProductProperties(product, loanProductBuilder, productStatusDto, appVersion, minRequiredVersion);

        setProductAlert(loanProductBuilder, appVersion, minRequiredVersion);
        setProductHint(loanProductBuilder, productStatusDto.getCode());
        LoanProductAction loanProductAction = buildLoanProductAction(productStatusDto.getProductStatus(), appVersion, minRequiredVersion);
        loanProductBuilder.setAction(loanProductAction);
        return Optional.of(loanProductBuilder.build());
    }

    private LoanProductAction buildLoanProductAction(ProductAvailabilityStatus productAvailabilityStatus, String appVersion, String minSupportedVersion) {
        boolean isEnabled = false;
        String updateRequiredActionTitle = bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.UPDATE_REQUIRED_ACTION_TITLE).getStringValue();
        String availableProductActionTitle = bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.PRODUCT_AVAILABLE_CARD_ACTION_TITLE).getStringValue();
        String notAvailableProductActionTitle = bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.PRODUCT_NOT_AVAILABLE_CARD_ACTION_TITLE).getStringValue();

        String title = null;
        switch (productAvailabilityStatus) {
            case AVAILABLE -> {
                isEnabled = true;
                if (isUpdateNeeded(appVersion, minSupportedVersion)) {
                    log.warn("update required");
                    title = updateRequiredActionTitle;
                } else {
                    title = availableProductActionTitle;
                }
            }
            case NOT_AVAILABLE -> {
                title = notAvailableProductActionTitle;
            }
        }
        return LoanProductAction.newBuilder()
            .setTitle(title)
            .setEnabled(isEnabled).build();
//        TODO: handle errorMessage
//            setErrorMessage(errorMessage);
    }


    private void setLoanProductPropertyValueForInterestType(LoanProductProperty.Builder loanProductProperty, BigDecimal interestRate, String originalValue) {
        List<String> placeHolders = new ArrayList<>();
        placeHolders.add(interestRate.toString());
        loanProductProperty.setValue(String.format(originalValue, placeHolders.toArray()));
    }

    private void setProductAlert(LoanProduct.Builder loanProductBuilder, String appVersion, String minRequiredVersion) {
        if (isUpdateNeeded(appVersion, minRequiredVersion)) {
            log.warn("update required");
            loanProductBuilder.setAlert(
                LoanAlert.newBuilder()
                    .setMessage(MessageUtil.getMessage(MessageKey.PRODUCT_REQUIRED_UPDATE))
                    .setLevel(LoanAlertLevel.LOAN_ALERT_LEVEL_WARNING)
                    .build()
            );
        }
    }

    private void setProductHint(LoanProduct.Builder loanProductBuilder, String productCode) {
        List<Hint> productHints = productService.getProductHints(productCode);
        productHints.stream()
            .filter(hint -> hint.getType().equals(HintTypeEnum.HOME_PAGE)).findFirst().ifPresent(hint -> {
                    loanProductBuilder.setHint(loanProductBuilderMapper.mapLoanHint(hint));
            });
    }

    private boolean isUpdateNeeded(String appVersion, String minRequiredVersion) {
        if (Objects.isNull(minRequiredVersion)) {
            return false;
        }
        List<String> appVersionParts = List.of(appVersion.split("\\."));
        List<String> minRequiredVersionParts = List.of(minRequiredVersion.split("\\."));
        return (Integer.parseInt(appVersionParts.get(0)) < Integer.parseInt(minRequiredVersionParts.get(0))) || (Integer.parseInt(appVersionParts.get(1)) < Integer.parseInt(minRequiredVersionParts.get(1)));
    }

    private void addLoanProductProperties(Product product, LoanProduct.Builder loanProductBuilder, ProductStatusDto productStatusDto,
                                          String appVersion, String minRequiredVersion) {
        if (!isUpdateNeeded(appVersion, minRequiredVersion)) {
            product.getProperties().forEach(productProperty -> {
                LoanProductProperty.Builder loanProductProperty = LoanProductProperty.newBuilder();
                loanProductBuilder.addProperties(initializeLoanProductPropertyByType(loanProductProperty, productProperty, productStatusDto));
            });
        }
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

    private void setLoanProductImage(LoanProduct.Builder loanProductBuilder, ProductAvailabilityStatus productAvailabilityStatus,
                                     String cardPath, String productCode) {
        String bucketName = "/";
        switch (productAvailabilityStatus) {
            case AVAILABLE -> bucketName += "white-list";
            case NOT_AVAILABLE -> bucketName += "gray-list";
        }
        loanProductBuilderMapper.updateLoanProductBuilder(loanProductBuilder, cardPath.concat(bucketName), productCode);
    }
}
