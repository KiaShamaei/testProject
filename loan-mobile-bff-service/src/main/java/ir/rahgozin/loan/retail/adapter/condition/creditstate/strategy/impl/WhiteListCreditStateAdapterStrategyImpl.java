package ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.impl;

import com.blubank.commons.types.util.NumberUtil;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.CreditStateAdapterStrategy;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.CreditStateStrategyName;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.model.mapper.ActionButtonMapper;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.dto.CreditStateDTO;
import ir.rahgozin.loan.retail.service.condition.dto.CustomerProductDetailDTO;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanBadgeStatus;
import solutions.saman.bluebank.LoanProductCreditStateAchievement;
import solutions.saman.bluebank.LoanProductCreditStateBadgeStatus;
import solutions.saman.presentation.ImageAsset;

import java.util.Optional;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WhiteListCreditStateAdapterStrategyImpl implements CreditStateAdapterStrategy {
    final ActionButtonMapper actionButtonMapper;
    final ImageAssetFactory imageAssetFactory;
    final GlobalAppInfo globalAppInfo;

    @Override
    public CreditStateStrategyName getStrategy() {
        return CreditStateStrategyName.WHITE_LIST;
    }

    @Override
    public LoanProductCreditStateAchievement adapt(LoanConditionSectionAdapterDTO dto) {
        CreditStateDTO creditStateDTO = (CreditStateDTO) dto.getObject();
        CustomerProductDetailDTO customerProductDetailDTO = (CustomerProductDetailDTO) dto.getBundle().get(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS);
        ProductStatusDto productStatusDto = (ProductStatusDto) dto.getBundle().get(ConditionSectionBundle.PRODUCT);
        LoanProductCreditStateAchievement.Builder creditStateBuilder = LoanProductCreditStateAchievement.newBuilder();

        log.info("Setting title in WhiteListCreditStateAdapter for product {}", productStatusDto.getCode());
        creditStateBuilder.setTitle(creditStateDTO.getTitle()
                .formatted(NumberUtil.convertNumberToText(productStatusDto.getMaxAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE))));

        log.info("Setting action buttons in WhiteListCreditStateAdapter for product {}", productStatusDto.getCode());
        Optional.ofNullable(creditStateDTO.getActionButtons())
                .ifPresent(actionButtons -> {
                    log.info("Setting action buttons in WhiteListCreditStateAdapter for product {}", productStatusDto.getCode());
                    actionButtons.forEach(actionButton -> creditStateBuilder.addActionButtons(actionButtonMapper.toActionButton(actionButton)));
                });

        log.info("Setting icon in WhiteListCreditStateAdapter for product {}", productStatusDto.getCode());
        setIcon(productStatusDto.getCode(), customerProductDetailDTO, creditStateBuilder);

        log.info("Setting badge status in WhiteListCreditStateAdapter for product {}", productStatusDto.getCode());
        setBadgeStatus(customerProductDetailDTO, creditStateBuilder);

        return creditStateBuilder.build();
    }

    private void setIcon(String productCode, CustomerProductDetailDTO customerProductDetailDTO, LoanProductCreditStateAchievement.Builder creditStateBuilder) {
        ImageAsset imageAsset;
        if (customerProductDetailDTO.isGrayList()) {
            imageAsset = imageAssetFactory.createImagePath(globalAppInfo
                    .getGrayListProductImagePath().concat(productCode), productCode);
        } else {
            imageAsset = imageAssetFactory.createImagePath(globalAppInfo
                    .getWhiteListProductImagePath().concat(productCode), productCode);
        }
        creditStateBuilder.setIcon(imageAsset);
    }

    private void setBadgeStatus(CustomerProductDetailDTO customerProductDetailDTO, LoanProductCreditStateAchievement.Builder creditStateBuilder) {
        if (customerProductDetailDTO.isWhiteList()) {
            creditStateBuilder.setBadgeStatus(LoanBadgeStatus.newBuilder()
                    .setText(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_ACTIVE))
                    .setScoreStatus(LoanProductCreditStateBadgeStatus.LOAN_PRODUCT_CREDIT_STATE_BADGE_STATUS_COMPLETED)
                    .build());
        } else {
            creditStateBuilder.setBadgeStatus(LoanBadgeStatus.newBuilder()
                    .setText(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_INACTIVE))
                    .setScoreStatus(LoanProductCreditStateBadgeStatus.LOAN_PRODUCT_CREDIT_STATE_BADGE_STATUS_INACTIVE)
                    .build());
        }
    }
}
