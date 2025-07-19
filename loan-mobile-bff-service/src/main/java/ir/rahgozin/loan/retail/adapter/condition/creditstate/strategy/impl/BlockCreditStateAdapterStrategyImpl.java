package ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.impl;

import com.blubank.commons.types.util.NumberUtil;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.CreditStateAdapterStrategy;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.CreditStateStrategyName;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.adapter.creditstate.mapper.ProductCreditStateMapper;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditStateScoreDto;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.CreditEngineReason;
import ir.rahgozin.loan.retail.model.enumuration.HintKey;
import ir.rahgozin.loan.retail.model.enumuration.HintPlaceHoldersEnum;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.model.mapper.ActionButtonMapper;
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
import java.util.Set;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BlockCreditStateAdapterStrategyImpl implements CreditStateAdapterStrategy {
    final HintMapper hintMapper;
    final ActionButtonMapper actionButtonMapper;
    final ProductCreditStateMapper productCreditStateMapper;
    final ImageAssetFactory imageAssetFactory;
    final HintProfileService hintProfileService;
    final HintManagementService hintManagementService;
    final GlobalAppInfo globalAppInfo;
    final Set<CreditEngineReason> eligibleReasonsForBadgeSetting = Set.of(CreditEngineReason.WHITELIST_LOAN, CreditEngineReason.IN_PROGRESS_LOAN,
        CreditEngineReason.OPEN_LOAN);
    final Set<CreditEngineReason> notEligibleReasonsForTitleSetting = Set.of(CreditEngineReason.BAD_USER, CreditEngineReason.BLACK_LIST);

    @Override
    public LoanProductCreditStateAchievement adapt(LoanConditionSectionAdapterDTO dto) {
        CreditStateDTO creditStateDTO = (CreditStateDTO) dto.getObject();
        CreditEngineResponseDto creditState = (CreditEngineResponseDto) dto.getBundle().get(ConditionSectionBundle.CREDIT_STATE);
        ProductStatusDto productStatusDto = (ProductStatusDto) dto.getBundle().get(ConditionSectionBundle.PRODUCT);
        CustomerProductDetailDTO customerProductDetailDTO = (CustomerProductDetailDTO) dto.getBundle().get(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS);

        LoanProductCreditStateAchievement.Builder creditStateBuilder = LoanProductCreditStateAchievement.newBuilder();

        log.info("Setting badge status in BlockCreditStateAdapter for product {}", productStatusDto.getCode());
        setBadgeStatus(creditState.getState(), creditStateBuilder, customerProductDetailDTO);

        log.info("Setting title in BlockCreditStateAdapter for product {}", productStatusDto.getCode());
        setTitle(creditStateDTO, creditStateBuilder, creditState);

        log.info("Setting hints in BlockCreditStateAdapter for product {}", productStatusDto.getCode());
        setHints(productStatusDto, customerProductDetailDTO, creditState, creditStateBuilder);

        log.info("Setting action buttons in BlockCreditStateAdapter for product {}", productStatusDto.getCode());
        setActionButtons(creditStateDTO, creditState, creditStateBuilder);

        ImageAsset imageAsset = imageAssetFactory.createImagePath(globalAppInfo
            .getGrayListProductImagePath().concat(productStatusDto.getCode()), productStatusDto.getCode());
        creditStateBuilder.setIcon(imageAsset);

        return creditStateBuilder.build();
    }

    @Override
    public CreditStateStrategyName getStrategy() {
        return CreditStateStrategyName.BLOCK;
    }


    private void setBadgeStatus(CreditStateScoreDto state, LoanProductCreditStateAchievement.Builder creditStateBuilder, CustomerProductDetailDTO customerProductDetailDTO) {
        CreditEngineReason creditEngineReason = CreditEngineReason.of(state.getReason());
        LoanBadgeStatus.Builder badgeBuilder = LoanBadgeStatus.newBuilder()
            .setScoreStatus(productCreditStateMapper.mapLoanProductCreditStateBadgeStatus(state, customerProductDetailDTO.isWhiteList()));
        if (eligibleReasonsForBadgeSetting.contains(creditEngineReason)) {
            String text = MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_INACTIVE);
            badgeBuilder.setText(text);
        } else {
            log.info("Setting badge text is ignored in BlockCreditStateAdapter, state={}, reason={}", state.getStatus(), state.getReason());
        }
        creditStateBuilder.setBadgeStatus(badgeBuilder.build());
    }

    private void setTitle(CreditStateDTO creditStateDTO, LoanProductCreditStateAchievement.Builder creditStateBuilder, CreditEngineResponseDto creditState) {
        CreditEngineReason creditEngineReason = CreditEngineReason.of(creditState.getState().getReason());
        if (!notEligibleReasonsForTitleSetting.contains(creditEngineReason)) {
            creditStateBuilder.setTitle(creditStateDTO.getTitle().formatted(NumberUtil.convertNumberToText(creditState.getMaxLevelAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE))));
        } else {
            log.info("Setting title is ignored in BlockCreditStateAdapter, state={}, reason={}", creditState.getState(), creditState.getState().getReason());
        }
    }

    private void setActionButtons(CreditStateDTO creditStateDTO, CreditEngineResponseDto creditState, LoanProductCreditStateAchievement.Builder creditStateBuilder) {
        if (Objects.isNull(creditStateDTO.getActionButtons()) || creditStateDTO.getActionButtons().isEmpty()) {
            log.info("Setting action buttons is ignored in BlockCreditStateAdapter, state={}, reason={}", creditState.getState(), creditState.getState().getReason());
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
