package ir.rahgozin.loan.mobilebff.adapter.loan.impl;

import com.blubank.commons.types.types.BluAccountNumber;
import com.blubank.commons.types.util.NumberUtil;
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
import ir.rahgozin.loan.mobilebff.adapter.loan.LoanAdapter;
import ir.rahgozin.loan.mobilebff.adapter.loan.mapper.LoanMapper;
import ir.rahgozin.loan.mobilebff.utils.ImageAssetFactory;
import ir.rahgozin.loan.mobilebff.utils.MessageUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.StringMapperUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.base.URI;
import solutions.saman.bluebank.*;

import java.math.BigDecimal;
import java.util.*;

@Log4j2
@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanAdapterImpl implements LoanAdapter {
    final LoanMapper mapper;
    final ImageAssetFactory imageAssetFactory;
    final ProtoMapperUtil protoMapperUtil;
    final BFFConfigurationService bffConfigurationService;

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
            loanBuilder.addAllExtraAmounts(List.of(addAllExtraAmountsToLoan(loanSummaryDto)));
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
                        .setLocalizedDescription(buildLoanDescription(loanSummaryDto.getInstallmentSummaryDto()))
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

    @Override
    public Loan buildArchivedLoan(LoanSummaryDto loanSummaryDto, LoanLayoutType loanLayoutType) {
        Loan.Builder builder = mapper.mapLoan(loanSummaryDto, loanLayoutType, getLoanProductImageBucketPath()).toBuilder()
                .setStatus(LocalizedLoanStatus.newBuilder().setRawValue(LoanStatus.LOAN_STATUS_MATURED)
                        .setLocalizedDescription(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_SETTLED_STATUS)).build());
        if (loanSummaryDto.getDisburseType() == DisburseTypeEnum.LOAN_BOX) {
            builder.setDisbursementInfo(buildDisburseInfo(loanSummaryDto));
        }

        builder.addAllExtraAmounts(List.of(addAllExtraAmountsToLoan(loanSummaryDto)));
        return builder.setContractNumber(loanSummaryDto.getLoanApplicationReference().concat("/").concat(loanSummaryDto.getLoanAccountNumber()))
                .build();
    }

    private LoanExtraAmount addAllExtraAmountsToLoan(LoanSummaryDto loanSummaryDto) {
        BigDecimal totalLegalCostAmount = Optional.ofNullable(loanSummaryDto.getTotalLegalCostAmount()).orElse(BigDecimal.ZERO);
        BigDecimal totalUnpaidCostAmount = Optional.ofNullable(loanSummaryDto.getTotalUnPaidLegalCostAmount()).orElse(BigDecimal.ZERO);
        return LoanExtraAmount.newBuilder()
                .setTotalAmount(protoMapperUtil.mapAmount(totalLegalCostAmount))
                .setTotalRemainingAmount(protoMapperUtil.mapAmount(totalUnpaidCostAmount))
                .setExtraAmountStatus(toExtraAmountStatus(totalLegalCostAmount, totalUnpaidCostAmount))
                .setTitle(MessageUtil.getMessage(MessageKey.LOAN_EXTRA_AMOUNT_TITLE))
                .setSubTitle(MessageUtil.getMessage(MessageKey.LOAN_EXTRA_AMOUNT_SUB_TITLE))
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

    private String buildLoanDescription(InstallmentSummaryDto installmentSummaryDto) {
        if (installmentSummaryDto.getArrearsDays() == 0 && installmentSummaryDto.getRemainingDays() == 0) {
            return MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_SUBTITLE_FOR_TODAY);
        } else if (installmentSummaryDto.getArrearsDays() > 0) {
            return String.format(MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_SUBTITLE_FOR_ARREARS),
                    NumberUtil.getFarsiNumber(String.valueOf(installmentSummaryDto.getArrearsDays())));
        } else {
            return String.format(MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_SUBTITLE_FOR_REMAINING_DAYS),
                    NumberUtil.getFarsiNumber(String.valueOf(installmentSummaryDto.getRemainingDays())));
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
