package ir.rahgozin.loan.mobilebff.service.impl;

import com.blubank.commons.types.types.util.ResourceUtil;
import com.google.protobuf.ByteString;
import com.google.protobuf.Duration;
import com.google.rpc.Status;
import com.ibm.icu.text.ListFormatter;
import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.dto.TenorCode;
import ir.rahgozin.loan.common.dto.TenorDto;
import ir.rahgozin.loan.common.enums.LoanStatusEnum;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.loaninterface.config.model.enumuration.LoanLayoutType;
import ir.rahgozin.loan.loaninterface.config.port.ConfigService;
import ir.rahgozin.loan.loaninterface.creditmanagement.model.dto.GetAvailableProductDto;
import ir.rahgozin.loan.loaninterface.creditmanagement.port.CreditManagementService;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.GetLoanDto;
import ir.rahgozin.loan.loaninterface.establishment.port.LoanEstablishmentService;
import ir.rahgozin.loan.loaninterface.externalservice.port.ExternalService;
import ir.rahgozin.loan.loaninterface.loanorigination.model.command.CreateContractDownloadLinkCommand;
import ir.rahgozin.loan.loaninterface.loanorigination.model.command.CreateContractDraftCommand;
import ir.rahgozin.loan.loaninterface.loanorigination.model.command.CreateLoanApplicationCommand;
import ir.rahgozin.loan.loaninterface.loanorigination.model.command.SignLoanApplicationCommand;
import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.DraftContractDto;
import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.loaninterface.loanorigination.port.LoanOriginationService;
import ir.rahgozin.loan.loaninterface.loanschedulerepayment.model.dto.GetRepaymentDto;
import ir.rahgozin.loan.loaninterface.loanschedulerepayment.model.dto.GetWhatifDto;
import ir.rahgozin.loan.loaninterface.loanschedulerepayment.port.LoanScheduleRepaymentService;
import com.blubank.commons.types.util.*;
import com.blubank.commons.types.types.*;
import ir.rahgozin.loan.mobilebff.utils.MessageUtil;
import ir.rahgozin.loan.mobilebff.service.SelfFacadeService;
import ir.rahgozin.loan.mobilebff.service.mapper.SelfFacadeServiceMapper;
import ir.rahgozin.loan.mobilebff.utils.mapping.ByteStringUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.GeneralTypeUtils;
import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.StringUtil;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import solutions.saman.base.ResponseContext;
import solutions.saman.base.URI;
import solutions.saman.bluebank.LoanInstallment;
import solutions.saman.bluebank.*;
import solutions.saman.bluebank.services.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;


@Service
@Log4j2(topic = "service")
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SelfFacadeServiceImpl implements SelfFacadeService {
    CreditManagementService creditManagementService;
    ConfigService configService;
    LoanScheduleRepaymentService loanScheduleRepaymentService;
    LoanOriginationService loanOriginationService;
    LoanEstablishmentService loanEstablishmentService;
    ExternalService externalService;
    SelfFacadeServiceMapper mapper;
    ProtoMapperUtil protoMapperUtil;

    public LoanListAllResponse getCustomerLoans(LoanListAllRequest request) {
        String cif = SecurityUtils.getCif();
        String clientId = SecurityUtils.getContextAppUser().getUserName();
        List<String> visibleProductCodes = configService.getVisibleLoanApplicationsProductCodes(clientId).getValue();
        List<GetLoanApplicationDto> loanApplicationDtoList;
        Map<String, GetLoanDto> loanDtoMap;

        if (!request.getLoanQuery().getApplicationIdsList().isEmpty()) {
            String loanApplicationReference = request.getLoanQuery().getApplicationIds(0);
            GetLoanApplicationDto loanApplicationDto = loanOriginationService.getLoanApplicationByReference(loanApplicationReference);
            if (!visibleProductCodes.contains(loanApplicationDto.getCreditProductCode())) {
                throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
            }
            Optional<GetLoanDto> loanDto = loanEstablishmentService.getByLoanApplicationReference(loanApplicationReference)
                    .filter(getLoanDto -> getLoanDto.getLoanStatus().equals(LoanStatusEnum.ESTABLISHED.name())
                            || getLoanDto.getLoanStatus().equals(LoanStatusEnum.SETTLED.name())
                    );

            loanApplicationDtoList = List.of(loanApplicationDto);
            loanDtoMap = loanDto.map(getLoanDto -> Map.of(loanApplicationReference, getLoanDto)).orElse(Collections.emptyMap());
        } else if (!request.getLoanQuery().getIdsList().isEmpty()) {
            String loanAccountNumber = request.getLoanQuery().getIds(0).getRawValue();

            GetLoanDto loanDto = Optional.ofNullable(loanEstablishmentService.getByLoanAccountNumber(loanAccountNumber))
                    .filter(getLoanDto -> getLoanDto.getLoanStatus().equals(LoanStatusEnum.ESTABLISHED.name())
                            || getLoanDto.getLoanStatus().equals(LoanStatusEnum.SETTLED.name())
                    ).orElseThrow(() -> new RuntimeException(ResourceUtil.getMessage("loan.accountnumber.notfound", LocaleContextHolder.getLocale())));   // todo change runtime exception

            GetLoanApplicationDto loanApplicationDto = loanOriginationService.getLoanApplicationByReference(loanDto.getLoanApplicationReference());
            if (!visibleProductCodes.contains(loanApplicationDto.getCreditProductCode())) {
                throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
            }
            loanApplicationDtoList = List.of(loanApplicationDto);
            loanDtoMap = Map.of(loanDto.getLoanApplicationReference(), loanDto);
        } else {
            loanApplicationDtoList = loanOriginationService.getLoanApplicationsByCifAndProductCodes(cif, visibleProductCodes);
            loanDtoMap = loanEstablishmentService.getLoansByCifAndProductCodes(cif, visibleProductCodes).stream()
                    .filter(getLoanDto -> getLoanDto.getLoanStatus().equals(LoanStatusEnum.ESTABLISHED.name())
                                || getLoanDto.getLoanStatus().equals(LoanStatusEnum.SETTLED.name()))
                    .collect(Collectors.toMap(GetLoanDto::getLoanApplicationReference, getLoanDto -> getLoanDto));
        }

        LoanListAllResponse.Builder responseBuilder = LoanListAllResponse.newBuilder();
        loanApplicationDtoList.forEach(loanApplicationDto -> {
            if (Optional.ofNullable(loanDtoMap.get(loanApplicationDto.getLoanApplicationReference())).isPresent()) {
                responseBuilder.addLoans(buildLoan(loanApplicationDto, loanDtoMap.get(loanApplicationDto.getLoanApplicationReference())));
            } else {
                responseBuilder.addLoanApplications(buildLoanApplication(loanApplicationDto));
            }
        });
        return responseBuilder.setContext(buildResponseContext(request.getContext().getRequestId())).build();
    }

    public LoanListProductsResponse getCustomerProducts(LoanListProductsRequest request) {
        List<String> visibleProducts = configService.getVisibleProductCodes(SecurityUtils.getContextAppUser().getUserName()).getValue();
        List<GetAvailableProductDto> availableProducts = creditManagementService.getAllActiveAvailableProducts(SecurityUtils.getCif());
        List<LoanProduct> products = availableProducts.stream()
                .filter(availableProductDto -> visibleProducts.contains(availableProductDto.getCode()))
                .map(availableProduct -> mapper.toLoanProduct(availableProduct)).toList();

        return LoanListProductsResponse.newBuilder()
                .setContext(buildResponseContext(request.getContext().getRequestId()))
                .addAllLoanProducts(products)
                .build();
    }

    @Transactional
    public LoanCancelApplicationResponse cancelLoanApplication(String requestId, LoanCancelApplicationRequest request) {
        GetLoanApplicationDto getLoanApplicationDto = loanOriginationService.getLoanApplicationByReference(request.getLoanApplicationId());
        validateAccess(getLoanApplicationDto, SecurityUtils.getCif());
        validateCustomerCanCancel(getLoanApplicationDto);

        GetLoanApplicationDto cancelDto = loanOriginationService.cancelLoanApplication(requestId, request.getLoanApplicationId());

        LoanApplication.Builder loanApplication = mapper.toLoanApplication(cancelDto, getLayoutType(getLoanApplicationDto)).toBuilder();
        loanApplication.setStatus(LocalizedLoanApplicationStatus.newBuilder().setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_WITHDRAWN));
        loanApplication.setCurrentStep(LoanApplicationStep.newBuilder().setAlert(LoanApplicationStepAlert.newBuilder()
                .setDuration(Duration.newBuilder().setSeconds(5).build())
                .setMessage(MessageUtil.getMessage(MessageUtil.MessageKey.LOAN_APPLICATION_CANCEL_ALERT))
                .build()).build());

        return LoanCancelApplicationResponse.newBuilder().setLoanApplication(loanApplication.build())
                .setContext(buildResponseContext(ByteStringUtil.map(requestId)))
                .build();
    }

    public LoanInitiateApplicationResponse getLoanScheduleDataList(LoanInitiateApplicationRequest request) {
        String cif = SecurityUtils.getCif();
        String productId = protoMapperUtil.extractId(request.getLoanProductId());
        GetAvailableProductDto availableProduct = creditManagementService.getActiveAvailableProduct(cif, productId);
        List<String> visibleProductCodes = configService.getVisibleProductCodes(SecurityUtils.getContextAppUser().getUserName()).getValue();

        if (!visibleProductCodes.contains(availableProduct.getCode())) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
        }
        if (BigDecimalUtils.areEqual(availableProduct.getMaxAmount(), BigDecimal.ZERO)) {
            // todo prepare an alert message
            return buildAlertResponse("productRequestStatusReply.getStatus().getMessage()", request.getContext().getRequestId());
        }
        GetWhatifDto whatifDto = loanScheduleRepaymentService.getWhatif(productId, cif);
        LoanApplication loanApplication = LoanApplication.newBuilder()
                .setProduct(mapper.toLoanProduct(availableProduct))
                .setCurrentStep(LoanApplicationStep.newBuilder().setCustomizeProduct(LoanApplicationStepCustomizeProduct.newBuilder()
                        .setProductDescription(buildProductDescription(availableProduct))
                        .addAllPrincipalCustomizations(whatifDto.getLoanSchedules().stream()
                                .map(whatifItem -> mapper.toLoanApplicationCustomizationPrincipal(whatifItem)).
                                collect(Collectors.toList()))
                        .build()))
                .build();
        LoanApplication built = loanApplication.toBuilder().setProduct(loanApplication.getProduct().toBuilder().setPenaltyRate(protoMapperUtil.mapPercent(BigDecimal.ZERO))).build();

        return LoanInitiateApplicationResponse.newBuilder()
                .setContext(buildResponseContext(request.getContext().getRequestId()))
                .setLoanApplication(built)
                .build();
    }

    @Transactional
    public LoanInquiryApplicationResponse reInquiryLoanApplication(String requestId, LoanInquiryApplicationRequest request) {

        GetLoanApplicationDto loanApplicationDto = loanOriginationService.getLoanApplicationByReference(request.getLoanApplicationId());
        validateAccess(loanApplicationDto, SecurityUtils.getCif());
        GetLoanApplicationDto reInquiryDto = loanOriginationService.reInquiryLoanApplication(request.getLoanApplicationId());

        LoanApplication.Builder loanApplication = mapper.toLoanApplication(reInquiryDto, getLayoutType(loanApplicationDto)).toBuilder();
        loanApplication.setStatus(LocalizedLoanApplicationStatus.newBuilder()
                .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
                .setLocalizedDescription(MessageUtil.getMessage(MessageUtil.MessageKey.LOAN_APPLICATION_STATUS_WAITING_FOR_INQUIRY)));

        LoanApplicationStepInquiryWaiting.Builder loanApplicationStepInquiryWaiting = LoanApplicationStepInquiryWaiting.newBuilder();
        String reInquiryMessage = String.format(MessageUtil.getMessage(MessageUtil.MessageKey.LOAN_APPLICATION_INQUIRY_WAITING),
                ListFormatter.getInstance(new Locale("fa")).format(reInquiryDto.getLoanApplicationStatusDescList()));
        loanApplicationStepInquiryWaiting.setMessage(reInquiryMessage);
        loanApplication.setCurrentStep(LoanApplicationStep.newBuilder().setInquiryWaiting(loanApplicationStepInquiryWaiting).build());

        return LoanInquiryApplicationResponse.newBuilder().setLoanApplication(loanApplication.build())
                .setContext(buildResponseContext(ByteStringUtil.map(requestId)))
                .build();
    }

    public LoanListInstallmentsResponse getListInstallments(LoanListInstallmentsRequest request) {
        String loanAccountNumber = request.getLoanInstallmentQuery().getAccountIdsList().get(0).getRawValue();
        GetRepaymentDto repaymentDto = loanScheduleRepaymentService.getRepayments(loanAccountNumber);
        LoanListInstallmentsResponse.Builder response = LoanListInstallmentsResponse.newBuilder();

        AtomicReference<BigDecimal> aggregatedUnpaidRepaymentAmount = new AtomicReference<>(BigDecimal.ZERO);
        AtomicReference<BigDecimal> aggregatedUnpaidPenaltyAmount = new AtomicReference<>(BigDecimal.ZERO);
        response.addAllLoanInstallments(repaymentDto.getRepayments().stream().map(installment -> {
            aggregatedUnpaidRepaymentAmount.updateAndGet(previousAmount -> previousAmount.add(installment.getUnpaidRepaymentAmount()));
            aggregatedUnpaidPenaltyAmount.updateAndGet(previousAmount -> previousAmount.add(installment.getUnpaidPenaltyAmount()));

            LoanInstallmentAmounts.Builder loanInstallmentAmounts = LoanInstallmentAmounts.newBuilder();
            if (BigDecimalUtils.isGreaterThan(aggregatedUnpaidPenaltyAmount.get(), BigDecimal.ZERO)) {
                loanInstallmentAmounts.setCumulativeOverallPenaltyAmount(new BAmount(aggregatedUnpaidPenaltyAmount.get().toString(), LocaleContextHolder.getLocale()).toProto());
            } else {
                loanInstallmentAmounts.clearCumulativeOverallPenaltyAmount();
            }
            return LoanInstallment.newBuilder()
                    .setAccountId(protoMapperUtil.mapAccountNumber(loanAccountNumber))
                    .setOrdinalNumber(installment.getRepaymentNumber())
                    .setStatus(resolveInstallmentStatus(installment))
                    .setAmounts(loanInstallmentAmounts
                            .setAmount(protoMapperUtil.mapAmount(installment.getRepaymentAmount().subtract(installment.getUnpaidPenaltyAmount())))
                            .setRepaymentAmount(protoMapperUtil.mapAmount(aggregatedUnpaidRepaymentAmount.get().subtract(aggregatedUnpaidPenaltyAmount.get())))
                            .setActualRepaymentAmount(protoMapperUtil.mapAmount(aggregatedUnpaidRepaymentAmount.get()))
                            .build())
                    .setDates(LoanInstallmentDates.newBuilder()
                            .setDueDate(protoMapperUtil.mapDateTime(installment.getDueDate()))
                            .build())
                    .build();
        }).collect(Collectors.toList()));

        if (response.getLoanInstallmentsCount() > 0) {
            LoanInstallment.Builder lastInstallment = response.getLoanInstallments(response.getLoanInstallmentsCount() - 1).toBuilder();
            LoanInstallmentAmounts.Builder lastInstallmentAmounts = lastInstallment.getAmounts().toBuilder();
            if (BigDecimalUtils.isZero(repaymentDto.getCustomerSavedInterest())) {
                lastInstallmentAmounts.clearDiscountAmount();
            } else {
                lastInstallmentAmounts.setDiscountAmount(protoMapperUtil.mapAmount(repaymentDto.getCustomerSavedInterest()));
            }
            lastInstallmentAmounts.setActualRepaymentAmount(protoMapperUtil.mapAmount(repaymentDto.getSettlementAmount()))
                    .build();
            lastInstallment.setAmounts(lastInstallmentAmounts)
                    .build();
            response.setLoanInstallments(response.getLoanInstallmentsCount() - 1, lastInstallment);
        }
        return response.setContext(buildResponseContext(request.getContext().getRequestId())).build();
    }

    @Transactional
    public LoanRegisterApplicationResponse registerLoanApplication(String requestId, LoanRegisterApplicationRequest request) {
        String cif = SecurityUtils.getCif();
        CreateLoanApplicationCommand createLoanApplicationCommand = mapper.toCreateLoanApplicationCommand(cif, request);
        createLoanApplicationCommand.setFundingAccount(externalService.getAccountInfo(cif).getFindingAccountNumber());
        createLoanApplicationCommand.setRepaymentTenor(new TenorDto(TenorCode.MONTH, 1));
        GetLoanApplicationDto loanApplicationDto = loanOriginationService.createLoanApplication(requestId, createLoanApplicationCommand);
        return LoanRegisterApplicationResponse.newBuilder()
                .setContext(buildResponseContext(ByteString.copyFrom(requestId, StandardCharsets.UTF_8)))
                .setLoanApplication(buildLoanApplication(loanApplicationDto))
                .build();
    }

    @Transactional
    public LoanSignContractResponse signContract(String requestId, LoanSignContractRequest request) {
        GetLoanApplicationDto getLoanApplicationDto = loanOriginationService.getLoanApplicationByReference(request.getLoanApplicationId());
        validateAccess(getLoanApplicationDto, SecurityUtils.getCif());
        SignLoanApplicationCommand signCommand = mapper.mapSignLoanApplicationCommand(requestId, request);
        if (request.hasChallenge()) {
            signCommand.setSignature(Base64.getEncoder().encodeToString(request.getChallenge().getSignature().toByteArray()));
        }
        GetLoanApplicationDto loanApplicationDto = loanOriginationService.signLoanApplication(signCommand);
        return LoanSignContractResponse.newBuilder()
                .setLoanApplication(buildLoanApplication(loanApplicationDto))
                .setContext(buildResponseContext(ByteString.copyFrom(requestId, StandardCharsets.UTF_8)))
                .build();
    }

    public ContractGetTermsResponse getContractTerms(String requestId, ContractGetTermsRequest request) {
        if (!request.getContractNumber().contains("/"))
            throw new RuntimeException(ResourceUtil.getMessage("loan.autopayment.contract.number.alert", LocaleContextHolder.getLocale()));
        if (!request.getContentType(0).contains("/"))
            throw new RuntimeException(ResourceUtil.getMessage("loan.contract.contenttype.alert", LocaleContextHolder.getLocale()));
        String reportType;
        switch (request.getContentType(0)) {
            case "text/html; charset=utf-8":
                reportType = "HTML";
                break;
            case "application/pdf":
                reportType = "PDF";
                break;
            default:
                throw new RuntimeException(ResourceUtil.getMessage("loan.contract.no.such.contenttype", LocaleContextHolder.getLocale()));
        }

        String loanApplicationRef = request.getContractNumber().split("/")[0];
        CreateContractDownloadLinkCommand command
                = new CreateContractDownloadLinkCommand(loanApplicationRef, CreateContractDownloadLinkCommand.ReportType.valueOf(reportType));
        String downloadLink = loanOriginationService.createCustomerContractDownloadLink(command);

        return ContractGetTermsResponse.newBuilder()
                .setDownloadUri(URI.newBuilder().setAbsoluteString(downloadLink).build())
                .setContext(buildResponseContext(ByteString.copyFrom(requestId, StandardCharsets.UTF_8)))
                .build();
    }

    public LoanGetSignatureDataResponse getPdfContractHash(String requestId, LoanGetSignatureDataRequest request) {
        CreateContractDraftCommand createContractDraftCommand = mapper.toCreateContractDraftCommand(requestId, request);
        DraftContractDto draftContractDto = loanOriginationService.createContractDraft(createContractDraftCommand);
        return LoanGetSignatureDataResponse.newBuilder()
                .setMessageDigest(GeneralTypeUtils.base64StringToByteArray(draftContractDto.getHash()))
                .setContext(buildResponseContext(ByteString.copyFrom(requestId, StandardCharsets.UTF_8)))
                .build();
    }

    private LoanInstallmentStatus resolveInstallmentStatus(GetRepaymentDto.GetRepaymentItemDto installment) {
        switch (installment.getRepaymentStatus()) {
            case "UNPAID":
                if (installment.getDueDate().isBefore(CurrentDateUtils.getCurrentLocalDate())) {
                    return LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_DUE;
                } else {
                    return LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_UN_MATURED;
                }
            case "PARTIAL_PAID":
                if (installment.getDueDate().isBefore(CurrentDateUtils.getCurrentLocalDate())) {
                    return LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_DUE_PARTIALLY_REPAID;
                } else {
                    return LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_PARTIALLY_REPAID;
                }
            case "PAID":
                return LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_REPAID;
            default:
                throw new IllegalStateException("Unexpected value: " + installment.getRepaymentStatus());
        }
    }

    private String getCustomerFullName(String cif) {
        return externalService.getAccountInfo(cif).getFullName();
    }

    private String generateGreetingMessage(String cif) {
        // todo check usage of this method in loan list (be careFull about calling it in a loop)
        return getCustomerFullName(cif) + " " + ResourceUtil.getMessage("loan.greeting.word", LocaleContextHolder.getLocale());
    }

    private ResponseContext buildResponseContext(ByteString requestId) {
        return ResponseContext.newBuilder()
                .setCorrelationId(ByteString.copyFrom(UUID.randomUUID().toString(), StandardCharsets.UTF_8))
                .setRequestId(requestId)
                .setStatus(Status.newBuilder().setCode(0).build())
                .build();
    }

    private LoanInitiateApplicationResponse buildAlertResponse(String alertMessage, ByteString requestId) {
        return LoanInitiateApplicationResponse.newBuilder()
                .setContext(buildResponseContext(requestId))
                .setLoanApplication(LoanApplication.newBuilder()
                        .setCurrentStep(LoanApplicationStep.newBuilder()
                                .setAlert(LoanApplicationStepAlert.newBuilder()
                                        .setMessage(alertMessage)
                                        .setDuration(Duration.newBuilder().setSeconds(5).build())
                                        .build())
                                .build())
                        .build())
                .build();
    }

    private String buildProductDescription(GetAvailableProductDto availableProduct) {
        return String.format(ResourceUtil.getMessage("loan.whatif.product.description", LocaleContextHolder.getLocale()),
                availableProduct.getName(),
                NumberUtil.convert(availableProduct.getMaxAmount(), LocaleContextHolder.getLocale()),
                new BDecimalValue(availableProduct.getMaxInstallmentCount().toString(), LocaleContextHolder.getLocale()).getLocalizedDescription());
    }

    private LoanApplication buildLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        switch (loanApplicationDto.getLoanApplicationStatus()) {
            case "WAITING_FOR_INQUIRY":
                return buildWaitingForInquiryLoanApplication(loanApplicationDto);
            case "WAITING_FOR_SIGN":
                return buildWaitingForSignLoanApplication(loanApplicationDto);
            case "INQUIRY_REJECTED":
                return buildInquiryRejectedLoanApplication(loanApplicationDto);
            case "INQUIRY_EXPIRED":
                return buildInquiryExpiredLoanApplication(loanApplicationDto);
            case "APPLICATION_EXPIRED":
                return buildExpiredLoanApplication(loanApplicationDto);
            case "APPLICATION_CANCELED":
                return buildCanceledLoanApplication(loanApplicationDto);
            case "WAITING_FOR_ESTABLISH":
                return buildWaitingForEstablishedLoanApplication(loanApplicationDto);
            case "ESTABLISHED":
                Optional<GetLoanDto> loanDto = loanEstablishmentService.getByLoanApplicationReference(loanApplicationDto.getLoanApplicationReference());
                return buildEstablishedLoanApplication(loanApplicationDto, loanDto.orElseThrow());
            default:
                throw new IllegalStateException("Unexpected value: " + loanApplicationDto.getLoanApplicationStatus());
        }
    }

    private LoanApplication buildWaitingForSignLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        String signMessage = ResourceUtil.getMessage("loan.application.status.waiting.for.sign", LocaleContextHolder.getLocale());
        LoanApplicationStep.Builder loanApplicationStep = LoanApplicationStep.newBuilder();
        if (configService.isDigitalSignatureRequired(loanApplicationDto.getCreditProductCode()).getValue()) {
            loanApplicationStep.setAgreementWithSign(LoanApplicationStepAgreementWithSign.newBuilder()
                            .setContractNumber(loanApplicationDto.getLoanApplicationReference().concat("/"))
                            .build())
                    .build();

        } else {
            loanApplicationStep.setAgreement(LoanApplicationStepAgreement.newBuilder()
                            .setContractNumber(loanApplicationDto.getLoanApplicationReference().concat("/"))
                            .build())
                    .build();
        }
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto)).toBuilder()
                .setCurrentStep(loanApplicationStep)
                .setStatus(LocalizedLoanApplicationStatus
                        .newBuilder()
                        .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
                        .setLocalizedDescription(signMessage)
                        .build())
                .build();
    }

    private LoanApplication buildInquiryRejectedLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        LoanApplicationStepInquiryResult.Builder stepBuilder = LoanApplicationStepInquiryResult.newBuilder();
        String inquiryRejectedMessage = ResourceUtil.getMessage("loan.application.status.inquiry.rejected", LocaleContextHolder.getLocale());
        stepBuilder.setGreetingMessage(generateGreetingMessage(loanApplicationDto.getCif()));
        stepBuilder.setLastInquiryTime(protoMapperUtil.mapDateTime(loanApplicationDto.getLastInquiryDate()));
        stepBuilder.setPrincipalAmount(protoMapperUtil.mapAmount(loanApplicationDto.getLoanPrincipalAmount()));
        stepBuilder.setStatus(LocalizedLoanApplicationStatus.newBuilder()
                .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_DENIED)
                .setLocalizedDescription(inquiryRejectedMessage));
        if (loanApplicationDto.getLastInquiryDate().plusMinutes(loanApplicationDto.getInquiryCoolDownDuration()).isAfter(CurrentDateUtils.getCurrentZonedDateTime())) {
            String message = String.format(
                    ResourceUtil.getMessage("loan.application.inquiry.result.message.INQUIRY_REJECTED.false", LocaleContextHolder.getLocale()),
                    ListFormatter.getInstance(new Locale("fa")).format(loanApplicationDto.getLoanApplicationStatusDescList()));
            stepBuilder.setMessage(message);
            stepBuilder.setInquiryAvailable(false);
        } else {
            String message = String.format(
                    ResourceUtil.getMessage("loan.application.inquiry.result.message.INQUIRY_REJECTED.true", LocaleContextHolder.getLocale()),
                    ListFormatter.getInstance(new Locale("fa")).format(loanApplicationDto.getLoanApplicationStatusDescList()));
            stepBuilder.setMessage(message);
            stepBuilder.setInquiryAvailable(true);
        }
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto)).toBuilder()
                .setCurrentStep(LoanApplicationStep.newBuilder().setInquiryResult(stepBuilder))
                .setStatus(LocalizedLoanApplicationStatus
                        .newBuilder()
                        .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
                        .setLocalizedDescription(inquiryRejectedMessage)
                        .build())
                .build();
    }

    private LoanApplication buildInquiryExpiredLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        LoanApplicationStepInquiryResult.Builder stepBuilder = LoanApplicationStepInquiryResult.newBuilder();
        String inquiryExpiredMessage = ResourceUtil.getMessage("loan.application.inquiry.expired", LocaleContextHolder.getLocale());
        stepBuilder.setGreetingMessage(generateGreetingMessage(loanApplicationDto.getCif()));
        stepBuilder.setLastInquiryTime(protoMapperUtil.mapDateTime(loanApplicationDto.getLastInquiryDate()));
        stepBuilder.setPrincipalAmount(protoMapperUtil.mapAmount(loanApplicationDto.getLoanPrincipalAmount()));
        stepBuilder.setStatus(LocalizedLoanApplicationStatus.newBuilder()
                .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
                .setLocalizedDescription(inquiryExpiredMessage));
        String message = ResourceUtil.getMessage("loan.application.inquiry.result.message.INQUIRY_EXPIRED", LocaleContextHolder.getLocale());
        stepBuilder.setMessage(message);
        stepBuilder.setInquiryAvailable(true);
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto)).toBuilder()
                .setCurrentStep(LoanApplicationStep.newBuilder().setInquiryResult(stepBuilder))
                .setStatus(LocalizedLoanApplicationStatus
                        .newBuilder()
                        .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
                        .setLocalizedDescription(inquiryExpiredMessage)
                        .build())
                .build();
    }

    private LoanApplication buildExpiredLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto)).toBuilder()
                .setCurrentStep(LoanApplicationStep.newBuilder()
                        .setAlert(LoanApplicationStepAlert.newBuilder()
                                .setMessage(ResourceUtil.getMessage("loan.application.expired.alert", LocaleContextHolder.getLocale()))
                                .build()).build())
                .setStatus(LocalizedLoanApplicationStatus
                        .newBuilder()
                        .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_EXPIRED)
                        .setLocalizedDescription(ResourceUtil.getMessage("loan.application.status.application.expired", LocaleContextHolder.getLocale()))
                        .build())
                .build();
    }

    private LoanApplication buildCanceledLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        String appCancelMessage = ResourceUtil.getMessage("loan.application.status.application.canceled", LocaleContextHolder.getLocale());
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto)).toBuilder()
                .setCurrentStep(LoanApplicationStep.newBuilder()
                        .setAlert(LoanApplicationStepAlert.newBuilder()
                                .setMessage(ResourceUtil.getMessage("loan.application.cancel.alert", LocaleContextHolder.getLocale()))
                                .build()).build())
                .setStatus(LocalizedLoanApplicationStatus
                        .newBuilder()
                        .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_WITHDRAWN)
                        .setLocalizedDescription(appCancelMessage)
                        .build())
                .build();
    }

    private LoanApplication buildEstablishedLoanApplication(GetLoanApplicationDto loanApplicationDto, GetLoanDto loanDto) {
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto)).toBuilder()
                .setStatus(LocalizedLoanApplicationStatus.newBuilder()
                        .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_ACTIVE)
                        .setLocalizedDescription(ResourceUtil.getMessage("loan.application.status.established", LocaleContextHolder.getLocale())))
                .setCurrentStep(LoanApplicationStep.newBuilder()
                        .setDisbursement(LoanApplicationStepDisbursement.newBuilder()
                                .setGreetingMessage(generateGreetingMessage(loanApplicationDto.getCif()))
                                .setLoan(buildLoan(loanApplicationDto, loanDto))
                                .setAutoPaymentIntervalText(StringUtil.formatToOrdinalDate(LocalDate.parse(loanApplicationDto.getLoanApplicationDate())))
                                .build())
                        .build())
                .build();
    }

    private LoanApplication buildWaitingForInquiryLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto)).toBuilder()
                .setCurrentStep(LoanApplicationStep.newBuilder()
                        .setInquiryWaiting(LoanApplicationStepInquiryWaiting.newBuilder()
                                .setMessage(ResourceUtil.getMessage("loan.application.inquiry.waiting", LocaleContextHolder.getLocale()))
                                .build())
                        .build())
                .setStatus(LocalizedLoanApplicationStatus.newBuilder()
                        .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
                        .setLocalizedDescription(ResourceUtil.getMessage("loan.application.status.waiting.for.inquiry", LocaleContextHolder.getLocale()))
                        .build())
                .build();
    }

    private LoanApplication buildWaitingForEstablishedLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto)).toBuilder()
                .setCurrentStep(LoanApplicationStep.newBuilder()
                        .setDisbursementWaiting(LoanApplicationStepDisbursementWaiting.newBuilder()
                                .setGreetingMessage(generateGreetingMessage(loanApplicationDto.getCif()))
                                .setMessage(ResourceUtil.getMessage("loan.application.disbursement.waiting", LocaleContextHolder.getLocale()))
                                .setPrincipalAmount(protoMapperUtil.mapAmount(loanApplicationDto.getLoanPrincipalAmount()))
                                .setAutoPaymentEnabled(true)
                                .setContractNumber(loanApplicationDto.getLoanApplicationReference().concat("/"))
                                .build())
                        .build())
                .setStatus(LocalizedLoanApplicationStatus
                        .newBuilder()
                        .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
                        .setLocalizedDescription(ResourceUtil.getMessage("loan.application.status.waiting.for.established", LocaleContextHolder.getLocale()))
                        .build())
                .build();
    }

    private Loan buildLoan(GetLoanApplicationDto loanApplicationDto, GetLoanDto loanDto) {
        switch (loanDto.getLoanStatus()) {
            case ("SETTLED") -> {
                return buildSettledLoan(loanApplicationDto, loanDto);
            }
            case ("ESTABLISHED") -> {
                return buildEstablishedLoan(loanApplicationDto, loanDto);
            }
            default -> throw new IllegalStateException("Unexpected value: " + loanApplicationDto.getLoanApplicationStatus());
        }
    }

    private Loan buildSettledLoan(GetLoanApplicationDto loanApplicationDto, GetLoanDto loanDto) {
        return mapper.mapLoan(loanApplicationDto, loanDto, getLayoutType(loanApplicationDto)).toBuilder()
                .setStatus(LocalizedLoanStatus.newBuilder().setRawValue(LoanStatus.LOAN_STATUS_MATURED)
                        .setLocalizedDescription(MessageUtil.getMessage(MessageUtil.MessageKey.LONA_APPLICATION_SETTLED_STATUS)).build())
                .build();
    }

    private Loan buildEstablishedLoan(GetLoanApplicationDto loanApplicationDto, GetLoanDto loanDto) {
        Loan.Builder loanBuilder = mapper.mapLoan(loanApplicationDto, loanDto, getLayoutType(loanApplicationDto)).toBuilder();
        int partialId = loanDto.getHasPartialPaid() ? 1 : 0;
        List<LoanAggregatedInstallment> loanAggregatedInstallments;
        if(loanDto.getHasPartialPaid()) {
            loanAggregatedInstallments = Arrays.asList(
                    LoanAggregatedInstallment.newBuilder()
                            .setCount(1)
                            .setInstallmentStatus(LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_PARTIALLY_REPAID).build(),
                    LoanAggregatedInstallment.newBuilder()
                            .setCount(loanDto.getNumberOfRepayments() - partialId - loanDto.getNumberOfPaidRepayments())
                            .setInstallmentStatus(LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_UN_MATURED).build(),
                    LoanAggregatedInstallment.newBuilder()
                            .setCount(loanDto.getNumberOfPaidRepayments())
                            .setInstallmentStatus(LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_REPAID).build());
        } else {
            loanAggregatedInstallments = Arrays.asList(
                    LoanAggregatedInstallment.newBuilder()
                            .setCount(loanDto.getNumberOfRepayments() - partialId - loanDto.getNumberOfPaidRepayments())
                            .setInstallmentStatus(LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_UN_MATURED).build(),
                    LoanAggregatedInstallment.newBuilder()
                            .setCount(loanDto.getNumberOfPaidRepayments())
                            .setInstallmentStatus(LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_REPAID).build());
        }

        if (loanDto.getAutomaticRepaymentStatus().equals("M")) {
            loanBuilder.clearAutoPayment();
        } else {
            loanBuilder.setAutoPayment(ContractLoanAutoPayment.newBuilder()
                    .setToAccount(new BluAccountNumber(loanDto.getLoanAccountNumber()).toProto())
                    .build());
        }
        loanBuilder.setStatus(LocalizedLoanStatus.newBuilder().setRawValue(LoanStatus.LOAN_STATUS_ACTIVE)
                        .setLocalizedDescription(buildLoanDescription(loanDto))
                        .build())
                .setRepresentations(AccountExternalRepresentation.newBuilder()
//                        .setIban(new BIban(loanDto.getLoanAccountNumber()).toProto()) // todo iban?
                        .build())
                .addAllLoanInstallmentAggregations(loanAggregatedInstallments)
                .setContractNumber(loanApplicationDto.getLoanApplicationReference().concat("/").concat(loanDto.getLoanAccountNumber()))
                .setAutoPaymentIntervalText(StringUtil.formatToOrdinalDate(loanDto.getDisburseDate()))
                .build();

        return loanBuilder.build();
    }

    private String buildLoanDescription(GetLoanDto loanDto) {
        if (loanDto.getNextRepaymentDate().isBefore(CurrentDateUtils.getCurrentLocalDate())) { //Loan repayment due date has passed
            return ResourceUtil.getMessage("loan.status.arrears.stage", LocaleContextHolder.getLocale());

        } else if (loanDto.getNextRepaymentDate().isEqual(CurrentDateUtils.getCurrentLocalDate())) { //Loan repayment due date is today
            return ResourceUtil.getMessage("loan.status.due.date.has.arrived", LocaleContextHolder.getLocale());

        } else { //Loan repayment due date has not arrived
            if (loanDto.getAutomaticRepaymentStatus().equals("A")) {
                return ResourceUtil.getMessage("loan.status.automatic.repayment", LocaleContextHolder.getLocale())
                        + " " + protoMapperUtil.mapDateTime(loanDto.getNextRepaymentDate()).getFormattedDate().getRelativeDayDistance();
            } else {
                return ResourceUtil.getMessage("loan.status.manual.repayment", LocaleContextHolder.getLocale())
                        + " " + protoMapperUtil.mapDateTime(loanDto.getNextRepaymentDate()).getFormattedDate().getRelativeDayDistance();
            }
        }
    }

    private LoanLayoutType getLayoutType(GetLoanApplicationDto getLoanApplicationDto) {
        return configService.getLoanLayoutType(mapper.mapGetHierarchicalConfigCommand(getLoanApplicationDto)).getValue();
    }

    private void validateCustomerCanCancel(GetLoanApplicationDto loanApplicationDto) {
        if (!configService.canCustomerCancel(mapper.mapGetHierarchicalConfigCommand(loanApplicationDto)).getValue()) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED, loanApplicationDto.getLoanApplicationReference()); // todo exception handling
        }
    }

    private void validateAccess(GetLoanApplicationDto loanApplication, String cif) {
        if (!loanApplication.getCif().equals(cif)) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
        }
    }
}