package ir.rahgozin.loan.mobilebff.service.loaninquiry.adapter.impl;

import com.blubank.commons.types.types.BluAccountNumber;
import com.blubank.commons.types.util.NumberUtil;
import com.google.protobuf.ByteString;
import com.google.rpc.Status;
import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.loaninterface.config.model.enumuration.LoanLayoutType;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.InstallmentSummaryDto;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.loaninterface.establishment.model.enumuration.AutoRepaymentChangeLevel;
import ir.rahgozin.loan.loaninterface.establishment.model.enumuration.AutomaticRepaymentStatus;
import ir.rahgozin.loan.loaninterface.establishment.model.enumuration.DisburseTypeEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.MessageKey;
import ir.rahgozin.loan.mobilebff.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.mobilebff.service.loaninquiry.adapter.LoanInquiryAdapter;
import ir.rahgozin.loan.mobilebff.service.loaninquiry.adapter.mapper.LoanInquiryMapper;
import ir.rahgozin.loan.mobilebff.utils.ImageAssetFactory;
import ir.rahgozin.loan.mobilebff.utils.MessageUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.ByteStringUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.StringMapperUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.base.ResponseContext;
import solutions.saman.base.URI;
import solutions.saman.bluebank.*;

import javax.annotation.Nullable;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Log4j2
@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanInquiryAdapterImpl implements LoanInquiryAdapter {
    final LoanInquiryMapper mapper;
    final ImageAssetFactory imageAssetFactory;
    final ProtoMapperUtil protoMapperUtil;
    final BFFConfigurationService bffConfigurationService;

    public ResponseContext buildResponseContext(@Nullable ByteString requestId) {
        ResponseContext.Builder builder = ResponseContext.newBuilder()
                .setCorrelationId(ByteStringUtil.map(UUID.randomUUID().toString()));
        if (Optional.ofNullable(requestId).isPresent()) {
            builder.setRequestId(requestId);
        }
        builder.setStatus(Status.newBuilder().setCode(0).build());
        return builder.build();
    }

    public Loan buildEstablishedLoan(LoanSummaryDto loanSummaryDto, LoanLayoutType loanLayoutType) {
        Loan.Builder loanBuilder = mapper.mapLoan(loanSummaryDto, loanLayoutType, getLoanProductImageBucketPath()).toBuilder();
        int partialId = loanSummaryDto.getHasPartialPaid() ? 1 : 0;
        List<LoanAggregatedInstallment> loanAggregatedInstallments;
        if (loanSummaryDto.getHasPartialPaid()) {
            loanAggregatedInstallments = Arrays.asList(
                    LoanAggregatedInstallment.newBuilder()
                            .setCount(1)
                            .setInstallmentStatus(LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_PARTIALLY_REPAID).build(),
                    LoanAggregatedInstallment.newBuilder()
                            .setCount(loanSummaryDto.getNumberOfInstallments() - partialId - loanSummaryDto.getNumberOfPaidInstallments())
                            .setInstallmentStatus(LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_UN_MATURED).build(),
                    LoanAggregatedInstallment.newBuilder()
                            .setCount(loanSummaryDto.getNumberOfPaidInstallments())
                            .setInstallmentStatus(LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_REPAID).build());
        } else {
            loanAggregatedInstallments = Arrays.asList(
                    LoanAggregatedInstallment.newBuilder()
                            .setCount(loanSummaryDto.getNumberOfInstallments() - partialId - loanSummaryDto.getNumberOfPaidInstallments())
                            .setInstallmentStatus(LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_UN_MATURED).build(),
                    LoanAggregatedInstallment.newBuilder()
                            .setCount(loanSummaryDto.getNumberOfPaidInstallments())
                            .setInstallmentStatus(LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_REPAID).build());
        }

        if (BigDecimalUtils.notEqual(Optional.ofNullable(loanSummaryDto.getTotalLegalCostAmount()).orElse(BigDecimal.ZERO), BigDecimal.ZERO)) {
            loanBuilder.addAllExtraAmounts(List.of(
                    LoanExtraAmount.newBuilder()
                            .setTotalAmount(protoMapperUtil.mapAmount(loanSummaryDto.getTotalLegalCostAmount()))
                            .setTotalRemainingAmount(protoMapperUtil.mapAmount(Objects.isNull(loanSummaryDto.getTotalUnPaidLegalCostAmount())
                                    || loanSummaryDto.getTotalUnPaidLegalCostAmount().equals(BigDecimal.ZERO) ? BigDecimal.ZERO : loanSummaryDto.getTotalUnPaidLegalCostAmount()))
                            .setExtraAmountStatus(toExtraAmountStatus(loanSummaryDto.getTotalLegalCostAmount(),
                                    loanSummaryDto.getTotalUnPaidLegalCostAmount()))
                            .setTitle(MessageUtil.getMessage(MessageKey.LOAN_EXTRA_AMOUNT_TITLE))
                            .setSubTitle(MessageUtil.getMessage(MessageKey.LOAN_EXTRA_AMOUNT_SUB_TITLE))
                            .build()
            ));
        }

        if (loanSummaryDto.getAutomaticRepaymentStatus() == AutomaticRepaymentStatus.MANUAL) {
            loanBuilder.clearAutoPayment();
        } else {
            loanBuilder.setAutoPayment(ContractLoanAutoPayment.newBuilder()
                    .setToAccount(new BluAccountNumber(loanSummaryDto.getLoanAccountNumber()).toProto())
                    .build());
        }
        if (loanSummaryDto.getDisburseType().equals(DisburseTypeEnum.LOAN_BOX)) {
            loanBuilder.setDisbursementInfo(buildDisburseInfo(loanSummaryDto));
        }
        loanBuilder
                .setAutoPaymentProfile(fillAutoRepaymentProfile(loanSummaryDto))
                .setStatus(LocalizedLoanStatus.newBuilder().setRawValue(solutions.saman.bluebank.LoanStatus.LOAN_STATUS_ACTIVE)
                        .setLocalizedDescription(buildLoanDescription(loanSummaryDto))
                        .build())
                .setRepresentations(AccountExternalRepresentation.newBuilder()
                        .build())
                .addAllLoanInstallmentAggregations(loanAggregatedInstallments)
                .setContractNumber(loanSummaryDto.getLoanApplicationReference().concat("/").concat(loanSummaryDto.getLoanAccountNumber()))
                .setAutoPaymentIntervalText(StringMapperUtil.formatToOrdinalDate(loanSummaryDto.getDisburseDate()))
                .setLoanAlert(generateLoanAlert(loanSummaryDto.getInstallmentSummaryDto()))
                .build();

        return loanBuilder.build();
    }

    private LoanAlert generateLoanAlert(InstallmentSummaryDto installmentSummaryDto) {
        LoanAlertLevel loanSummaryAlertLevel;
        String loanSummaryAlertMessage;

        if (installmentSummaryDto.getArrearsDays() > 0) {
            loanSummaryAlertMessage = NumberUtil.getFarsiNumber(String.valueOf(installmentSummaryDto.getArrearsDays()))
                    .concat(MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_ALERT_MESSAGE));
            loanSummaryAlertLevel = installmentSummaryDto.isHasGracePeriod() ? LoanAlertLevel.LOAN_ALERT_LEVEL_WARNING
                    : LoanAlertLevel.LOAN_ALERT_LEVEL_DANGER;
        } else {
            loanSummaryAlertMessage = String.format(MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_SUBTITLE_FOR_REMAINING_DAYS), installmentSummaryDto.getRemainingDays());
            loanSummaryAlertLevel = LoanAlertLevel.LOAN_ALERT_LEVEL_SUCCESS;
        }
        return LoanAlert.newBuilder().setLevel(loanSummaryAlertLevel).setMessage(loanSummaryAlertMessage).build();
    }

    private LoanDisbursementInfo buildDisburseInfo(LoanSummaryDto loanSummaryDto) {
        String boxActionTitle = bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.BOX_INFO_TITLE).getStringValue();
        String boxDeepLink = bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.BOX_INFO_DEEP_LINK).getStringValue();
        String boxLogoPath = bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.BOX_LOGO_PATH).getStringValue();
        return LoanDisbursementInfo.newBuilder()
                .setTitle(boxActionTitle)
                .setImage(imageAssetFactory.createIconPath(boxLogoPath))
                .setActionUri(URI.newBuilder().setAbsoluteString(String.format(boxDeepLink, loanSummaryDto.getDisburseAccount())).build())
                .build();
    }

    private LoanExtraAmountStatus toExtraAmountStatus(BigDecimal totalLegalCost,
                                                      BigDecimal totalUnpaidLegalCost) {
        LoanExtraAmountStatus loanExtraAmountStatus = null;
        if (totalUnpaidLegalCost.equals(BigDecimal.ZERO)) {
            loanExtraAmountStatus = LoanExtraAmountStatus.LOAN_EXTRA_AMOUNT_STATUS_REPAID;
        } else if (totalLegalCost.compareTo(totalUnpaidLegalCost) == 0) {
            loanExtraAmountStatus = LoanExtraAmountStatus.LOAN_EXTRA_AMOUNT_STATUS_NOT_REPAID;
        } else if (totalLegalCost.compareTo(totalUnpaidLegalCost) > 0) {
            loanExtraAmountStatus = LoanExtraAmountStatus.LOAN_EXTRA_AMOUNT_STATUS_PARTIALLY_REPAID;
        }
        return loanExtraAmountStatus;
    }

    private String buildLoanDescription(LoanSummaryDto loanSummaryDto) {
        if (loanSummaryDto.getNextRepaymentDate().isBefore(CurrentDateUtils.getCurrentLocalDate())) { //Loan repayment due date has passed
            return MessageUtil.getMessage(MessageKey.LOAN_STATUS_ARREARS_STAGE);

        } else if (loanSummaryDto.getNextRepaymentDate().isEqual(CurrentDateUtils.getCurrentLocalDate())) { //Loan repayment due date is today
            return MessageUtil.getMessage(MessageKey.LOAN_STATUS_DUE_DATE_HAS_ARRIVED);

        } else { //Loan repayment due date has not arrived
            if (loanSummaryDto.getAutomaticRepaymentStatus() == AutomaticRepaymentStatus.AUTOMATIC) {
                return MessageUtil.getMessage(MessageKey.LOAN_STATUS_AUTOMATIC_REPAYMENT)
                        + " " + protoMapperUtil.mapDateTime(loanSummaryDto.getNextRepaymentDate()).getFormattedDate().getRelativeDayDistance();
            } else {
                return MessageUtil.getMessage(MessageKey.LOAN_STATUS_MANUAL_REPAYMENT)
                        + " " + protoMapperUtil.mapDateTime(loanSummaryDto.getNextRepaymentDate()).getFormattedDate().getRelativeDayDistance();
            }
        }
    }

    private LoanAutoPaymentProfile fillAutoRepaymentProfile(LoanSummaryDto loanSummaryDto) {
        LoanAutoPaymentProfile.Builder autoRepaymentProfile = LoanAutoPaymentProfile.newBuilder();
        autoRepaymentProfile.setIntervalText(StringMapperUtil.formatToOrdinalDate(loanSummaryDto.getDisburseDate()));
        autoRepaymentProfile.setChangeable(loanSummaryDto.getAutoRepaymentChangeLevel().equals(AutoRepaymentChangeLevel.SELF));
        if (loanSummaryDto.getAutomaticRepaymentStatus() == AutomaticRepaymentStatus.AUTOMATIC) {
            autoRepaymentProfile.setContract(ContractLoanAutoPayment.newBuilder()
                    .setToAccount(new BluAccountNumber(loanSummaryDto.getLoanAccountNumber()).toProto())
                    .build());
        }
        return autoRepaymentProfile.build();
    }

    public String getLoanProductImageBucketPath() {
        String imageBasePath = bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.PRODUCT_CARD_IMAGE_PATH).getStringValue();
        String bucketName = "/white-list";
        return imageBasePath.concat(bucketName);
    }
}
