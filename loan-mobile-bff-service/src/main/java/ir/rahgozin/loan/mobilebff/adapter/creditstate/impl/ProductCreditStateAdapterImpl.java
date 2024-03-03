package ir.rahgozin.loan.mobilebff.adapter.creditstate.impl;

import ir.rahgozin.loan.loaninterface.externalservice.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.loaninterface.externalservice.creditengine.model.CreditStateScoreDto;
import ir.rahgozin.loan.mobilebff.adapter.creditstate.ProductCreditStateAdapter;
import ir.rahgozin.loan.mobilebff.adapter.creditstate.mapper.ProductCreditStateMapper;
import ir.rahgozin.loan.mobilebff.infrastructure.constants.ConditionConstant;
import ir.rahgozin.loan.mobilebff.infrastructure.constants.MessageConstant;
import ir.rahgozin.loan.mobilebff.repository.hint.entity.Hint;
import ir.rahgozin.loan.mobilebff.model.enumuration.HintTypeEnum;
import ir.rahgozin.loan.mobilebff.service.creditstate.dto.CreditMessageTemplateDto;
import ir.rahgozin.loan.mobilebff.service.product.ProductService;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping.ProtoMapperUtil;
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
        Hint hint = productService.getProductHints(productCode).stream()
                .filter(hint1 -> hint1.getType().equals(hintTypeEnum)).findFirst().get();
        loanProductCreditStateAchievementBuilder.setHint(productCreditStateMapper.mapLoanHint(hint));
    }
}
