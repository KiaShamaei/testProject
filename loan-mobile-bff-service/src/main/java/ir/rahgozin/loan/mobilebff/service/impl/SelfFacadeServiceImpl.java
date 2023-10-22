package ir.rahgozin.loan.mobilebff.service.impl;

import com.blubank.commons.types.types.BDecimalValue;
import com.blubank.commons.types.types.BIban;
import com.blubank.commons.types.types.BluAccountNumber;
import com.blubank.commons.types.util.NumberUtil;
import com.google.common.base.Splitter;
import com.google.protobuf.ByteString;
import com.google.protobuf.Duration;
import com.google.rpc.Status;
import com.ibm.icu.number.NumberFormatter;
import com.ibm.icu.text.ListFormatter;
import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.dto.TenorCode;
import ir.rahgozin.loan.common.dto.TenorDto;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.loaninterface.config.model.enumuration.LoanLayoutType;
import ir.rahgozin.loan.loaninterface.config.port.ConfigService;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.loaninterface.establishment.model.enumuration.AutoRepaymentChangeLevel;
import ir.rahgozin.loan.loaninterface.establishment.model.enumuration.AutomaticRepaymentStatus;
import ir.rahgozin.loan.loaninterface.establishment.model.enumuration.DisburseTypeEnum;
import ir.rahgozin.loan.loaninterface.establishment.port.LoanEstablishmentService;
import ir.rahgozin.loan.loaninterface.externalservice.port.AccountPort;
import ir.rahgozin.loan.loaninterface.loanorigination.model.command.CreateContractDownloadLinkCommand;
import ir.rahgozin.loan.loaninterface.loanorigination.model.command.CreateContractDraftCommand;
import ir.rahgozin.loan.loaninterface.loanorigination.model.command.CreateLoanApplicationCommand;
import ir.rahgozin.loan.loaninterface.loanorigination.model.command.SignLoanApplicationCommand;
import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.DraftContractDto;
import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.loaninterface.loanorigination.port.LoanOriginationService;
import ir.rahgozin.loan.loaninterface.loanschedulerepayment.model.dto.GetInstallmentsDto;
import ir.rahgozin.loan.loaninterface.loanschedulerepayment.model.dto.GetWhatifDto;
import ir.rahgozin.loan.loaninterface.loanschedulerepayment.model.dto.InstallmentDto;
import ir.rahgozin.loan.loaninterface.loanschedulerepayment.port.LoanScheduleRepaymentService;
import ir.rahgozin.loan.loaninterface.onboarding.dto.AvailableProductDto;
import ir.rahgozin.loan.loaninterface.onboarding.port.ProductOnboardingPort;
import ir.rahgozin.loan.mobilebff.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.mobilebff.model.BFFConfiguration;
import ir.rahgozin.loan.mobilebff.model.BannerAlert;
import ir.rahgozin.loan.mobilebff.model.ProductHint;
import ir.rahgozin.loan.mobilebff.model.entity.Hint;
import ir.rahgozin.loan.mobilebff.model.entity.Product;
import ir.rahgozin.loan.mobilebff.model.enumuration.*;
import ir.rahgozin.loan.mobilebff.service.*;
import ir.rahgozin.loan.mobilebff.service.mapper.SelfFacadeServiceMapper;
import ir.rahgozin.loan.mobilebff.service.product.ProductService;
import ir.rahgozin.loan.mobilebff.utils.ImageAssetFactory;
import ir.rahgozin.loan.mobilebff.utils.MessageUtil;
import ir.rahgozin.loan.mobilebff.utils.ProtoMathUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.ByteStringUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.GeneralTypeUtils;
import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.StringMapperUtil;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import solutions.saman.base.ResponseContext;
import solutions.saman.base.URI;
import solutions.saman.bluebank.*;
import solutions.saman.bluebank.services.*;

import javax.annotation.Nullable;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


@Service
@Log4j2(topic = "service")
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SelfFacadeServiceImpl implements SelfFacadeService {
    ProductOnboardingPort onboardingPort;
    ConfigService configService;
    LoanScheduleRepaymentService loanScheduleRepaymentService;
    LoanOriginationService loanOriginationService;
    LoanEstablishmentService loanEstablishmentService;
    AccountPort accountPort;
    SelfFacadeServiceMapper mapper;
    ProtoMapperUtil protoMapperUtil;
    ProtoMathUtil protoMathUtil;
    StringMapperUtil stringMapperUtil;
    final BFFConfigurationService bFFConfigurationService;
    final LoyaltyCardBlackListService loyaltyCardBlackListService;
    ProductService productService;
    HintProfileService hintProfileService;
    ImageAssetFactory imageAssetFactory;

    @Override
    public LoanListAllResponse getCustomerLoans(LoanListAllRequest request) {
        if (!request.getLoanQuery().getApplicationIdsList().isEmpty()) {
            String loanApplicationReference = request.getLoanQuery().getApplicationIds(0);
            return getCustomerLoanByLoanApplicationReference(loanApplicationReference);
        } else if (!request.getLoanQuery().getIdsList().isEmpty()) {
            String loanAccountNumber = request.getLoanQuery().getIds(0).getRawValue();
            return getCustomerLoanByLoanAccountNumber(loanAccountNumber);
        } else {
            return getCustomerLoans();
        }
    }

    @Override
    public LoanListAllResponse getCustomerLoans() {
        String cif = SecurityUtils.getCif();
        List<String> visibleProductCodes = productService.getVisibleInListProductCodes().stream().map(Product::getCode).toList();
        List<GetLoanApplicationDto> loanApplicationDtoList;
        Map<String, LoanSummaryDto> loanDtoMap;

        loanDtoMap = loanEstablishmentService.getLoanSummaryByCif(cif).stream()
            .filter(this::filterActiveLoan)
            .filter(summaryDto -> hasSelfRepaymentParticipate(summaryDto) || visibleProductCodes.contains(summaryDto.getCreditProductCode()))
            .collect(Collectors.toMap(LoanSummaryDto::getLoanApplicationReference, getLoanDto -> getLoanDto));

        loanApplicationDtoList = loanOriginationService.getLoanApplicationsByCif(cif).stream()
                .filter(this::filterValidLoanApplication)
                .filter(loanApplicationDto -> Objects.nonNull(loanDtoMap.get(loanApplicationDto.getLoanApplicationReference())) ||
                        visibleProductCodes.contains(loanApplicationDto.getCreditProductCode()))
                .collect(Collectors.toList());

        LoanListAllResponse.Builder responseBuilder = LoanListAllResponse.newBuilder();
        loanApplicationDtoList.forEach(loanApplicationDto ->
               addLoanOrLoanApplication(responseBuilder, loanApplicationDto, loanDtoMap.get(loanApplicationDto.getLoanApplicationReference()))
        );
        return responseBuilder.setContext(buildResponseContext(null)).build();
    }

    @Override
    public LoanListAllResponse getCustomerLoanByLoanAccountNumber(String loanAccountNumber) {
        List<String> visibleProductCodes = productService.getVisibleInListProductCodes().stream().map(Product::getCode).toList();

        LoanSummaryDto loanDto = loanEstablishmentService.getLoanSummary(loanAccountNumber)
                .filter(this::filterActiveLoan).stream().findFirst()
                .orElseThrow(() -> new RuntimeException(MessageUtil.getMessage(MessageKey.LONA_ACCOUNT_NUMBER_NOT_FOUND)));   // todo change runtime exception

        GetLoanApplicationDto loanApplicationDto = loanOriginationService.getLoanApplicationByReference(loanDto.getLoanApplicationReference());
        if (!visibleProductCodes.contains(loanApplicationDto.getCreditProductCode())) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
        }

        LoanListAllResponse.Builder responseBuilder = LoanListAllResponse.newBuilder();
        addLoanOrLoanApplication(responseBuilder, loanApplicationDto, loanDto);
        return responseBuilder.setContext(buildResponseContext(null)).build();
    }

    @Override
    public LoanListAllResponse getCustomerLoanByLoanApplicationReference(String loanApplicationReference) {
        GetLoanApplicationDto loanApplicationDto = loanOriginationService.getLoanApplicationByReference(loanApplicationReference);
        if (!filterValidLoanApplication(loanApplicationDto)) {
            throw new RuntimeException(MessageUtil.getMessage(MessageKey.LONA_APPLICATION_NOT_FOUND));
        }
        List<String> visibleProductCodes = productService.getVisibleInListProductCodes().stream().map(Product::getCode).toList();

        if (!visibleProductCodes.contains(loanApplicationDto.getCreditProductCode())) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
        }

        Optional<LoanSummaryDto> loanDto = loanEstablishmentService.getLoanSummaryByReferenceNumber(loanApplicationReference)
                .filter(this::filterActiveLoan);

        LoanListAllResponse.Builder responseBuilder = LoanListAllResponse.newBuilder();
        addLoanOrLoanApplication(responseBuilder, loanApplicationDto, loanDto.orElse(null));
        return responseBuilder.setContext(buildResponseContext(null)).build();
    }

    private void addLoanOrLoanApplication(LoanListAllResponse.Builder builder,
                                          GetLoanApplicationDto loanApplicationDto,
                                          @Nullable LoanSummaryDto loanSummaryDto) {
        if (Optional.ofNullable(loanSummaryDto).isEmpty()) {
            builder.addLoanApplications(buildLoanApplication(loanApplicationDto));
        } else if (loanSummaryDto.getStatus() == LoanSummaryDto.Status.CANCELED) {
            builder.addLoanApplications(buildCanceledLoanApplication(loanApplicationDto));
        } else {
            builder.addLoans(buildLoan(loanApplicationDto, loanSummaryDto));
        }
    }

    @Override
    public LoanListProductsResponse getCustomerProducts(LoanListProductsRequest request) {
        String cif = SecurityUtils.getCif();
        List<String> visibleProducts = productService.getVisibleBannerProductCodes().stream().map(Product::getCode).toList();
        List<AvailableProductDto> availableProducts = onboardingPort.getAvailableProducts(cif);
        boolean isLoyaltyCardActive = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.LOYALTY_CARD_ACTIVATION_STATUS).getBooleanValue();
        String loyaltyCardProductCodes = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.LOYALTY_CARD_PRODUCT_CODES).getStringValue();
        String productBannerTitle = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.PRODUCT_BANNER_TITLE).getStringValue();
        List<String> commaSeparatedLoyaltyCardProductCodes = Splitter.on(",").trimResults().splitToList(loyaltyCardProductCodes);
        List<LoanProduct> loanProducts = new ArrayList<>();

        addLoyaltyBannerToLoanProducts(availableProducts, commaSeparatedLoyaltyCardProductCodes, loanProducts, isLoyaltyCardActive, cif);

        loanProducts.addAll(availableProducts.stream()
                .filter(availableProductDto -> visibleProducts.contains(availableProductDto.getCode()))
                .sorted(Comparator.comparing(availableProduct -> commaSeparatedLoyaltyCardProductCodes.contains(availableProduct.getCode()) ? -1 : 1))
                .map(availableProduct -> {
                    LoanProductAction loanProductAction = buildLoanProductAction(availableProduct.getMaxAmount().toString(),
                            productBannerTitle, MessageUtil.getMessage(MessageKey.LOAN_CARD_IS_DISABLE));
                    LoanProduct.Builder loanProductBuilder = mapper.toLoanProduct(availableProduct, BannerColorEnum.BLUE).toBuilder();
                    return loanProductBuilder.setAction(loanProductAction).build();
                })
            .toList());

        return LoanListProductsResponse.newBuilder()
                .setContext(buildResponseContext(request.getContext().getRequestId()))
                .addAllLoanProducts(loanProducts)
                .build();
    }

    private void addLoyaltyBannerToLoanProducts(List<AvailableProductDto> availableProducts, List<String> productCodes,
                                                List<LoanProduct> loanProducts, boolean isLoyaltyCardActive, String cif) {
        log.info("Try To Add Loyalty Banner Card To Loan Products For Cif:{}", cif);

        boolean isExistInBlackList = loyaltyCardBlackListService.checkBlackList(cif);
        if (isLoyaltyCardActive && !isExistInBlackList) {
            String bannerDeepLink = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.LOYALTY_CARD_DEEP_LINK).getStringValue();
            String bannerTitle = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.LOYALTY_CARD_TITLE).getStringValue();
            String bannerActionTitle = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.LOYALTY_CARD_ACTION_TITLE).getStringValue();
            String maximumAmount = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.LOYALTY_CARD_MAXIMUM_AMOUNT).getStringValue();
            String maximumInstallments = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.LOYALTY_CARD_MAXIMUM_INSTALLMENTS).getStringValue();
            String interestRate = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.LOYALTY_CARD_INTEREST_RATE).getStringValue();

            boolean isObservable = CollectionUtils.isEmpty(availableProducts) ? true : false;

            if (isObservable && !CollectionUtils.isEmpty(productCodes)) {
                log.info("Cif:{} Is Eligible To Have Loyalty Banner Card With Red Color.", cif);
                LoanProductAction loanProductAction = buildLoanProductActionForLoyaltyBanner(bannerActionTitle, bannerDeepLink);
                LoanProduct loanProduct = mapper.toLoanProduct(bannerTitle, new BigDecimal(interestRate), new BigDecimal(maximumAmount),
                        Integer.valueOf(maximumInstallments), BannerColorEnum.RED);
                loanProducts.add(loanProduct.toBuilder().setAction(loanProductAction).build());
            }
        }
    }

    private LoanProductAction buildLoanProductAction(String maximumAmount, String bannerTitle, String errorMessage) {
        boolean isEnabled;
        if (BigDecimalUtils.isLessThanOrEqual(new BigDecimal(maximumAmount), BigDecimal.ZERO)) {
            isEnabled = false;
        } else {
            isEnabled = true;
            errorMessage = null;
        }
        LoanProductAction.Builder productActionBuilder = LoanProductAction.newBuilder()
                .setTitle(bannerTitle)
                .setEnabled(isEnabled);
        if (Optional.ofNullable(errorMessage).isPresent()) {
            productActionBuilder.setErrorMessage(errorMessage);
        }
        return productActionBuilder.build();
    }

    private LoanProductAction buildLoanProductActionForLoyaltyBanner(String bannerTitle, String bannerDeepLink) {
        return LoanProductAction.newBuilder()
            .setTitle(bannerTitle)
            .setEnabled(true)
            .setActionUri(URI.newBuilder().setAbsoluteString(bannerDeepLink).build())
            .build();
    }

    @Override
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
            .setMessage(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_CANCEL_ALERT))
            .build()).build());

        return LoanCancelApplicationResponse.newBuilder().setLoanApplication(loanApplication.build())
            .setContext(buildResponseContext(ByteStringUtil.map(requestId)))
            .build();
    }

    @Override
    public LoanInitiateApplicationResponse getWhatIfDataList(LoanInitiateApplicationRequest request) {
        validateAppVersion(request);
        String cif = SecurityUtils.getCif();
        String productId = protoMapperUtil.extractId(request.getLoanProductId());
        AvailableProductDto availableProduct = onboardingPort.getAvailableProduct(cif, productId);
        List<String> visibleProductCodes = productService.getVisibleBannerProductCodes().stream().map(Product::getCode).toList();

        if (!visibleProductCodes.contains(availableProduct.getCode())) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
        }
        if (BigDecimalUtils.areEqual(availableProduct.getMaxAmount(), BigDecimal.ZERO)) {
            return buildAlertResponse(ErrorMessageKey.LOAN_APPLICATION_HAS_NOT_REMINDED_CREDIT, request.getContext().getRequestId());
        }

        onboardingPort.validateProduct(productId, cif);

        GetWhatifDto whatifDto = onboardingPort.getWhatif(availableProduct, cif);
        LoanApplication loanApplication = LoanApplication.newBuilder()
                .setProduct(mapper.toLoanProduct(availableProduct, BannerColorEnum.BLUE))
                .setCurrentStep(LoanApplicationStep.newBuilder()
                        .setCustomizeProduct(LoanApplicationStepCustomizeProduct.newBuilder()
                                .setProductDescription(buildProductDescription(availableProduct))
                                .addAllHints(buildAllHints(availableProduct, whatifDto))
                                .addAllPrincipalCustomizations(whatifDto.getLoanSchedules().stream()
                                        .map(whatifItem -> {
                                            var customizationPrincipal = mapper.toLoanApplicationCustomizationPrincipal(whatifItem, whatifDto.getSettlementFullyGrantMonth(), whatifDto.getDisburseFee());
                                            customizationPrincipal = fillDiscountAmountsAndHints(whatifItem, whatifDto.getSettlementFullyGrantMonth(), whatifDto.getDisburseFee(), customizationPrincipal.toBuilder());
                                            return customizationPrincipal;
                                        }).collect(Collectors.toList()))
                                .build()))
                .build();

        if (!whatifDto.getSettlementFullyGrantMonth().equals(0)
                && whatifDto.getLoanSchedules().get(0).getRepaymentOptions().get(0).getNumberOfRepayments() <= whatifDto.getSettlementFullyGrantMonth()) {
            loanApplication.toBuilder().getCurrentStep().toBuilder().getCustomizeProduct().toBuilder()
                    .setHint(buildProductHint(whatifDto))
                    .build();
        }

        return LoanInitiateApplicationResponse.newBuilder()
                .setContext(buildResponseContext(request.getContext().getRequestId()))
                .setLoanApplication(loanApplication)
                .build();
    }

    @Override
    @Transactional
    public LoanInquiryApplicationResponse reInquiryLoanApplication(String requestId, LoanInquiryApplicationRequest request) {

        GetLoanApplicationDto loanApplicationDto = loanOriginationService.getLoanApplicationByReference(request.getLoanApplicationId());
        validateAccess(loanApplicationDto, SecurityUtils.getCif());
        GetLoanApplicationDto reInquiryDto = loanOriginationService.reInquiryLoanApplication(request.getLoanApplicationId());

        LoanApplication.Builder loanApplication = mapper.toLoanApplication(reInquiryDto, getLayoutType(loanApplicationDto)).toBuilder();
        loanApplication.setStatus(LocalizedLoanApplicationStatus.newBuilder()
                .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
                .setLocalizedDescription(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_STATUS_WAITING_FOR_INQUIRY)));

        LoanApplicationStepInquiryWaiting.Builder loanApplicationStepInquiryWaiting = LoanApplicationStepInquiryWaiting.newBuilder();
        String reInquiryMessage = String.format(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_INQUIRY_WAITING),
                ListFormatter.getInstance(new Locale("fa")).format(reInquiryDto.getLoanApplicationStatusDescList()));
        loanApplicationStepInquiryWaiting.setMessage(reInquiryMessage);
        loanApplication.setCurrentStep(LoanApplicationStep.newBuilder().setInquiryWaiting(loanApplicationStepInquiryWaiting).build());

        return LoanInquiryApplicationResponse.newBuilder()
                .setLoanApplication(loanApplication.build())
                .setContext(buildResponseContext(ByteStringUtil.map(requestId)))
                .build();
    }

    @Override
    public LoanListInstallmentsResponse getListInstallments(LoanListInstallmentsRequest request) {
        String loanAccountNumber = request.getLoanInstallmentQuery().getAccountIdsList().get(0).getRawValue();
        GetInstallmentsDto repaymentDto = loanScheduleRepaymentService.getInstallments(loanAccountNumber);
        LoanListInstallmentsResponse.Builder response = LoanListInstallmentsResponse.newBuilder();

        AtomicReference<BigDecimal> aggregatedUnpaidRepaymentAmount = new AtomicReference<>(BigDecimal.ZERO);
        AtomicReference<BigDecimal> aggregatedUnpaidPenaltyAmount = new AtomicReference<>(BigDecimal.ZERO);
        AtomicReference<BigDecimal> aggregatedUnpaidExtraPenaltyAmount = new AtomicReference<>(BigDecimal.ZERO);
        AtomicReference<BigDecimal> aggregatedUnpaidPenaltyAmountForClientShow = new AtomicReference<>(BigDecimal.ZERO);
        AtomicReference<BigDecimal> aggregatedUnpaidExtraPenaltyAmountForClientShow = new AtomicReference<>(BigDecimal.ZERO);

        response.addAllLoanInstallments(repaymentDto.getRepayments().stream().map(installment -> {
            aggregatedUnpaidRepaymentAmount.updateAndGet(previousAmount -> previousAmount.add(installment.getUnpaidRepaymentAmount()));
            aggregatedUnpaidPenaltyAmount.updateAndGet(previousAmount -> previousAmount.add(installment.getUnpaidPenaltyAmount()));
            aggregatedUnpaidExtraPenaltyAmount.updateAndGet(previousAmount -> previousAmount.add(installment.getUnpaidExtraPenaltyAmount()));

            if (BigDecimalUtils.isGreaterThan(installment.getGracedPenaltyAmount(), BigDecimal.ZERO)) {
                aggregatedUnpaidPenaltyAmountForClientShow.getAndUpdate(previousAmount -> previousAmount.add(installment.getPenaltyAmount()));
            } else {
                aggregatedUnpaidPenaltyAmountForClientShow.getAndUpdate(previousAmount -> previousAmount.add(installment.getUnpaidPenaltyAmount()));
            }

            if (BigDecimalUtils.isGreaterThan(installment.getGracedExtraPenaltyAmount(), BigDecimal.ZERO)) {
                aggregatedUnpaidExtraPenaltyAmountForClientShow.getAndUpdate(previousAmount -> previousAmount.add(installment.getExtraPenaltyAmount()));
            } else {
                aggregatedUnpaidExtraPenaltyAmountForClientShow.getAndUpdate(previousAmount -> previousAmount.add(installment.getUnpaidExtraPenaltyAmount()));
            }

            LoanInstallmentAmounts.Builder loanInstallmentAmounts = LoanInstallmentAmounts.newBuilder();
            if (BigDecimalUtils.isGreaterThan(aggregatedUnpaidPenaltyAmountForClientShow.get(), BigDecimal.ZERO)
                    || BigDecimalUtils.isGreaterThan(aggregatedUnpaidExtraPenaltyAmountForClientShow.get(), BigDecimal.ZERO)) {
                loanInstallmentAmounts.setCumulativeOverallPenaltyAmount(protoMapperUtil.mapAmount(
                        aggregatedUnpaidPenaltyAmountForClientShow.get().add(aggregatedUnpaidExtraPenaltyAmountForClientShow.get())));
            } else {
                loanInstallmentAmounts.clearCumulativeOverallPenaltyAmount();
            }
            return LoanInstallment.newBuilder()
                    .setAccountId(protoMapperUtil.mapAccountNumber(loanAccountNumber))
                    .setOrdinalNumber(installment.getRepaymentNumber())
                    .setStatus(resolveInstallmentStatus(installment))
                    .setAmounts(loanInstallmentAmounts
                            .setAmount(protoMapperUtil.mapAmount(installment.getRepaymentAmount().subtract(installment.getTotalNotGracedPenaltyAmount())))
                            .setRemainingAmount(protoMapperUtil.mapAmount(installment.getUnpaidRepaymentAmount()))
                            .setRepaymentAmount(protoMapperUtil.mapAmount(aggregatedUnpaidRepaymentAmount.get().subtract(aggregatedUnpaidPenaltyAmount.get()).subtract(aggregatedUnpaidExtraPenaltyAmount.get())))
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
            lastInstallmentAmounts.setActualRepaymentAmount(protoMapperUtil.mapAmount(repaymentDto.getSettlementAmount())).build();
            lastInstallment.setAmounts(lastInstallmentAmounts).build();
            response.setLoanInstallments(response.getLoanInstallmentsCount() - 1, lastInstallment);
        }

        repaymentDto.getRepayments().stream()
                .filter(installment -> installment.getStatus() != InstallmentDto.Status.PAID)
                .findFirst()
                .ifPresent(nextUnpaidInstallment -> response.setAlert(generateAlertBanner(repaymentDto, nextUnpaidInstallment)));

        return response.setContext(buildResponseContext(request.getContext().getRequestId())).build();
    }

    @Override
    @Transactional
    public LoanRegisterApplicationResponse registerLoanApplication(String requestId, LoanRegisterApplicationRequest request) {
        String cif = SecurityUtils.getCif();
        CreateLoanApplicationCommand createLoanApplicationCommand = mapper.toCreateLoanApplicationCommand(cif, request);
        createLoanApplicationCommand.setFundingAccount(accountPort.getAccountInfo(cif).getFindingAccountNumber());
        createLoanApplicationCommand.setRepaymentTenor(new TenorDto(TenorCode.MONTH, 1));
        createLoanApplicationCommand.setLoanTermTenor(new TenorDto(TenorCode.MONTH, createLoanApplicationCommand.numberOfRepayments));
        GetLoanApplicationDto loanApplicationDto = loanOriginationService.createLoanApplication(requestId, createLoanApplicationCommand);
        return LoanRegisterApplicationResponse.newBuilder()
                .setContext(buildResponseContext(ByteString.copyFrom(requestId, StandardCharsets.UTF_8)))
                .setLoanApplication(buildLoanApplication(loanApplicationDto))
                .build();
    }

    @Override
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

    @Override
    public ContractGetTermsResponse getContractTerms(String requestId, ContractGetTermsRequest request) {
        if (!request.getContractNumber().contains("/")) {
            throw new RuntimeException(MessageUtil.getMessage(MessageKey.LOAN_AUTO_REPAYMENT_CONTRACT_NUMBER_ALERT));
        }
        if (!request.getContentType(0).contains("/")) {
            throw new RuntimeException(MessageUtil.getMessage(MessageKey.LOAN_CONTRACT_CONTENT_TYPE_ALERT));
        }
        ContractReportType reportType = ContractReportType.ofContractType(request.getContentType(0))
                .orElseThrow(() -> new RuntimeException(MessageUtil.getMessage(MessageKey.LOAN_CONTRACT_NO_SUCH_CONTENT_TYPE)));

        String loanApplicationRef = request.getContractNumber().split("/")[0];
        CreateContractDownloadLinkCommand command
                = new CreateContractDownloadLinkCommand(loanApplicationRef, CreateContractDownloadLinkCommand.ReportType.valueOf(reportType.name()));
        String downloadLink = loanOriginationService.createCustomerContractDownloadLink(command);

        return ContractGetTermsResponse.newBuilder()
                .setDownloadUri(URI.newBuilder().setAbsoluteString(downloadLink).build())
                .setContext(buildResponseContext(ByteString.copyFrom(requestId, StandardCharsets.UTF_8)))
                .build();
    }

    @Override
    public LoanGetSignatureDataResponse getPdfContractHash(String requestId, LoanGetSignatureDataRequest request) {
        CreateContractDraftCommand createContractDraftCommand = mapper.toCreateContractDraftCommand(requestId, request);
        DraftContractDto draftContractDto = loanOriginationService.createContractDraft(createContractDraftCommand);
        return LoanGetSignatureDataResponse.newBuilder()
                .setMessageDigest(GeneralTypeUtils.base64StringToByteArray(draftContractDto.getHash()))
                .setContext(buildResponseContext(ByteString.copyFromUtf8(requestId)))
                .build();
    }

    @Override
    public GetSectionsResponse mockSectionList() {
        String cif = SecurityUtils.getCif();
        List<AvailableProductDto> availableProducts = onboardingPort.getAvailableProducts(cif);
        List<LoanHint> loanHintList = generateMockLoanHintList();
        List<LoanProductProperty> loanProductPropertyList = generateMockLoanProductPropertyList();
        String bannerDeepLink = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.LOYALTY_CARD_DEEP_LINK).getStringValue();
        String bannerTitle = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.LOYALTY_CARD_TITLE).getStringValue();
        String boxLogoPath = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.BOX_LOGO_PATH).getStringValue();
        List<GetLoanApplicationDto> loanApplicationDtoList = loanOriginationService.getInProgressLoanApplicationsByCif(cif).stream().toList();
        List<SectionItem> sectionItemList = new ArrayList<>();
        if (!loanApplicationDtoList.isEmpty()) {
            loanApplicationDtoList.forEach(loanApplicationDto ->{
                sectionItemList.add(SectionItem.newBuilder()
                    .setLoanApplication(buildLoanApplication(loanApplicationDto)).build());
            });
        }

        if (!availableProducts.isEmpty()) {
            AvailableProductDto firstAvailableProductDto = availableProducts.get(0);
            LoanProductAction firstLoanProductAction = buildLoanProductAction(firstAvailableProductDto.getMaxAmount().toString(),
                "first_test", MessageUtil.getMessage(MessageKey.LOAN_CARD_IS_DISABLE));
            LoanProduct.Builder firstLoanProductBuilder = mapper.toLoanProduct(availableProducts.get(0), BannerColorEnum.BLUE).toBuilder();
            LoanProduct loanProduct = firstLoanProductBuilder.setAction(firstLoanProductAction)
                .setHint(loanHintList.get(new Random().nextInt(loanHintList.size())))
                .setIcon(imageAssetFactory.createIconPath(boxLogoPath))
                .addProperties(LoanProductProperty.newBuilder()
                    .setType(LoanProductPropertyType.LOAN_PRODUCT_PROPERTY_TYPE_PROMINENT)
                    .setValue("this is prominent").build()).build();
            sectionItemList.add(SectionItem.newBuilder()
                .setLoanProduct(loanProduct).build());
            availableProducts.remove(0);

            availableProducts.forEach(availableProduct -> {
                LoanProductAction loanProductAction = buildLoanProductAction(availableProduct.getMaxAmount().toString(),
                    "test".concat(String.valueOf(new Random().nextInt(100))), MessageUtil.getMessage(MessageKey.LOAN_CARD_IS_DISABLE));
                LoanProduct.Builder loanProductBuilder = mapper.toLoanProduct(availableProduct, BannerColorEnum.BLUE).toBuilder();
                sectionItemList.add(SectionItem.newBuilder()
                    .setLoanProduct(loanProductBuilder.setAction(loanProductAction)
                        .setHint(loanHintList.get(new Random().nextInt(loanHintList.size())))
                        .setIcon(imageAssetFactory.createIconPath(boxLogoPath))
                        .addProperties(loanProductPropertyList.get(0))
                        .build()).build());
            });
        }

        LoanBanner loanBanner = LoanBanner.newBuilder()
            .setTitle(bannerTitle)
            .setBackgroundImage(imageAssetFactory.loanProductBanner(BannerColorEnum.BLUE))
            .setIcon(imageAssetFactory.createIconPath(boxLogoPath))
            .setLink(URI.newBuilder().setAbsoluteString(bannerDeepLink).build())
            .build();

        sectionItemList.add(SectionItem.newBuilder()
            .setLoanBanner(loanBanner).build());

        return GetSectionsResponse.newBuilder()
            .setContext(buildResponseContext(null))
            .addSections(Section.newBuilder()
                .setId("1")
                .setTitle("test")
                .addAllItems(sectionItemList).build())
            .build();
    }


    private List<LoanProductProperty> generateMockLoanProductPropertyList(){
        List<LoanProductProperty>loanProductPropertyList=new ArrayList<>();
        loanProductPropertyList.add(LoanProductProperty.newBuilder()
            .setType(LoanProductPropertyType.LOAN_PRODUCT_PROPERTY_TYPE_PLAIN)
            .setValue("this is plain").build());
        return loanProductPropertyList;
    }

    private List<LoanHint> generateMockLoanHintList(){
        List<LoanHint>loanHintList=new ArrayList<>();
        loanHintList.add(LoanHint.newBuilder()
            .setMessage("this is info hint.")
            .setLevel(LoanAlertLevel.LOAN_ALERT_LEVEL_INFO)
            .build());
        loanHintList.add(LoanHint.newBuilder()
            .setMessage("this is danger hint.")
            .setLevel(LoanAlertLevel.LOAN_ALERT_LEVEL_DANGER)
            .build());
        loanHintList.add(LoanHint.newBuilder()
            .setMessage("this is success hint.")
            .setLevel(LoanAlertLevel.LOAN_ALERT_LEVEL_SUCCESS)
            .build());
        loanHintList.add(LoanHint.newBuilder()
            .setMessage("this is warning hint.")
            .setLevel(LoanAlertLevel.LOAN_ALERT_LEVEL_WARNING)
            .build());
        return loanHintList;
    }


    private boolean filterValidLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        return !List.of(GetLoanApplicationDto.Status.WAITING_FOR_APPROVE, GetLoanApplicationDto.Status.WAITING_FOR_COLLATERAL)
                .contains(loanApplicationDto.getLoanApplicationStatus());
    }

    private boolean filterActiveLoan(LoanSummaryDto loanSummaryDto) {
        return loanSummaryDto.getStatus() == LoanSummaryDto.Status.ESTABLISHED ||
                loanSummaryDto.getStatus() == LoanSummaryDto.Status.SETTLED ||
                loanSummaryDto.getStatus() == LoanSummaryDto.Status.CANCELED;
    }

    private LoanInstallmentStatus resolveInstallmentStatus(InstallmentDto installment) {
        switch (installment.getStatus()) {
            case UNPAID:
                if (installment.getDueDate().isBefore(CurrentDateUtils.getCurrentLocalDate())) {
                    return LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_DUE;
                } else {
                    return LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_UN_MATURED;
                }
            case PARTIAL_PAID:
                if (installment.getDueDate().isBefore(CurrentDateUtils.getCurrentLocalDate())) {
                    return LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_DUE_PARTIALLY_REPAID;
                } else {
                    return LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_PARTIALLY_REPAID;
                }
            case PAID:
                return LoanInstallmentStatus.LOAN_INSTALLMENT_STATUS_REPAID;
            default:
                throw new IllegalStateException("Unexpected value: " + installment.getStatus());
        }
    }

    private String getCustomerFullName(String cif) {
        return accountPort.getAccountInfo(cif).getFullName();
    }

    private String generateGreetingMessage(String cif) {
        return getCustomerFullName(cif) + " " + MessageUtil.getMessage(MessageKey.LOAN_GREETING_WORD);
    }

    private ResponseContext buildResponseContext(@Nullable ByteString requestId) {
        ResponseContext.Builder builder = ResponseContext.newBuilder()
                .setCorrelationId(ByteString.copyFrom(UUID.randomUUID().toString(), StandardCharsets.UTF_8));
        if (Optional.ofNullable(requestId).isPresent()) {
            builder.setRequestId(requestId);
        }
        builder.setStatus(Status.newBuilder().setCode(0).build());
        return builder.build();
    }

    private LoanInitiateApplicationResponse buildAlertResponse(ErrorMessageKey alertMessage, ByteString requestId) {
        return LoanInitiateApplicationResponse.newBuilder()
                .setContext(buildResponseContext(requestId))
                .setLoanApplication(LoanApplication.newBuilder()
                        .setCurrentStep(LoanApplicationStep.newBuilder()
                                 .setAlert(LoanApplicationStepAlert.newBuilder()
                                            .setMessage(MessageUtil.getErrorMessage(alertMessage))
                                            .setDuration(Duration.newBuilder().setSeconds(5).build())
                                            .build())
                                   .build())
                           .build())
                   .build();
    }

    private List<LoanApplicationStepCustomizeProductHint> buildAllHints(AvailableProductDto availableProduct, GetWhatifDto whatifDto) {
        List<Hint> hints = productService.getProductHints(availableProduct.getCode());
        return hints.stream().map(hint -> generateHint(hint, availableProduct, whatifDto)).collect(Collectors.toList());
    }

    private LoanApplicationStepCustomizeProductHint generateHint(Hint hintEntity, AvailableProductDto availableProduct, GetWhatifDto whatifDto) {
        ProductHint.ProductHintBuilder productHintBuilder = ProductHint.builder();
        ProductHint productHint;
        List<HintPlaceHoldersEnum> placeHolders = hintProfileService.getHintParameters(hintEntity);
        productHintBuilder.message(hintEntity.getMessage());
        placeHolders.forEach(placeHolder -> {
            switch (placeHolder) {
                case PRODUCT_NAME ->
                        productHintBuilder.addPlaceHolders(availableProduct.getName());
                case PRODUCT_MAX_AMOUNT ->
                        productHintBuilder.addPlaceHolders(NumberUtil.convertNumberToText(availableProduct.getMaxAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE)));
                case PRODUCT_MAX_INSTALLMENT ->
                        productHintBuilder.addPlaceHolders(new BDecimalValue(availableProduct.getMaxInstallmentCount().toString(), LocaleContextHolder.getLocale()).getLocalizedDescription());
                default -> throw new IllegalArgumentException("Unexpected enum constant: " + placeHolder);
            }
        });

        switch (hintEntity.getType()) {
            case PRODUCT_DESC -> productHintBuilder.generalPosition();
            case LESS_FEE -> productHintBuilder.generalPosition().addPlaceHolders(hintEntity.getMessage());
            case FEE_NOTE -> productHintBuilder.feeNotePosition();
            case CONFIRMATION -> productHintBuilder.confirmationPosition();
            default -> throw new IllegalArgumentException("Unexpected enum constant: " + hintEntity.getType());
        };

        productHint = switch (hintEntity.getAlertLevel()) {
            case UNSPECIFIED -> productHintBuilder.unspecified();
            case SUCCESS -> productHintBuilder.success();
            case INFO -> productHintBuilder.info();
            case WARNING -> productHintBuilder.warning();
            case DANGER -> productHintBuilder.danger();
            default -> throw new IllegalArgumentException("Unexpected enum constant: " + hintEntity.getType());
        };


        return Optional.ofNullable(productHint)
                .map(mapper::toLoanApplicationStepCustomizeProductHint)
                .orElse(LoanApplicationStepCustomizeProductHint.getDefaultInstance());
    }

    private String buildProductDescription(AvailableProductDto availableProduct) {
        return String.format(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_PRODUCT_DESCRIPTION),
                availableProduct.getName(),
                NumberUtil.convertNumberToText(availableProduct.getMaxAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE)),
                new BDecimalValue(availableProduct.getMaxInstallmentCount().toString(), LocaleContextHolder.getLocale()).getLocalizedDescription());
    }

    private String buildProductHint(GetWhatifDto whatifDto) {
        return String.format(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_HINT_AFTER_INTEREST_GRANT_MONTH),
                NumberFormatter.withLocale(LocaleContextHolder.getLocale()).format(whatifDto.getSettlementFullyGrantMonth()).toString());
    }

    private LoanApplication buildLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        switch (loanApplicationDto.getLoanApplicationStatus()) {
            case WAITING_FOR_INQUIRY:
                return buildWaitingForInquiryLoanApplication(loanApplicationDto);
            case WAITING_FOR_SIGN:
                return buildWaitingForSignLoanApplication(loanApplicationDto);
            case INQUIRY_REJECTED:
                return buildInquiryRejectedLoanApplication(loanApplicationDto);
            case INQUIRY_EXPIRED:
                return buildInquiryExpiredLoanApplication(loanApplicationDto);
            case APPLICATION_EXPIRED:
                return buildExpiredLoanApplication(loanApplicationDto);
            case APPLICATION_CANCELED:
                return buildCanceledLoanApplication(loanApplicationDto);
            case WAITING_FOR_ESTABLISH:
                return buildWaitingForEstablishedLoanApplication(loanApplicationDto);
            case ESTABLISHED:
                Optional<LoanSummaryDto> loanSummaryDto = loanEstablishmentService.getLoanSummaryByReferenceNumber(loanApplicationDto.getLoanApplicationReference());
                if (loanSummaryDto.orElseThrow().getStatus() == LoanSummaryDto.Status.CANCELED) {
                    return buildCanceledLoanApplication(loanApplicationDto);
                }
                return buildEstablishedLoanApplication(loanApplicationDto, loanSummaryDto.orElseThrow());
            default:
                throw new IllegalStateException("Unexpected value: " + loanApplicationDto.getLoanApplicationStatus());
        }
    }

    private LoanApplication buildWaitingForSignLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        String signMessage = MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_STATUS_WAITING_FOR_SIGN);
        LoanApplicationStep.Builder loanApplicationStep = LoanApplicationStep.newBuilder();
        if (configService.isDigitalSignatureRequired(loanApplicationDto.getCreditProductCode()).getValue()) {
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
        String inquiryRejectedMessage = MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_STATUS_INQUIRY_REJECTED);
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
                    String descriptionLink = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.SCORING_DESCRIPTION_LINK).getValue();
                    if (StringUtils.isNotBlank(descriptionLink)) {
                        stepBuilder.setCreditScoreHelpLink(URI.newBuilder().setAbsoluteString(descriptionLink).build());
                    }
                    message = MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_SCORING_FAILED);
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
                        message = String.format(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_MAIN_INQUIRY_FAILED), StringUtils.join(parameters, " و "));
                    }
                }
            }

            stepBuilder.setMessage(Optional.ofNullable(message).orElse(""));

            if (loanApplicationDto.getLastInquiryDate().plusMinutes(configService.getInquiryCoolDownCuration().getValue()).isAfter(CurrentDateUtils.getCurrentZonedDateTime())) {
                stepBuilder.setInquiryAvailable(false);
            } else {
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
        String inquiryExpiredMessage = MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_INQUIRY_EXPIRED);
        stepBuilder.setGreetingMessage(generateGreetingMessage(loanApplicationDto.getCif()));
        stepBuilder.setLastInquiryTime(protoMapperUtil.mapDateTime(loanApplicationDto.getLastInquiryDate()));
        stepBuilder.setPrincipalAmount(protoMapperUtil.mapAmount(loanApplicationDto.getLoanPrincipalAmount()));
        stepBuilder.setStatus(LocalizedLoanApplicationStatus.newBuilder()
                .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
                .setLocalizedDescription(inquiryExpiredMessage));
        String message = MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_INQUIRY_EXPIRED_MESSAGE);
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
                                .setMessage(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_EXPIRED_ALERT))
                                .build()).build())
                .setStatus(LocalizedLoanApplicationStatus
                    .newBuilder()
                    .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_EXPIRED)
                    .setLocalizedDescription(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_STATUS_APPLICATION_EXPIRED))
                    .build())
                .build();
    }

    private LoanApplication buildCanceledLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        String appCancelMessage = MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_STATUS_APPLICATION_CANCELED);
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto)).toBuilder()
                .setCurrentStep(LoanApplicationStep.newBuilder()
                        .setAlert(LoanApplicationStepAlert.newBuilder()
                                .setMessage(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_CANCEL_ALERT))
                                .build()).build())
                .setStatus(LocalizedLoanApplicationStatus
                        .newBuilder()
                        .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_WITHDRAWN)
                        .setLocalizedDescription(appCancelMessage)
                        .build())
                .build();
    }

    private LoanApplication buildEstablishedLoanApplication(GetLoanApplicationDto loanApplicationDto, LoanSummaryDto loanSummaryDto) {
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto, loanSummaryDto)).toBuilder()
                .setStatus(LocalizedLoanApplicationStatus.newBuilder()
                        .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_ACTIVE)
                        .setLocalizedDescription(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_ESTABLISHED)))
                .setCurrentStep(LoanApplicationStep.newBuilder()
                    .setDisbursement(LoanApplicationStepDisbursement.newBuilder()
                            .setGreetingMessage(generateGreetingMessage(loanApplicationDto.getCif()))
                            .setLoan(buildLoan(loanApplicationDto, loanSummaryDto))
                            .setAutoPaymentIntervalText(StringMapperUtil.formatToOrdinalDate(loanApplicationDto.getLoanApplicationDate().toLocalDate()))
                            .build())
                    .build())
                .build();
    }

    private LoanApplication buildWaitingForInquiryLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto)).toBuilder()
                .setCurrentStep(LoanApplicationStep.newBuilder()
                        .setInquiryWaiting(LoanApplicationStepInquiryWaiting.newBuilder()
                                .setMessage(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_INQUIRY_WAITING))
                                .build())
                        .build())
                .setStatus(LocalizedLoanApplicationStatus.newBuilder()
                        .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
                        .setLocalizedDescription(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_STATUS_WAITING_FOR_INQUIRY))
                        .build())
                .build();
    }

    private LoanApplication buildWaitingForEstablishedLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto)).toBuilder()
                .setCurrentStep(LoanApplicationStep.newBuilder()
                        .setDisbursementWaiting(LoanApplicationStepDisbursementWaiting.newBuilder()
                                .setGreetingMessage(generateGreetingMessage(loanApplicationDto.getCif()))
                                .setMessage(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_STATUS_WAITING_FOR_ESTABLISH_MESSAGE))
                                .setPrincipalAmount(protoMapperUtil.mapAmount(loanApplicationDto.getLoanPrincipalAmount()))
                                .setAutoPaymentEnabled(true)
                                .setContractNumber(loanApplicationDto.getLoanApplicationReference().concat("/"))
                                .build())
                        .build())
                .setStatus(LocalizedLoanApplicationStatus
                        .newBuilder()
                        .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_SETUP_IN_PROCESS)
                        .setLocalizedDescription(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_STATUS_WAITING_FOR_ESTABLISH))
                        .build())
                .build();
    }

    private Loan buildLoan(GetLoanApplicationDto loanApplicationDto, LoanSummaryDto loanSummaryDto) {
        switch (loanSummaryDto.getStatus()) {
            case SETTLED:
                return buildSettledLoan(loanApplicationDto, loanSummaryDto);
            case ESTABLISHED:
                return buildEstablishedLoan(loanApplicationDto, loanSummaryDto);
            default:
                throw new IllegalStateException("Unexpected value: " + loanSummaryDto.getStatus());
        }
    }

    private Loan buildSettledLoan(GetLoanApplicationDto loanApplicationDto, LoanSummaryDto loanSummaryDto) {
        Loan.Builder builder = mapper.mapLoan(loanApplicationDto, loanSummaryDto, getLayoutType(loanApplicationDto, loanSummaryDto)).toBuilder()
                .setStatus(LocalizedLoanStatus.newBuilder().setRawValue(LoanStatus.LOAN_STATUS_MATURED)
                        .setLocalizedDescription(MessageUtil.getMessage(MessageKey.LONA_APPLICATION_SETTLED_STATUS)).build());
         if (loanSummaryDto.getDisburseType() == DisburseTypeEnum.LOAN_BOX) {
             builder.setDisbursementInfo(buildDisburseInfo(loanSummaryDto));
         }
        // todo fix bug
//        builder.addAllExtraAmounts(List.of(
//                LoanExtraAmount.newBuilder()
//                        .setTotalAmount(protoMapperUtil.mapAmount(Objects.isNull(loanSummaryDto.getTotalLegalCostAmount())
//                                || loanSummaryDto.getTotalLegalCostAmount().equals(BigDecimal.ZERO) ? BigDecimal.ZERO : loanSummaryDto.getTotalLegalCostAmount()))
//                        .setTotalRemainingAmount(protoMapperUtil.mapAmount(Objects.isNull(loanSummaryDto.getTotalUnPaidLegalCostAmount())
//                                || loanSummaryDto.getTotalUnPaidLegalCostAmount().equals(BigDecimal.ZERO) ? BigDecimal.ZERO : loanSummaryDto.getTotalUnPaidLegalCostAmount()))
//                        .setExtraAmountStatus(toExtraAmountStatus(loanSummaryDto.getTotalLegalCostAmount(),
//                                loanSummaryDto.getTotalUnPaidLegalCostAmount()))
//                        .setTitle(MessageUtil.getMessage(MessageKey.LOAN_EXTRA_AMOUNT_TITLE))
//                        .setSubTitle(MessageUtil.getMessage(MessageKey.LOAN_EXTRA_AMOUNT_SUB_TITLE))
//                        .build()
//        ));
        return builder.setContractNumber(loanApplicationDto.getLoanApplicationReference().concat("/").concat(loanSummaryDto.getLoanAccountNumber()))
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

    private Loan buildEstablishedLoan(GetLoanApplicationDto loanApplicationDto, LoanSummaryDto loanSummaryDto) {
        Loan.Builder loanBuilder = mapper.mapLoan(loanApplicationDto, loanSummaryDto, getLayoutType(loanApplicationDto, loanSummaryDto)).toBuilder();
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
// todo fix bug
//        loanBuilder.addAllExtraAmounts(List.of(
//                LoanExtraAmount.newBuilder()
//                        .setTotalAmount(protoMapperUtil.mapAmount(Objects.isNull(loanSummaryDto.getTotalLegalCostAmount())
//                                || loanSummaryDto.getTotalLegalCostAmount().equals(BigDecimal.ZERO) ? BigDecimal.ZERO : loanSummaryDto.getTotalLegalCostAmount()))
//                        .setTotalRemainingAmount(protoMapperUtil.mapAmount(Objects.isNull(loanSummaryDto.getTotalUnPaidLegalCostAmount())
//                                || loanSummaryDto.getTotalUnPaidLegalCostAmount().equals(BigDecimal.ZERO) ? BigDecimal.ZERO : loanSummaryDto.getTotalUnPaidLegalCostAmount()))
//                        .setExtraAmountStatus(toExtraAmountStatus(loanSummaryDto.getTotalLegalCostAmount(),
//                                loanSummaryDto.getTotalUnPaidLegalCostAmount()))
//                        .setTitle(MessageUtil.getMessage(MessageKey.LOAN_EXTRA_AMOUNT_TITLE))
//                        .setSubTitle(MessageUtil.getMessage(MessageKey.LOAN_EXTRA_AMOUNT_SUB_TITLE))
//                        .build()
//        ));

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
                        .build())
                .addAllLoanInstallmentAggregations(loanAggregatedInstallments)
                .setContractNumber(loanApplicationDto.getLoanApplicationReference().concat("/").concat(loanSummaryDto.getLoanAccountNumber()))
                .setAutoPaymentIntervalText(StringMapperUtil.formatToOrdinalDate(loanSummaryDto.getDisburseDate()))
                .build();

        return loanBuilder.build();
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

    private LoanLayoutType getLayoutType(GetLoanApplicationDto getLoanApplicationDto) {
        return productService.getByCode(getLoanApplicationDto.getCreditProductCode()).getInstallmentLayoutType();
    }

    private LoanLayoutType getLayoutType(GetLoanApplicationDto loanApplicationDto, LoanSummaryDto summaryDto) {
        return (nullRepaymentParticipate(summaryDto))
                ? productService.getByCode(loanApplicationDto.getCreditProductCode()).getInstallmentLayoutType()
                : hasSelfRepaymentParticipate(summaryDto)
                ? LoanLayoutType.REGULAR : LoanLayoutType.DELEGATED;
    }

    private boolean nullRepaymentParticipate(LoanSummaryDto summaryDto) {
        return Objects.isNull(summaryDto.getRepaymentParticipates()) || summaryDto.getRepaymentParticipates().isEmpty();
    }

    private boolean hasSelfRepaymentParticipate(LoanSummaryDto summaryDto) {
        return summaryDto.getRepaymentParticipates().contains(LoanSummaryDto.RepaymentParticipate.SELF);
    }

    private void validateCustomerCanCancel(GetLoanApplicationDto loanApplicationDto) {
        if (!productService.getByCode(loanApplicationDto.getCreditProductCode()).getCancelable()) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED, loanApplicationDto.getLoanApplicationReference()); // todo exception handling
        }
    }

    private void validateAccess(GetLoanApplicationDto loanApplication, String cif) {
        if (!loanApplication.getCif().equals(cif)) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
        }
    }

    private LoanAlert generateAlertBanner(GetInstallmentsDto repayments, InstallmentDto nextUnpaidInstallment) {
        BannerAlert.BannerAlertBuilder bannerAlertBuilder = BannerAlert.builder();
        BannerAlert bannerAlert = null;
        if (showSuccessBanner(repayments)) {
            var ordinalPersianNumber = "";
            if (repayments.getSettlementFullyGrantMonth() == 1) {
                ordinalPersianNumber = MessageUtil.getMessage(MessageKey.LOAN_ALERT_SUCCESS_BEFORE_FIRST_REPAYMENT_WORD);
            } else {
                ordinalPersianNumber = stringMapperUtil.formatToCardinalNumber(repayments.getSettlementFullyGrantMonth())
                        .concat(MessageUtil.getMessage(MessageKey.LOAN_ALERT_SUCCESS_BEFORE_OTHER_REPAYMENT_WORD));
            }
            bannerAlert = bannerAlertBuilder.message(MessageKey.LOAN_ALERT_SUCCESS).addParams(ordinalPersianNumber).success();
        } else if (showInfoBanner(nextUnpaidInstallment.getDueDate())) {
            bannerAlert = bannerAlertBuilder.message(MessageKey.LOAN_ALERT_INFO)
                    .addParams(new BDecimalValue(String.valueOf(nextUnpaidInstallment.getRepaymentNumber()), LocaleContextHolder.getLocale()).getLocalizedDescription())
                    .addParams(StringMapperUtil.formatToLongFormattedDate(nextUnpaidInstallment.getDueDate()))
                    .info();
        } else if (showWarningBanner(nextUnpaidInstallment.getDueDate(), nextUnpaidInstallment)) {
            bannerAlert = bannerAlertBuilder.message(MessageKey.LOAN_ALERT_WARNING)
                    .addParams(StringMapperUtil.formatToLongFormattedDate(nextUnpaidInstallment.getDueDate().plusDays(nextUnpaidInstallment.getGracePeriod())))
                    .warning();
        } else if (showDangerBanner(nextUnpaidInstallment.getDueDate(), nextUnpaidInstallment)) {
            bannerAlert = bannerAlertBuilder.message(MessageKey.LOAN_ALERT_DANGER).danger();
        }

        return Optional.ofNullable(bannerAlert).map(alert -> mapper.toLoanAlert(alert)).orElse(LoanAlert.getDefaultInstance());
    }

    private boolean showSuccessBanner(GetInstallmentsDto repaymentDto) {
        return repaymentDto.getRepayments().stream()
                .filter(installment -> CurrentDateUtils.getCurrentLocalDate().isBefore(installment.getDueDate().minusDays(3)))
                .findFirst()
                .filter(installment -> repaymentDto.getSettlementFullyGrantMonth() != 0
                        && installment.getRepaymentNumber() <= repaymentDto.getSettlementFullyGrantMonth())
                .isPresent();
    }

    private boolean showInfoBanner(LocalDate nextRepaymentDueDate) {
        return CurrentDateUtils.getCurrentLocalDate().isAfter(nextRepaymentDueDate.minusDays(4)) &&
                (CurrentDateUtils.getCurrentLocalDate().isBefore(nextRepaymentDueDate)
                       || CurrentDateUtils.getCurrentLocalDate().isEqual(nextRepaymentDueDate));
    }

    private boolean showWarningBanner(LocalDate nextRepaymentDueDate, InstallmentDto nextUnpaidInstallment) {
        return CurrentDateUtils.getCurrentLocalDate().isEqual(nextRepaymentDueDate) ||
                (!CurrentDateUtils.getCurrentLocalDate().isAfter(nextRepaymentDueDate.plusDays(nextUnpaidInstallment.getGracePeriod()))
                        && CurrentDateUtils.getCurrentLocalDate().isAfter(nextRepaymentDueDate));
    }

    private boolean showDangerBanner(LocalDate nextRepaymentDueDate, InstallmentDto nextUnpaidInstallment) {
        return CurrentDateUtils.getCurrentLocalDate().isAfter(nextRepaymentDueDate.plusDays(nextUnpaidInstallment.getGracePeriod()));
    }

    private LoanApplicationCustomizationPrincipal fillDiscountAmountsAndHints(GetWhatifDto.WhatifItem whatifItem, Integer settlementFullyGrantMonth, BigDecimal disburseFee,
                                                                              LoanApplicationCustomizationPrincipal.Builder builder) {
        IntStream.range(0, builder.getCasesList().size()).forEach(i -> {
            LoanApplicationCustomizationCase.Builder caseBuilder = builder.getCases(i).toBuilder();
            GetWhatifDto.WhatifRepaymentOptions option = whatifItem.getRepaymentOptions().get(i);
            BigDecimal feeAmount = whatifItem.getLoanAmount().multiply(disburseFee);
            if (!BigDecimalUtils.isZero(feeAmount)) {
                caseBuilder.setFeeAmount(protoMapperUtil.mapAmount(feeAmount));
            }
            if (!settlementFullyGrantMonth.equals(0)) {
                if (option.getNumberOfRepayments() <= settlementFullyGrantMonth) {
                    caseBuilder.setDiscountAmount(protoMapperUtil.mapAmount(option.getLoanInterestAmount()));
                    caseBuilder.setOutstandingAmount(protoMathUtil.subtract(caseBuilder.getOutstandingAmount(), caseBuilder.getDiscountAmount()));
                    caseBuilder.setDiscountHint(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_HINT_BEFORE_INTEREST_GRANT_MONTH));
                } else {
                    caseBuilder.setDiscountHint(String.format(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_HINT_AFTER_INTEREST_GRANT_MONTH),
                            NumberFormatter.withLocale(LocaleContextHolder.getLocale()).format(settlementFullyGrantMonth).toString()));
                }
            }
            builder.setCases(i, caseBuilder.build());
        });
        return builder.build();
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

    private void validateAppVersion(LoanInitiateApplicationRequest request) {
        BFFConfiguration config = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.APP_MIN_SUPPORTED_VERSION);
        if(Objects.nonNull(config)) {
            String version = config.getValue();
            List<Integer> versionFields = Arrays.stream(version.split("\\.")).map(String::trim).map(Integer::parseInt).collect(Collectors.toList());

            if (request.getContext().getApp().getVersion().getMajor() < versionFields.get(0) ||
                (request.getContext().getApp().getVersion().getMajor() == versionFields.get(0) &&
                    request.getContext().getApp().getVersion().getMinor() < versionFields.get(1))) {
                throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_APP_VERSION_IS_NOT_SUPPORTED);
            }
        }
    }

}