package ir.rahgozin.loan.retail.adapter.loanapplication.impl;

import com.blubank.commons.types.types.BIban;
import com.blubank.commons.types.types.BluAccountNumber;
import com.blubank.commons.types.util.NumberUtil;
import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.common.dateutils.DateUtils;
import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.retail.adapter.loanapplication.LoanApplicationAdapter;
import ir.rahgozin.loan.retail.adapter.loanapplication.mapper.LoanApplicationMapper;
import ir.rahgozin.loan.retail.adapter.loanapplication.model.ReInquiryAvailabilityDto;
import ir.rahgozin.loan.retail.client.account.AccountFeignHandler;
import ir.rahgozin.loan.retail.client.config.ConfigFeignHandler;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanEstablishmentFeignHandler;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.retail.model.enumuration.*;
import ir.rahgozin.loan.retail.model.enumuration.SectionType;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapper;
import ir.rahgozin.loan.retail.repository.bffconfiguration.entity.BFFConfiguration;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapper;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import solutions.saman.base.URI;
import solutions.saman.bluebank.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Log4j2
@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanApplicationAdapterImpl implements LoanApplicationAdapter {
    final AccountFeignHandler accountFeignHandler;
    final ProtoMapperUtil protoMapperUtil;
    final LoanEstablishmentFeignHandler loanEstablishmentFeignHandler;
    final ConfigFeignHandler configFeignHandler;
    final BFFConfigurationService bFFConfigurationService;
    final ImageAssetFactory imageAssetFactory;
    final ProductService productService;
    final LoanApplicationMapper mapper;
    final HintMapper hintMapper;
    final GlobalAppInfo globalAppInfo;
    final GuarantorMapper guarantorMapper;

    public LoanApplication adaptLoanApplication(GetLoanApplicationDto loanApplicationDto, SectionType sectionType) {
        Optional<LoanSummaryDto> loanSummaryDto;
        switch (loanApplicationDto.getLoanApplicationStatus()) {
            case WAITING_FOR_ADD_GUARANTOR:
                return buildWaitingForAddGuarantorLoanApplication(loanApplicationDto);
            case WAITING_FOR_GUARANTOR_APPROVE:
                return buildWaitingForGuarantorApproveLoanApplication(loanApplicationDto);
            case WAITING_FOR_INQUIRY:
                return buildWaitingForInquiryLoanApplication(loanApplicationDto, sectionType);
            case WAITING_FOR_SIGN:
                return buildWaitingForSignLoanApplication(loanApplicationDto, sectionType);
            case INQUIRY_REJECTED:
                return buildInquiryRejectedLoanApplication(loanApplicationDto, sectionType);
            case INQUIRY_EXPIRED:
                return buildInquiryExpiredLoanApplication(loanApplicationDto, sectionType);
            case APPLICATION_EXPIRED:
                return buildExpiredLoanApplication(loanApplicationDto, sectionType);
            case APPLICATION_CANCELED:
                return buildCanceledLoanApplication(loanApplicationDto, sectionType);
            case WAITING_FOR_ESTABLISH:
                return buildWaitingForEstablishedLoanApplication(loanApplicationDto, sectionType);
            case ESTABLISHED:
                loanSummaryDto = loanEstablishmentFeignHandler.getLoanSummaryByReferenceNumber(loanApplicationDto.getLoanApplicationReference());
                if (loanSummaryDto.orElseThrow().getStatus() == LoanSummaryDto.Status.CANCELED) {
                    return buildCanceledLoanApplication(loanApplicationDto, sectionType);
                }
                return buildEstablishedLoanApplication(loanApplicationDto, loanSummaryDto.orElseThrow(), sectionType);
            default:
                throw new IllegalStateException("Unexpected value: " + loanApplicationDto.getLoanApplicationStatus());
        }
    }

    @Override
    public ReInquiryAvailabilityDto isInquiryAvailable(GetLoanApplicationDto loanApplicationDto) {
        ReInquiryAvailabilityDto reInquiryAvailabilityDto = new ReInquiryAvailabilityDto(false, null);

        if (Optional.ofNullable(loanApplicationDto.getLastInquiryDate()).isPresent()) {
            Long inquiryCoolDown = configFeignHandler.getInquiryCoolDownCuration().getValue();
            reInquiryAvailabilityDto.setAvailable(!loanApplicationDto.getLastInquiryDate().plusMinutes(inquiryCoolDown)
                    .isAfter(CurrentDateUtils.getCurrentZonedDateTime()));
            if (!reInquiryAvailabilityDto.isAvailable()) {
                long daysBetweenInquiries = getDaysUntilNextInquiryAvailable(loanApplicationDto, inquiryCoolDown);
                String message = String.format(bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.LOAN_APPLICATION_INQUIRY_REJECTED_DISABLED_MESSAGE).getStringValue(),
                        NumberUtil.getFarsiNumber(String.valueOf(Math.toIntExact(daysBetweenInquiries))));
                reInquiryAvailabilityDto.setDisabledMessage(message);
            }
            return reInquiryAvailabilityDto;
        }
        return reInquiryAvailabilityDto;
    }

    private long getDaysUntilNextInquiryAvailable(GetLoanApplicationDto loanApplicationDto, Long inquiryCoolDown) {
        long daysBetweenInquiries = DateUtils.calculateDaysBetween(CurrentDateUtils.getCurrentZonedDateTime(), loanApplicationDto.getLastInquiryDate().plusMinutes(inquiryCoolDown));
        daysBetweenInquiries = BigDecimalUtils.max(BigDecimal.ONE, BigDecimal.valueOf(daysBetweenInquiries)).intValue();
        return daysBetweenInquiries;
    }

    private LoanApplication buildWaitingForInquiryLoanApplication(GetLoanApplicationDto loanApplicationDto, SectionType sectionType) {
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto), globalAppInfo.getWhiteListProductImagePath()).toBuilder()
            .setCurrentStep(LoanApplicationStep.newBuilder()
                .setInquiryWaiting(LoanApplicationStepInquiryWaiting.newBuilder()
                    .setRequestTime(protoMapperUtil.mapDateTime(loanApplicationDto.getLoanApplicationDate()))
                    .setMessage(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_INQUIRY_WAITING))
                    .setMessageMarkdown(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_INQUIRY_WAITING))
                    .build())
                .build())
            .setStatus(LocalizedLoanApplicationStatus.newBuilder()
                .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
                .setLocalizedDescription(MessageUtil.getMessage(sectionType.equals(SectionType.PRIMARY)
                        ? MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_WAITING_FOR_INQUIRY_V2
                        : MessageKey.SECONDARY_LOAN_APPLICATION_STATUS_WAITING_FOR_INQUIRY_V2))
                .build())
            .setPrincipalAmount(protoMapperUtil.mapAmount(Optional.ofNullable(loanApplicationDto.getLoanPrincipalAmount())
                .orElse(BigDecimal.ZERO)))
            .build();
    }

    private LoanApplication buildWaitingForSignLoanApplication(GetLoanApplicationDto loanApplicationDto, SectionType sectionType) {
        String signMessage = null;
        if (sectionType.equals(SectionType.PRIMARY)) {
            signMessage = MessageUtil.getMessage(MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_WAITING_FOR_SIGN_V2);
        } else if (sectionType.equals(SectionType.SECONDARY)) {
            signMessage = MessageUtil.getMessage(MessageKey.SECONDARY_LOAN_APPLICATION_STATUS_WAITING_FOR_SIGN_V2);
        }
        LoanApplicationStep.Builder loanApplicationStep = LoanApplicationStep.newBuilder();
        if (configFeignHandler.isDigitalSignatureRequired(loanApplicationDto.getCreditProductCode()).getValue()) {
            log.info("loanApplication={}, digitalSignRequired", loanApplicationDto.getLoanApplicationReference());
            loanApplicationStep.setAgreementWithSign(LoanApplicationStepAgreementWithSign.newBuilder()
                    .setContractNumber(loanApplicationDto.getLoanApplicationReference().concat("/"))
                    .build())
                .build();

        } else {
            log.info("loanApplication={}, digitalSignNotRequired", loanApplicationDto.getLoanApplicationReference());
            loanApplicationStep.setAgreement(LoanApplicationStepAgreement.newBuilder()
                    .setContractNumber(loanApplicationDto.getLoanApplicationReference().concat("/"))
                    .build())
                .build();
        }
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto), globalAppInfo.getWhiteListProductImagePath()).toBuilder()
            .setCurrentStep(loanApplicationStep)
            .setStatus(LocalizedLoanApplicationStatus
                .newBuilder()
                .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
                .setLocalizedDescription(signMessage)
                .build())
            .setPrincipalAmount(protoMapperUtil.mapAmount(Optional.ofNullable(loanApplicationDto.getLoanPrincipalAmount())
                .orElse(BigDecimal.ZERO)))
            .build();
    }

    private LoanApplication buildInquiryRejectedLoanApplication(GetLoanApplicationDto loanApplicationDto, SectionType sectionType) {
        LoanApplicationStepInquiryResult.Builder stepBuilder = LoanApplicationStepInquiryResult.newBuilder();
        String inquiryRejectedMessage = MessageUtil.getMessage(sectionType.equals(SectionType.PRIMARY)
                ? MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_INQUIRY_REJECTED_V2
                : MessageKey.SECONDARY_LOAN_APPLICATION_STATUS_INQUIRY_REJECTED_V2);
        stepBuilder.setGreetingMessage(generateGreetingMessage(loanApplicationDto.getCif()));
        stepBuilder.setLastInquiryTime(protoMapperUtil.mapDateTime(loanApplicationDto.getLastInquiryDate()));
        stepBuilder.setPrincipalAmount(protoMapperUtil.mapAmount(loanApplicationDto.getLoanPrincipalAmount()));
        stepBuilder.setStatus(LocalizedLoanApplicationStatus.newBuilder()
            .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_DENIED)
            .setLocalizedDescription(inquiryRejectedMessage));
        String message = null;
        List<String> inquiryResultKeys = loanApplicationDto.getLoanApplicationStatusDescList();

        Optional<String> blacklistInquiryKey = inquiryResultKeys
            .stream().filter(inquiryResultKey -> inquiryResultKey.equals(InquiryResultErrorKeysEnum.BLU_BLACKLIST_FAILED.name())).findFirst();

        if (blacklistInquiryKey.isPresent()) {

            message = MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_BLU_BLACKLIST_FAILED);

        } else {

            Optional<String> scoringInquiryKey = inquiryResultKeys
                .stream().filter(inquiryResultKey -> inquiryResultKey.equals(InquiryResultErrorKeysEnum.SCORING_FAILED.name())).findFirst();

            if (scoringInquiryKey.isPresent()) {
                message = getScoringFailedMessage(loanApplicationDto);
            } else {
                List<String> parameters = new ArrayList<>();
                if (!inquiryResultKeys.isEmpty()) {
                    inquiryResultKeys.forEach(inquiryResultKey -> {
                        if (inquiryResultKey.equals(InquiryResultErrorKeysEnum.SAMAT_FAILED.name())) {
                            parameters.add(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_SAMAT_INQUIRY_FAILED));
                        }
                        if (inquiryResultKey.equals(InquiryResultErrorKeysEnum.BOUNCED_CHEQUE_FAILED.name())) {
                            parameters.add(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_BOUNCED_CHEQUE_INQUIRY_FAILED));
                        }
                    });
                    message = getMainInquiryFailedMessage(loanApplicationDto, StringUtils.join(parameters, " و "));
                }
            }
        }

        stepBuilder.setMessage(Optional.ofNullable(message).orElse(""));
        stepBuilder.setMessageMarkdown(Optional.ofNullable(message).orElse(""));
        stepBuilder.setInquiryAvailable(isInquiryAvailable(loanApplicationDto).isAvailable());

        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto), globalAppInfo.getWhiteListProductImagePath()).toBuilder()
            .setCurrentStep(LoanApplicationStep.newBuilder().setInquiryResult(stepBuilder))
            .setStatus(LocalizedLoanApplicationStatus
                .newBuilder()
                .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_DENIED)
                .setLocalizedDescription(inquiryRejectedMessage)
                .build())
            .setPrincipalAmount(protoMapperUtil.mapAmount(Optional.ofNullable(loanApplicationDto.getLoanPrincipalAmount())
                .orElse(BigDecimal.ZERO)))
            .build();
    }

    private String getMainInquiryFailedMessage(GetLoanApplicationDto loanApplicationDto, String parameter) {
        Long inquiryCoolDown = configFeignHandler.getInquiryCoolDownCuration().getValue();
        long daysBetweenInquiries = getDaysUntilNextInquiryAvailable(loanApplicationDto, inquiryCoolDown);
        return String.format(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_MAIN_INQUIRY_FAILED), parameter, NumberUtil.getFarsiNumber(String.valueOf(Math.toIntExact(daysBetweenInquiries))));
    }

    private String getScoringFailedMessage(GetLoanApplicationDto loanApplicationDto) {
        Long inquiryCoolDown = configFeignHandler.getInquiryCoolDownCuration().getValue();
        long daysBetweenInquiries = getDaysUntilNextInquiryAvailable(loanApplicationDto, inquiryCoolDown);
        String message = MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_SCORING_FAILED);
        message = String.format(message, NumberUtil.getFarsiNumber(String.valueOf(Math.toIntExact(daysBetweenInquiries))));
        return message;
    }

    private LoanApplication buildInquiryExpiredLoanApplication(GetLoanApplicationDto loanApplicationDto, SectionType sectionType) {
        LoanApplicationStepInquiryResult.Builder stepBuilder = LoanApplicationStepInquiryResult.newBuilder();
        String inquiryExpiredMessage = MessageUtil.getMessage(sectionType.equals(SectionType.PRIMARY)
                ? MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_INQUIRY_EXPIRED_V2
                : MessageKey.SECONDARY_LOAN_APPLICATION_STATUS_INQUIRY_EXPIRED_V2);
        stepBuilder.setGreetingMessage(generateGreetingMessage(loanApplicationDto.getCif()));
        stepBuilder.setLastInquiryTime(protoMapperUtil.mapDateTime(loanApplicationDto.getLastInquiryDate()));
        stepBuilder.setPrincipalAmount(protoMapperUtil.mapAmount(loanApplicationDto.getLoanPrincipalAmount()));
        stepBuilder.setStatus(LocalizedLoanApplicationStatus.newBuilder()
            .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
            .setLocalizedDescription(inquiryExpiredMessage));
        String message = MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_INQUIRY_EXPIRED_MESSAGE);
        stepBuilder.setMessage(message);
        stepBuilder.setMessageMarkdown(message);
        stepBuilder.setInquiryAvailable(true);
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto), globalAppInfo.getWhiteListProductImagePath()).toBuilder()
            .setCurrentStep(LoanApplicationStep.newBuilder().setInquiryResult(stepBuilder))
            .setStatus(LocalizedLoanApplicationStatus
                .newBuilder()
                .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
                .setLocalizedDescription(inquiryExpiredMessage)
                .build())
            .setPrincipalAmount(protoMapperUtil.mapAmount(Optional.ofNullable(loanApplicationDto.getLoanPrincipalAmount())
                .orElse(BigDecimal.ZERO)))
            .build();
    }

    private LoanApplication buildExpiredLoanApplication(GetLoanApplicationDto loanApplicationDto, SectionType sectionType) {
        String statusLocalizedDescription = Objects.isNull(sectionType)
                ? MessageUtil.getMessage(MessageKey.ARCHIVED_LOAN_APPLICATION_STATUS_EXPIRED)
                : sectionType.equals(SectionType.PRIMARY) ? MessageUtil.getMessage(MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_EXPIRED_V2)
                : MessageUtil.getMessage(MessageKey.SECONDARY_LOAN_APPLICATION_STATUS_EXPIRED_V2);
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto), globalAppInfo.getWhiteListProductImagePath()).toBuilder()
            .setCurrentStep(LoanApplicationStep.newBuilder()
                .setAlert(LoanApplicationStepAlert.newBuilder()
                    .setMessage(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_EXPIRED_ALERT))
                    .build()).build())
            .setStatus(LocalizedLoanApplicationStatus
                .newBuilder()
                .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_EXPIRED)
                .setLocalizedDescription(statusLocalizedDescription)
                .build())
            .setPrincipalAmount(protoMapperUtil.mapAmount(Optional.ofNullable(loanApplicationDto.getLoanPrincipalAmount())
                .orElse(BigDecimal.ZERO)))
            .build();
    }

    private LoanApplication buildCanceledLoanApplication(GetLoanApplicationDto loanApplicationDto, SectionType sectionType) {
        String statusLocalizedDescription = Objects.isNull(sectionType)
                ? MessageUtil.getMessage(MessageKey.ARCHIVED_LOAN_APPLICATION_STATUS_CANCELED)
                : sectionType.equals(SectionType.PRIMARY) ? MessageUtil.getMessage(MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_CANCELED_V2)
                : MessageUtil.getMessage(MessageKey.SECONDARY_LOAN_APPLICATION_STATUS_CANCELED_V2);
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto), globalAppInfo.getWhiteListProductImagePath()).toBuilder()
            .setCurrentStep(LoanApplicationStep.newBuilder()
                .setAlert(LoanApplicationStepAlert.newBuilder()
                    .setMessage(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_CANCEL_ALERT))
                    .build()).build())
            .setStatus(LocalizedLoanApplicationStatus
                .newBuilder()
                .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_WITHDRAWN)
                .setLocalizedDescription(statusLocalizedDescription)
                .build())
            .setPrincipalAmount(protoMapperUtil.mapAmount(Optional.ofNullable(loanApplicationDto.getLoanPrincipalAmount())
                .orElse(BigDecimal.ZERO)))
            .build();
    }

    private boolean hasSelfRepaymentParticipate(LoanSummaryDto summaryDto) {
        return summaryDto.getRepaymentParticipates().contains(LoanSummaryDto.RepaymentParticipate.SELF);
    }

    private LoanApplication buildWaitingForEstablishedLoanApplication(GetLoanApplicationDto loanApplicationDto, SectionType sectionType) {
        String localizedDescription = MessageUtil.getMessage(MessageKey.PRIMARY_LOAN_APPLICATION_STATUS_WAITING_FOR_ESTABLISH);
        LoanHint loanHint = productService.getProductHintsByPages(loanApplicationDto.getCreditProductCode(),
                        hintMapper.toHintPages(List.of(HintPage.CONDITION_PAGE)))
                .stream().filter(hint -> hint.getType() == HintTypeEnum.WAITING_FOR_ESTABLISH).findFirst()
                .map(hintMapper::mapLoanHint)
                .orElse(LoanHint.getDefaultInstance());
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto), globalAppInfo.getWhiteListProductImagePath()).toBuilder()
            .setCurrentStep(LoanApplicationStep.newBuilder()
                .setDisbursementWaiting(LoanApplicationStepDisbursementWaiting.newBuilder()
                    .setGreetingMessage(generateGreetingMessage(loanApplicationDto.getCif()))
                    .setMessage(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_STATUS_WAITING_FOR_ESTABLISH_MESSAGE))
                    .setPrincipalAmount(protoMapperUtil.mapAmount(loanApplicationDto.getLoanPrincipalAmount()))
                    .setAutoPaymentEnabled(true)
                    .setContractNumber(loanApplicationDto.getLoanApplicationReference().concat("/"))
                    .setHint(loanHint)
                    .build())
                .build())
            .setStatus(LocalizedLoanApplicationStatus
                .newBuilder()
                .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
                .setLocalizedDescription(localizedDescription)
                .build())
            .setPrincipalAmount(protoMapperUtil.mapAmount(Optional.ofNullable(loanApplicationDto.getLoanPrincipalAmount())
                .orElse(BigDecimal.ZERO)))
            .build();
    }

    private LoanApplication buildEstablishedLoanApplication(GetLoanApplicationDto loanApplicationDto, LoanSummaryDto loanSummaryDto, SectionType sectionType) {
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto, loanSummaryDto), globalAppInfo.getWhiteListProductImagePath()).toBuilder()
            .setStatus(LocalizedLoanApplicationStatus.newBuilder()
                .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_ACTIVE)
                .setLocalizedDescription(MessageUtil.getMessage(sectionType.equals(SectionType.PRIMARY)
                        ? MessageKey.PRIMARY_LOAN_APPLICATION_ESTABLISHED_V2
                        : MessageKey.SECONDARY_LOAN_APPLICATION_ESTABLISHED_V2)))
            .setCurrentStep(LoanApplicationStep.newBuilder()
                .setDisbursement(LoanApplicationStepDisbursement.newBuilder()
                    .setGreetingMessage(generateGreetingMessage(loanApplicationDto.getCif()))
                    .setLoan(buildLoan(loanApplicationDto, loanSummaryDto))
                    .setAutoPaymentIntervalText(StringMapperUtil.formatToOrdinalDate(loanApplicationDto.getLoanApplicationDate().toLocalDate()))
                    .build())
                .build())
            .setPrincipalAmount(protoMapperUtil.mapAmount(Optional.ofNullable(loanApplicationDto.getLoanPrincipalAmount())
                .orElse(BigDecimal.ZERO)))
            .build();
    }

    private String generateGreetingMessage(String cif) {
        return getCustomerFullName(cif) + " " + MessageUtil.getMessage(MessageKey.LOAN_GREETING_WORD);
    }

    private String getCustomerFullName(String cif) {
        return accountFeignHandler.getAccountInfo(cif).getFullName();
    }

    private Loan buildLoan(GetLoanApplicationDto loanApplicationDto, LoanSummaryDto loanSummaryDto) {
        // products that could not download contract
        List<String> notAllowedProductCodes = Optional.ofNullable(bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.NOT_DOWNLOADABLE_CONTRACT_PRODUCT_CODE))
                .orElseGet(BFFConfiguration::new)
                .getListValue();
        boolean downloadableContract = !notAllowedProductCodes.contains(loanApplicationDto.getCreditProductCode());
        switch (loanSummaryDto.getStatus()) {
            case SETTLED:
                return buildSettledLoan(loanApplicationDto, loanSummaryDto, downloadableContract);
            case ESTABLISHED:
                return buildEstablishedLoan(loanApplicationDto, loanSummaryDto, downloadableContract);
            default:
                throw new IllegalStateException("Unexpected value: " + loanSummaryDto.getStatus());
        }
    }

    private Loan buildSettledLoan(GetLoanApplicationDto loanApplicationDto, LoanSummaryDto loanSummaryDto, boolean downloadableContract) {
        Loan.Builder builder = mapper.mapLoan(loanApplicationDto, loanSummaryDto, getLayoutType(loanApplicationDto, loanSummaryDto), globalAppInfo.getWhiteListProductImagePath()
                , downloadableContract).toBuilder()
            .setStatus(LocalizedLoanStatus.newBuilder().setRawValue(LoanStatus.LOAN_STATUS_MATURED)
                .setLocalizedDescription(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_SETTLED_STATUS)).build());
        if (loanSummaryDto.getDisburseType() == DisburseTypeEnum.LOAN_BOX) {
            builder.setDisbursementInfo(buildDisburseInfo(loanSummaryDto));
        }
        return builder.setContractNumber(loanApplicationDto.getLoanApplicationReference().concat("/").concat(loanSummaryDto.getLoanAccountNumber()))
            .build();
    }

    private Loan buildEstablishedLoan(GetLoanApplicationDto loanApplicationDto, LoanSummaryDto loanSummaryDto, boolean downloadableContract) {
        Loan.Builder loanBuilder = mapper.mapLoan(loanApplicationDto, loanSummaryDto, getLayoutType(loanApplicationDto, loanSummaryDto), globalAppInfo.getWhiteListProductImagePath(),
                downloadableContract).toBuilder();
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
            .setStatus(LocalizedLoanStatus.newBuilder().setRawValue(LoanStatus.LOAN_STATUS_ACTIVE)
                .setLocalizedDescription(buildLoanDescription(loanSummaryDto))
                .build())
            .setRepresentations(AccountExternalRepresentation.newBuilder()
                .setIban(new BIban(loanSummaryDto.getLoanIban()).toProto())
                .build())
            .addAllLoanInstallmentAggregations(loanAggregatedInstallments)
            .setContractNumber(loanApplicationDto.getLoanApplicationReference().concat("/").concat(loanSummaryDto.getLoanAccountNumber()))
            .setAutoPaymentIntervalText(StringMapperUtil.formatToOrdinalDate(loanSummaryDto.getDisburseDate()))
            .build();

        return loanBuilder.build();
    }

    private LoanApplication buildWaitingForAddGuarantorLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        LoanApplicationStepIntroduceGuarantor.Builder guarantorStepbuilder = LoanApplicationStepIntroduceGuarantor.newBuilder();
        Map<Integer, GuarantorDTO> guarantorMap = Optional.ofNullable(loanApplicationDto.getGuarantorDetail().getGuarantors())
                .orElse(Collections.emptyList()).stream().collect(Collectors.toMap(GuarantorDTO::getIndex, Function.identity()));

        int guarantorCount = Optional.ofNullable(loanApplicationDto.getGuarantorDetail().getGuarantorsCount())
                .orElse(0);

        for (int i = 0; i < guarantorCount; i++) {
            if (guarantorMap.containsKey(i)) {
                GuarantorDTO guarantorDTO = guarantorMap.get(i);
                LoanApplicationGuarantorInfo guarantorInfo = guarantorMapper.toLoanApplicationGuarantorInfo(guarantorDTO);
                LoanApplicationGuarantorInfo.Builder guarantorInfoBuilder = guarantorInfo.toBuilder();
                if (Objects.isNull(guarantorDTO.getIndex())) {
                    guarantorInfoBuilder.setGuarantorIndex(i);
                }
                guarantorStepbuilder.addGuarantors(guarantorInfoBuilder);
            } else {
                guarantorStepbuilder.addGuarantors(LoanApplicationGuarantorInfo.newBuilder().setGuarantorIndex(i)
                        .setGuarantorStatus(LoanApplicationGuarantorStatus.LOAN_APPLICATION_GUARANTOR_STATUS_UNSPECIFIED));
            }
        }
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto), globalAppInfo.getWhiteListProductImagePath()).toBuilder()
                .setCurrentStep(LoanApplicationStep.newBuilder()
                        .setIntroduceGuarantor(guarantorStepbuilder)
                        .build())
                .setStatus(LocalizedLoanApplicationStatus.newBuilder()
                        .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
                        .setLocalizedDescription(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_STATUS_WAITING_FOR_ADD_GUARANTOR)))
                .setPrincipalAmount(protoMapperUtil.mapAmount(Optional.ofNullable(loanApplicationDto.getLoanPrincipalAmount())
                        .orElse(BigDecimal.ZERO)))
                .build();
    }


    private LoanApplication buildWaitingForGuarantorApproveLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        LoanApplicationStepGuarantorApproveWaiting.Builder guarantorStepbuilder = LoanApplicationStepGuarantorApproveWaiting.newBuilder();
        Map<Integer, GuarantorDTO> guarantorMap = Optional.ofNullable(loanApplicationDto.getGuarantorDetail().getGuarantors())
                .orElse(Collections.emptyList()).stream().collect(Collectors.toMap(GuarantorDTO::getIndex, Function.identity()));

        int guarantorCount = Optional.ofNullable(loanApplicationDto.getGuarantorDetail().getGuarantorsCount())
                .orElse(0);

        for (int i = 0; i < guarantorCount; i++) {
            if (guarantorMap.containsKey(i)) {
                GuarantorDTO guarantorDTO = guarantorMap.get(i);
                LoanApplicationGuarantorInfo guarantorInfo = guarantorMapper.toLoanApplicationGuarantorInfo(guarantorDTO);
                LoanApplicationGuarantorInfo.Builder guarantorInfoBuilder = guarantorInfo.toBuilder();
                if (Objects.isNull(guarantorDTO.getIndex())) {
                    guarantorInfoBuilder.setGuarantorIndex(i);
                }
                guarantorStepbuilder.addGuarantors(guarantorInfoBuilder);
            } else {
                guarantorStepbuilder.addGuarantors(LoanApplicationGuarantorInfo.newBuilder().setGuarantorIndex(i)
                        .setGuarantorStatus(LoanApplicationGuarantorStatus.LOAN_APPLICATION_GUARANTOR_STATUS_UNSPECIFIED));
            }
        }

        guarantorStepbuilder.setMessage(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_WAITING_FOR_GUARANTOR_APPROVE));
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto), globalAppInfo.getWhiteListProductImagePath()).toBuilder()
                .setCurrentStep(LoanApplicationStep.newBuilder()
                        .setGuarantorApproveWaiting(guarantorStepbuilder)
                        .build())
                .setStatus(LocalizedLoanApplicationStatus.newBuilder()
                        .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
                        .setLocalizedDescription(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_STATUS_WAITING_FOR_GUARANTOR_APPROVE)))
                .setPrincipalAmount(protoMapperUtil.mapAmount(Optional.ofNullable(loanApplicationDto.getLoanPrincipalAmount())
                        .orElse(BigDecimal.ZERO)))
                .build();
    }

    private LoanDisbursementInfo buildDisburseInfo(LoanSummaryDto loanSummaryDto) {
        String boxActionTitle = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.BOX_INFO_TITLE).getStringValue();
        String boxDeepLink = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.BOX_INFO_DEEP_LINK).getStringValue();
        String boxLogoPath = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.BOX_LOGO_PATH).getStringValue();
        return LoanDisbursementInfo.newBuilder()
            .setTitle(boxActionTitle)
            .setImage(imageAssetFactory.createIconPath(boxLogoPath))
            .setActionUri(URI.newBuilder().setAbsoluteString(String.format(boxDeepLink, loanSummaryDto.getDisburseAccount())).build())
            .build();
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
        autoRepaymentProfile.setDescription(MessageUtil.getMessage(MessageKey.LOAN_AUTO_REPAYMENT_PROFILE_INTERVAL_TEXT));
        autoRepaymentProfile.setIntervalText(StringMapperUtil.formatToOrdinalDate(loanSummaryDto.getDisburseDate()));
        if (!loanSummaryDto.getAutoRepaymentChangeLevel().equals(AutoRepaymentChangeLevel.SELF)) {
            if (loanSummaryDto.getAutomaticRepaymentStatus() == AutomaticRepaymentStatus.AUTOMATIC) {
                autoRepaymentProfile.setChangeErrorMessage(MessageUtil.getMessage(MessageKey.LOAN_UNCHANGEABLE_AUTOMATIC_REPAYMENT));
            }
            if (loanSummaryDto.getAutomaticRepaymentStatus() == AutomaticRepaymentStatus.MANUAL) {
                autoRepaymentProfile.setChangeErrorMessage(MessageUtil.getMessage(MessageKey.LOAN_UNCHANGEABLE_MANUAL_REPAYMENT));
            }
        }
        autoRepaymentProfile.setChangeable(loanSummaryDto.getAutoRepaymentChangeLevel().equals(AutoRepaymentChangeLevel.SELF));
        if (loanSummaryDto.getAutomaticRepaymentStatus() == AutomaticRepaymentStatus.AUTOMATIC) {
            autoRepaymentProfile.setContract(ContractLoanAutoPayment.newBuilder()
                .setToAccount(new BluAccountNumber(loanSummaryDto.getLoanAccountNumber()).toProto())
                .build());
        }
        return autoRepaymentProfile.build();
    }

    private boolean isNullRepaymentParticipate(LoanSummaryDto summaryDto) {
        return Objects.isNull(summaryDto.getRepaymentParticipates()) || summaryDto.getRepaymentParticipates().isEmpty();
    }

    private LoanLayoutType getLayoutType(GetLoanApplicationDto getLoanApplicationDto) {
        return productService.getByCode(getLoanApplicationDto.getCreditProductCode()).getInstallmentLayoutType();
    }

    private LoanLayoutType getLayoutType(GetLoanApplicationDto loanApplicationDto, LoanSummaryDto summaryDto) {
        return (isNullRepaymentParticipate(summaryDto))
            ? productService.getByCode(loanApplicationDto.getCreditProductCode()).getInstallmentLayoutType()
            : hasSelfRepaymentParticipate(summaryDto)
            ? LoanLayoutType.REGULAR : LoanLayoutType.DELEGATED;
    }
}
