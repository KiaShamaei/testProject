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
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.dto.ActionButton;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.CreditEngineReason;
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
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CompletedCreditStateAdapterStrategyImpl implements CreditStateAdapterStrategy {
    final HintMapper hintMapper;
    final ActionButtonMapper actionButtonMapper;
    final ProductCreditStateMapper productCreditStateMapper;
    final ImageAssetFactory imageAssetFactory;
    final ProtoMapperUtil protoMapperUtil;
    final HintProfileService hintProfileService;
    final HintManagementService hintManagementService;
    static final List<HintKey> keys = List.of(HintKey.COMPLETED_SETTLEMENT_LOAN_BY_GOOD_CUSTOMER,
        HintKey.COMPLETED_STEP_PASS, HintKey.COMPLETED_VIP, HintKey.COMPLETED_PENDING_WHITE_LIST, HintKey.CREDIT_STATE_VIP_TITLE);
    final GlobalAppInfo globalAppInfo;
    final Set<CreditEngineReason> eligibleReasonsForAchievementSetting = Set.of(CreditEngineReason.PENDING_WHITELIST, CreditEngineReason.STEP_PASS);
    final Set<CreditEngineReason> waitingForActivationBadgeReasons = Set.of(CreditEngineReason.PENDING_WHITELIST);
    final Set<CreditEngineReason> activeBadgeReasons = Set.of(CreditEngineReason.STEP_PASS, CreditEngineReason.VIP, CreditEngineReason.SETTLEMENT_LOAN_BY_GOOD_CUSTOMER);

    @Override
    public LoanProductCreditStateAchievement adapt(LoanConditionSectionAdapterDTO dto) {
        CreditStateDTO creditStateDTO = (CreditStateDTO) dto.getObject();
        CreditEngineResponseDto creditState = (CreditEngineResponseDto) dto.getBundle().get(ConditionSectionBundle.CREDIT_STATE);
        ProductStatusDto productStatusDto = (ProductStatusDto) dto.getBundle().get(ConditionSectionBundle.PRODUCT);
        ConditionTemplate.State templateState = (ConditionTemplate.State) dto.getBundle().get(ConditionSectionBundle.TEMPLATE_STATE);
        CustomerProductDetailDTO customerProductDetailDTO = (CustomerProductDetailDTO) dto.getBundle().get(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS);
        LoanProductCreditStateAchievement.Builder creditStateBuilder = LoanProductCreditStateAchievement.newBuilder();
        CreditEngineReason creditEngineReason = CreditEngineReason.of(creditState.getState().getReason());
        log.info("Setting badge status in CompleteCreditStateAdapter for product {}", productStatusDto.getCode());
        setBadgeStatus(creditState.getState(), productStatusDto.getCode(), creditStateBuilder, customerProductDetailDTO);

        log.info("Setting credit steps in CompleteCreditStateAdapter for product {}", productStatusDto.getCode());
        if (eligibleReasonsForAchievementSetting.contains(creditEngineReason)) {
            productCreditStateMapper.toLoanProductCreditStateAchievement(creditStateBuilder, creditState);
        }
        HintProductFilterDto hintProductFilterDto = hintMapper.toHintProductFilterDto(customerProductDetailDTO);
        List<Hint> hints = hintManagementService.getHintsByProductFilterAndKeysInAndPagesIn(hintProductFilterDto, keys,
            List.of(Hint.Page.CONDITION_PAGE));
        log.info("Setting title in CompleteCreditStateAdapter for product {}", productStatusDto.getCode());
        setTitle(creditStateDTO, creditStateBuilder, creditState, hints);

        log.info("Setting hints in CompleteCreditStateAdapter for product {}", productStatusDto.getCode());
        setHints(productStatusDto, hints, creditState, creditStateBuilder, customerProductDetailDTO);

        log.info("Setting action buttons in CompleteCreditStateAdapter for product {}", productStatusDto.getCode());
        setActionButtons(templateState, creditStateDTO, creditState, productStatusDto, creditStateBuilder, customerProductDetailDTO);

        log.info("Setting available amount description in CompleteCreditStateAdapter for product {}", productStatusDto.getCode());
        creditStateBuilder.setAvailableAmountDescription(creditStateDTO.getAvailableAmountDescription());

        log.info("Setting available amount in CompleteCreditStateAdapter for product {}", productStatusDto.getCode());
        creditStateBuilder.setAvailableAmount(customerProductDetailDTO.isWhiteList() ? protoMapperUtil.mapAmount(productStatusDto.getMaxAmount()) : protoMapperUtil.mapAmount(creditState.getAvailableAmount()));

        log.info("Setting icon in CompleteCreditStateAdapter for product {}", productStatusDto.getCode());
        setIcon(productStatusDto.getCode(), customerProductDetailDTO, creditStateBuilder);

        return creditStateBuilder.build();
    }

    @Override
    public CreditStateStrategyName getStrategy() {
        return CreditStateStrategyName.COMPLETED;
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

    private void setTitle(CreditStateDTO creditStateDTO, LoanProductCreditStateAchievement.Builder creditStateBuilder, CreditEngineResponseDto creditState, List<Hint> hints) {
        CreditEngineReason creditEngineReason = CreditEngineReason.of(creditState.getState().getReason());
        // this case already doesn't run, but may gray-list and white-list checking order change
        if (creditEngineReason.equals(CreditEngineReason.VIP)) {
            hints.stream().filter(hint -> hint.getKey().equals(HintKey.CREDIT_STATE_VIP_TITLE)).findFirst()
                .ifPresent(hint -> creditStateBuilder.setTitle(hint.getMessage()));
        } else {
            creditStateBuilder.setTitle(creditStateDTO.getTitle().formatted(NumberUtil.convertNumberToText(creditState.getMaxLevelAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE))));
        }
    }

    private void setBadgeStatus(CreditStateScoreDto state, String productCode, LoanProductCreditStateAchievement.Builder creditStateBuilder, CustomerProductDetailDTO customerProductDetailDTO) {
        CreditEngineReason creditEngineReason = CreditEngineReason.of(state.getReason());
        if (activeBadgeReasons.contains(creditEngineReason) || customerProductDetailDTO.isWhiteList()) {
            creditStateBuilder.setBadgeStatus(LoanBadgeStatus.newBuilder()
                .setText(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_ACTIVE))
                .setScoreStatus(productCreditStateMapper.mapLoanProductCreditStateBadgeStatus(state, customerProductDetailDTO.isWhiteList()))
                .build());
        } else if (waitingForActivationBadgeReasons.contains(creditEngineReason)) {
            creditStateBuilder.setBadgeStatus(LoanBadgeStatus.newBuilder()
                .setText(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_WAITING_FOR_ACTIVATION))
                .setScoreStatus(productCreditStateMapper.mapLoanProductCreditStateBadgeStatus(state, customerProductDetailDTO.isWhiteList()))
                .build());
        } else {
            log.info("setting badge is ignored, product code: {}, status: {}, reason: {}", productCode, state.getStatus(), state.getReason());
        }
    }

    private void setActionButtons(ConditionTemplate.State templateState, CreditStateDTO creditStateDTO, CreditEngineResponseDto creditState, ProductStatusDto productStatusDto, LoanProductCreditStateAchievement.Builder creditStateBuilder, CustomerProductDetailDTO customerProductDetailDTO) {
        if (Objects.isNull(creditStateDTO.getActionButtons()) || creditStateDTO.getActionButtons().isEmpty()) {
            log.info("Setting action buttons is ignored in CompleteCreditStateAdapter, state={}, reason={}", creditState.getState(), creditState.getState().getReason());
            return;
        }
        // In here we know that we have two ActionButtons, and we must disable them in some cases
        if ((templateState.equals(ConditionTemplate.State.WHITE_LIST_FIRST_STEP)
            || templateState.equals(ConditionTemplate.State.WHITE_LIST_NEXT_STEP))
            && (creditStateDTO.getActionButtons().size() > 1)) {
            if (!CreditEngineReason.PENDING_WHITELIST.getReason().equals(creditState.getState().getReason()) || customerProductDetailDTO.isWhiteList()) {
                ActionButton requestButton = creditStateDTO.getActionButtons().get(0);
                creditStateBuilder.addActionButtons(actionButtonMapper.toActionButton(requestButton));
            }

            if (productStatusDto.getMaxAmount().equals(creditState.getAvailableAmount()) && creditState.getAllocationCount() >= 1 &&
                !CreditEngineReason.VIP.getReason().equals(creditState.getState().getReason())) {
                log.info("higher amount action button setting is ignored for product {}", productStatusDto.getCode());
            } else {
                ActionButton moreAmountGuideButton = creditStateDTO.getActionButtons().get(1);
                creditStateBuilder.addActionButtons(actionButtonMapper.toActionButton(moreAmountGuideButton));
            }
        } else {
            creditStateDTO.getActionButtons().forEach(actionButton -> creditStateBuilder.addActionButtons(actionButtonMapper.toActionButton(actionButton)));
        }
    }

    private void setHints(ProductStatusDto productStatusDto, List<Hint> hints, CreditEngineResponseDto creditState, LoanProductCreditStateAchievement.Builder creditStateBuilder, CustomerProductDetailDTO customerProductDetailDTO) {
        AtomicReference<HintKey> hintKey = new AtomicReference<>(hintMapper.mapToHintType(creditState.getState()));
        if (customerProductDetailDTO.isWhiteList() && hintKey.get().equals(HintKey.COMPLETED_PENDING_WHITE_LIST)) {
            hintKey.set(HintKey.COMPLETED_STEP_PASS);
        }
        hints = hints.stream().filter(hint -> hintKey.get().equals(hint.getKey())).toList();

        hints.forEach(hint -> {
            List<HintPlaceHoldersEnum> hintPlaceHolders = hintProfileService.getHintParameters(hint);
            HintDto hintDto = hintMapper.mapToHintDtoAndSetPlaceHolders(hint, Optional.of(productStatusDto), Optional.of(creditState), hintPlaceHolders);
            creditStateBuilder.addHints(hintMapper.mapLoanHint(hintDto));
        });
    }
}
