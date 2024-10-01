package ir.rahgozin.loan.retail.adapter.creditstate.impl;

import ir.rahgozin.loan.retail.adapter.creditstate.ProductCreditStateAdapter;
import ir.rahgozin.loan.retail.adapter.creditstate.mapper.ProductCreditStateMapper;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditStateScoreDto;
import ir.rahgozin.loan.retail.infrastructure.constants.ConditionConstant;
import ir.rahgozin.loan.retail.infrastructure.constants.MessageConstant;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.enumuration.HintPage;
import ir.rahgozin.loan.retail.model.enumuration.HintTypeEnum;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.service.creditstate.dto.CreditMessageTemplateDto;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapper;
import ir.rahgozin.loan.retail.service.product.ProductService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.bluebank.LoanBadgeStatus;
import solutions.saman.bluebank.LoanProductCreditStateAchievement;
import solutions.saman.bluebank.LoanProductCreditStateBadgeStatus;
import solutions.saman.bluebank.LoanProductCreditStateInform;
import solutions.saman.presentation.ImageAsset;

import java.util.List;
import java.util.Optional;


/**
 * @deprecated
 * This class is deprecated and a new condition section created instead it.
 */
@Deprecated
@Log4j2
@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductCreditStateAdapterImpl implements ProductCreditStateAdapter {
    final ImageAssetFactory imageAssetFactory;
    final GlobalAppInfo globalAppInfo;
    final ProtoMapperUtil protoMapperUtil;
    final ProductCreditStateMapper productCreditStateMapper;
    final ProductService productService;
    final HintMapper hintMapper;

    @Override
    public LoanProductCreditStateAchievement buildLoanProductCreditStateAchievement(CreditEngineResponseDto responseDto, String productCode) {
        LoanProductCreditStateAchievement.Builder loanProductCreditStateAchievementBuilder = LoanProductCreditStateAchievement.newBuilder();
        setCreditStateHint(loanProductCreditStateAchievementBuilder, productCode, responseDto.getState().getReason());
        setBadge(loanProductCreditStateAchievementBuilder, responseDto.getState());
        productCreditStateMapper.toLoanProductCreditStateAchievement(loanProductCreditStateAchievementBuilder, responseDto);
        return loanProductCreditStateAchievementBuilder
                .setDescription(createMessage(responseDto.getState().getStatus().toString(), responseDto.getState().getReason(), MessageConstant.DESCRIPTION))
                .setAvailableAmount(protoMapperUtil.mapAmount(responseDto.getAvailableAmount()))
                .build();
    }

    @Override
    public LoanProductCreditStateInform buildLoanProductCreditStateInform(CreditEngineResponseDto responseDto) {
        LoanProductCreditStateInform.Builder loanProductCreditStateInformBuilder = LoanProductCreditStateInform.newBuilder();
        String imageName;
        if (responseDto.getState().getStatus().equals(CreditEngineResponseDto.CreditStateScoreStatus.COMPLETED)) {
            imageName = ConditionConstant.LOAN_AVAILABLE;
        } else if (responseDto.getState().getStatus().equals(CreditEngineResponseDto.CreditStateScoreStatus.WAITING)) {
            imageName = ConditionConstant.LOAN_WAITING;
        } else {
            imageName = ConditionConstant.LOAN_NOT_AVAILABLE;
        }
        ImageAsset image = imageAssetFactory.createImagePath(globalAppInfo.getCreditStateImagePath().concat(imageName), imageName);
        return loanProductCreditStateInformBuilder
                .setDescription(MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                        .status(responseDto.getState().getStatus().toString())
                        .reason(responseDto.getState().getReason())
                        .key(MessageConstant.DESCRIPTION)
                        .build()))
                .setTitle(MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                        .status(responseDto.getState().getStatus().toString())
                        .reason(responseDto.getState().getReason())
                        .key(MessageConstant.TITLE)
                        .build()))
                .setIcon(image)
                .build();
    }

    private String createMessage(String stateStatus, String stateReason, String key) {
        return MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                .status(stateStatus)
                .reason(stateReason)
                .key(key)
                .build());
    }

    private void setBadge(LoanProductCreditStateAchievement.Builder loanProductCreditStateAchievementBuilder, CreditStateScoreDto creditStateScoreDto) {
        LoanProductCreditStateBadgeStatus loanProductCreditStateBadgeStatus = creditStateScoreDto.getStatus().equals(CreditEngineResponseDto.CreditStateScoreStatus.COMPLETED)
                && creditStateScoreDto.getReason().equals("step_pass")
                ? LoanProductCreditStateBadgeStatus.LOAN_PRODUCT_CREDIT_STATE_BADGE_STATUS_COMPLETED
                : LoanProductCreditStateBadgeStatus.LOAN_PRODUCT_CREDIT_STATE_BADGE_STATUS_IN_PROGRESS;
        LoanBadgeStatus.Builder badgeStatus = LoanBadgeStatus.newBuilder();
        badgeStatus
                .setScoreStatus(loanProductCreditStateBadgeStatus)
                .setText(createMessage(creditStateScoreDto.getStatus().toString(), creditStateScoreDto.getReason(), MessageConstant.BADGE))
                .build();
        loanProductCreditStateAchievementBuilder.setBadgeStatus(badgeStatus);
    }

    private void setCreditStateHint(LoanProductCreditStateAchievement.Builder loanProductCreditStateAchievementBuilder, String productCode, String reason) {
        HintTypeEnum hintTypeEnum = productCreditStateMapper.mapToHintType(reason);
        Optional<Hint> optionalHint = productService.getProductHintsByPages(productCode,
                        hintMapper.toHintPages(List.of(HintPage.CREDIT_STATE))).stream()
                .filter(hint1 -> hint1.getType().equals(hintTypeEnum)).findFirst();
        if (optionalHint.isPresent()) {
            loanProductCreditStateAchievementBuilder.addHints(hintMapper.mapLoanHint(optionalHint.get()));
        } else {
            log.info("No such hint found for product code: {} and hint type: {}", productCode, hintTypeEnum);
        }
    }
}
