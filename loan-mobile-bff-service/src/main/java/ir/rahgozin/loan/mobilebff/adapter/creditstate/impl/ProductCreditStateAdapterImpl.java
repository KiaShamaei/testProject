package ir.rahgozin.loan.mobilebff.adapter.creditstate.impl;

import com.google.protobuf.ByteString;
import com.google.rpc.Status;
import ir.rahgozin.loan.loaninterface.externalservice.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.loaninterface.externalservice.creditengine.model.CreditStateScoreDto;
import ir.rahgozin.loan.mobilebff.adapter.creditstate.ProductCreditStateAdapter;
import ir.rahgozin.loan.mobilebff.adapter.creditstate.mapper.ProductCreditStateMapper;
import ir.rahgozin.loan.mobilebff.entity.Hint;
import ir.rahgozin.loan.mobilebff.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.HintTypeEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.MessageKey;
import ir.rahgozin.loan.mobilebff.service.creditstate.dto.CreditMessageTemplateDto;
import ir.rahgozin.loan.mobilebff.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.mobilebff.service.product.ProductService;
import ir.rahgozin.loan.mobilebff.utils.ImageAssetFactory;
import ir.rahgozin.loan.mobilebff.utils.MessageUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.base.ResponseContext;
import solutions.saman.bluebank.*;
import solutions.saman.presentation.ImageAsset;

import javax.annotation.Nullable;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

@Log4j2
@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductCreditStateAdapterImpl implements ProductCreditStateAdapter {
    final ImageAssetFactory imageAssetFactory;
    final ProtoMapperUtil protoMapperUtil;
    final ProductCreditStateMapper productCreditStateMapper;
    final BFFConfigurationService bffConfigurationService;
    final ProductService productService;

    public ResponseContext buildResponseContext(@Nullable ByteString requestId) {
        ResponseContext.Builder builder = ResponseContext.newBuilder()
                .setCorrelationId(ByteString.copyFrom(UUID.randomUUID().toString(), StandardCharsets.UTF_8));
        if (Optional.ofNullable(requestId).isPresent()) {
            builder.setRequestId(requestId);
        }
        builder.setStatus(Status.newBuilder().setCode(0).build());
        return builder.build();
    }

    @Override
    public LoanProductCreditStateAchievement buildLoanProductCreditStateAchievement(CreditEngineResponseDto responseDto, String productCode) {
        LoanProductCreditStateAchievement.Builder loanProductCreditStateAchievementBuilder = LoanProductCreditStateAchievement.newBuilder();
        setCreditStateHint(loanProductCreditStateAchievementBuilder, productCode, responseDto.getState().getReason());
        setBadge(loanProductCreditStateAchievementBuilder, responseDto.getState());
        productCreditStateMapper.toLoanProductCreditStateAchievement(loanProductCreditStateAchievementBuilder, responseDto);
        return loanProductCreditStateAchievementBuilder
                .setDescription(createMessage(responseDto.getState().getStatus().toString(), responseDto.getState().getReason(), MessageKey.LOAN_CONDITION_CREDIT_STATE_DESCRIPTION))
                .setAvailableAmount(protoMapperUtil.mapAmount(responseDto.getAvailableAmount()))
                .build();
    }

    @Override
    public LoanProductCreditStateInform buildLoanProductCreditStateInform(CreditEngineResponseDto responseDto) {
        LoanProductCreditStateInform.Builder loanProductCreditStateInformBuilder = LoanProductCreditStateInform.newBuilder();
        String conditionCreditStateImagePath = bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.CONDITION_CREDIT_STATE_IMAGE_PATH).getStringValue();
        String imageName;
        if (responseDto.getState().getStatus().equals(CreditEngineResponseDto.CreditStateScoreStatus.COMPLETED)) {
            imageName = "loan_available";
        } else if (responseDto.getState().getStatus().equals(CreditEngineResponseDto.CreditStateScoreStatus.WAITING)) {
            imageName = "loan_waiting";
        } else {
            imageName = "loan_not_available";
        }
        ImageAsset image = imageAssetFactory.generateBannerOrIconImage(conditionCreditStateImagePath, imageName);
        return loanProductCreditStateInformBuilder
                .setDescription(MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                        .status(responseDto.getState().getStatus().toString())
                        .reason(responseDto.getState().getReason())
                        .key(MessageKey.LOAN_CONDITION_CREDIT_STATE_DESCRIPTION)
                        .build()))
                .setTitle(MessageUtil.getMessage(CreditMessageTemplateDto.builder()
                        .status(responseDto.getState().getStatus().toString())
                        .reason(responseDto.getState().getReason())
                        .key(MessageKey.LOAN_CONDITION_CREDIT_STATE_TITLE)
                        .build()))
                .setIcon(image)
                .build();
    }

    private String createMessage(String stateStatus, String stateReason, MessageKey key) {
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
                .setText(createMessage(creditStateScoreDto.getStatus().toString(), creditStateScoreDto.getReason(), MessageKey.LOAN_CONDITION_CREDIT_STATE_BADGE))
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
