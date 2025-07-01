package ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.impl;

import com.blubank.commons.types.util.NumberUtil;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.CreditStateAdapterStrategy;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.CreditStateStrategyName;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.adapter.creditstate.mapper.ProductCreditStateMapper;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.HintKey;
import ir.rahgozin.loan.retail.model.enumuration.HintPlaceHoldersEnum;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.model.mapper.ActionButtonMapper;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.dto.CreditStateDTO;
import ir.rahgozin.loan.retail.service.condition.dto.CustomerProductDetailDTO;
import ir.rahgozin.loan.retail.service.hint.HintManagementService;
import ir.rahgozin.loan.retail.service.hint.HintProfileService;
import ir.rahgozin.loan.retail.service.hint.dto.HintDto;
import ir.rahgozin.loan.retail.service.hint.dto.HintProductFilterDto;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanBadgeStatus;
import solutions.saman.bluebank.LoanProductCreditStateAchievement;
import solutions.saman.presentation.ImageAsset;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InProgressCreditStateAdapterStrategyImpl implements CreditStateAdapterStrategy {
    final HintMapper hintMapper;
    final ActionButtonMapper actionButtonMapper;
    final ProductCreditStateMapper productCreditStateMapper;
    final ImageAssetFactory imageAssetFactory;
    final ProtoMapperUtil protoMapperUtil;
    final HintProfileService hintProfileService;
    final HintManagementService hintManagementService;
    final GlobalAppInfo globalAppInfo;

    @Override
    public LoanProductCreditStateAchievement adapt(LoanConditionSectionAdapterDTO dto) {
        CreditStateDTO creditStateDTO = (CreditStateDTO) dto.getObject();
        CreditEngineResponseDto creditState = (CreditEngineResponseDto) dto.getBundle().get(ConditionSectionBundle.CREDIT_STATE);
        ProductStatusDto productStatusDto = (ProductStatusDto) dto.getBundle().get(ConditionSectionBundle.PRODUCT);
        ConditionTemplate.State templateState = (ConditionTemplate.State) dto.getBundle().get(ConditionSectionBundle.TEMPLATE_STATE);
        CustomerProductDetailDTO customerProductDetailDTO = (CustomerProductDetailDTO) dto.getBundle().get(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS);

        LoanProductCreditStateAchievement.Builder creditStateBuilder = LoanProductCreditStateAchievement.newBuilder();

        log.info("Setting badge status in InProgressCreditStateAdapter for product {}", productStatusDto.getCode());
        creditStateBuilder.setBadgeStatus(LoanBadgeStatus.newBuilder()
            .setText(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_INACTIVE))
            .setScoreStatus(productCreditStateMapper.mapLoanProductCreditStateBadgeStatus(creditState.getState(), customerProductDetailDTO.isWhiteList()))
            .build());

        log.info("Setting credit steps in InProgressCreditStateAdapter for product {}", productStatusDto.getCode());
        if (!templateState.equals(ConditionTemplate.State.GRAY_LIST_NEXT_STEP)) {
            productCreditStateMapper.toLoanProductCreditStateAchievement(creditStateBuilder, creditState);
        }

        log.info("Setting title in InProgressCreditStateAdapter for product {}", productStatusDto.getCode());
        creditStateBuilder.setTitle(creditStateDTO.getTitle().formatted(NumberUtil.convertNumberToText(creditState.getMaxLevelAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE))));

        log.info("Setting hints in InProgressCreditStateAdapter for product {}", productStatusDto.getCode());
        setHints(productStatusDto, customerProductDetailDTO, creditState, creditStateBuilder);

        log.info("Setting action buttons in InProgressCreditStateAdapter for product {}", productStatusDto.getCode());
        setActionButtons(creditStateDTO, creditState, creditStateBuilder);

        log.info("Setting available amount description in InProgressCreditStateAdapter for product {}", productStatusDto.getCode());
        creditStateBuilder.setAvailableAmountDescription(creditStateDTO.getAvailableAmountDescription());

        log.info("Setting available amount in InProgressCreditStateAdapter for product {}", productStatusDto.getCode());
        Optional.ofNullable(creditState.getAvailableAmount())
            .ifPresent(availableAmount -> creditStateBuilder.setAvailableAmount(protoMapperUtil.mapAmount(availableAmount)));

        ImageAsset imageAsset = imageAssetFactory.createImagePath(globalAppInfo
            .getGrayListProductImagePath().concat(productStatusDto.getCode()), productStatusDto.getCode());
        creditStateBuilder.setIcon(imageAsset);

        return creditStateBuilder.build();
    }

    @Override
    public CreditStateStrategyName getStrategy() {
        return CreditStateStrategyName.IN_PROGRESS;
    }

    private void setActionButtons(CreditStateDTO creditStateDTO, CreditEngineResponseDto creditState, LoanProductCreditStateAchievement.Builder creditStateBuilder) {
        if (Objects.isNull(creditStateDTO.getActionButtons()) || creditStateDTO.getActionButtons().isEmpty()) {
            log.info("Setting action buttons is ignored in InProgressCreditStateAdapter, state={}, reason={}", creditState.getState(), creditState.getState().getReason());
            return;
        }
        creditStateDTO.getActionButtons().forEach(actionButton -> creditStateBuilder.addActionButtons(actionButtonMapper.toActionButton(actionButton)));
    }

    private void setHints(ProductStatusDto productStatusDto, CustomerProductDetailDTO customerProductDetailDTO, CreditEngineResponseDto creditState, LoanProductCreditStateAchievement.Builder creditStateBuilder) {
        HintKey hintKey = hintMapper.mapToHintType(creditState.getState());
        HintProductFilterDto hintProductFilterDto = hintMapper.toHintProductFilterDto(customerProductDetailDTO);
        List<Hint> hints = hintManagementService.getHintsByProductFilterAndKeysInAndPagesIn(hintProductFilterDto, List.of(hintKey), List.of(Hint.Page.CONDITION_PAGE));

        hints.forEach(hint -> {
            List<HintPlaceHoldersEnum> hintPlaceHolders = hintProfileService.getHintParameters(hint);
            HintDto hintDto = hintMapper.mapToHintDtoAndSetPlaceHolders(hint, Optional.of(productStatusDto), Optional.of(creditState), hintPlaceHolders);
            creditStateBuilder.addHints(hintMapper.mapLoanHint(hintDto));
        });
    }
}
