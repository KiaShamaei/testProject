package ir.rahgozin.loan.mobilebff.mapper.loanproduct.impl;

import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.loaninterface.onboarding.dto.ProductStatusDto;
import ir.rahgozin.loan.loaninterface.onboarding.enumeration.ProductAvailabilityStatus;
import ir.rahgozin.loan.mobilebff.mapper.loanproduct.LoanProductBuilder;
import ir.rahgozin.loan.mobilebff.mapper.loanproduct.mapper.LoanProductMapper;
import ir.rahgozin.loan.mobilebff.model.entity.Product;
import ir.rahgozin.loan.mobilebff.model.entity.ProductProperty;
import ir.rahgozin.loan.mobilebff.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.mobilebff.service.BFFConfigurationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.bluebank.LoanProduct;
import solutions.saman.bluebank.LoanProductAction;
import solutions.saman.bluebank.LoanProductProperty;
import solutions.saman.bluebank.LoanProductPropertyType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Log4j2
@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanProductBuilderImpl implements LoanProductBuilder {
    final LoanProductMapper loanProductBuilderMapper;
    final BFFConfigurationService bffConfigurationService;

    public LoanProduct buildLoanProduct(ProductStatusDto productStatusDto, Product product) {
        String productBannerImagePath = bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.PRODUCT_CARD_IMAGE_PATH).getStringValue();
        LoanProduct.Builder loanProductBuilder = loanProductBuilderMapper.toLoanProduct(productStatusDto, productBannerImagePath,
            productStatusDto.getCode()).toBuilder();

        product.getProperties().forEach(productProperty -> {
            LoanProductProperty.Builder loanProductProperty = LoanProductProperty.newBuilder();
            loanProductBuilder.addProperties(initializeLoanProductPropertyByType(loanProductProperty, productProperty, productStatusDto));
        });

        LoanProductAction loanProductAction = buildLoanProductAction(productStatusDto.getProductStatus(), Optional.ofNullable(productStatusDto.getMaxAmount()));
        loanProductBuilder.setAction(loanProductAction);
        return loanProductBuilder.build();
    }

    private LoanProductAction buildLoanProductAction(ProductAvailabilityStatus productAvailabilityStatus, Optional<BigDecimal> maximumAmount) {
        boolean isEnabled = false;
        String availableProductActionTitle = bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.PRODUCT_AVAILABLE_CARD_ACTION_TITLE).getStringValue();
        String availableProductWithZeroMaxAmountActionTitle = bffConfigurationService.
            getGeneralConfig(BFFConfigurationEnum.PRODUCT_AVAILABLE_CARD_WITH_ZERO_MAX_AMOUNT_ACTION_TITLE).getStringValue();
        String notAvailableProductActionTitle = bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.PRODUCT_NOT_AVAILABLE_CARD_ACTION_TITLE).getStringValue();

        String title = null;
        switch (productAvailabilityStatus) {
            case AVAILABLE -> {
                isEnabled = true;
                title = BigDecimalUtils.isLessThanOrEqual(maximumAmount.orElse(BigDecimal.ZERO), BigDecimal.ZERO) ? availableProductWithZeroMaxAmountActionTitle :
                    availableProductActionTitle;
            }
            case NOT_AVAILABLE -> {
                isEnabled = false;
                title = notAvailableProductActionTitle;
            }
        }
        return LoanProductAction.newBuilder()
            .setTitle(title)
            .setEnabled(isEnabled).build();
//        TODO: handle errorMessage
//            setErrorMessage(errorMessage);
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

    private void setLoanProductPropertyValueForInterestType(LoanProductProperty.Builder loanProductProperty, BigDecimal interestRate, String originalValue) {
        List<String> placeHolders = new ArrayList<>();
        placeHolders.add(interestRate.toString());
        loanProductProperty.setValue(String.format(originalValue, placeHolders.toArray()));
    }

}
