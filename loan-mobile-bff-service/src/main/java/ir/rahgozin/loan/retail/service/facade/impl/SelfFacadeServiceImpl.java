package ir.rahgozin.loan.retail.service.facade.impl;

import com.blubank.commons.types.types.BDateTime;
import com.blubank.commons.types.types.BDecimalValue;
import com.blubank.commons.types.types.BluAccountNumber;
import com.blubank.commons.types.util.NumberUtil;
import com.google.common.base.Splitter;
import com.google.protobuf.Duration;
import com.ibm.icu.text.ListFormatter;
import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.common.dateutils.DateUtils;
import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.dto.TenorCode;
import ir.rahgozin.loan.common.dto.TenorDto;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.retail.client.account.AccountFeignHandler;
import ir.rahgozin.loan.retail.client.config.ConfigFeignHandler;
import ir.rahgozin.loan.retail.client.creditengine.CreditEngineFeignHandler;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineCustomerActionDto;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanEstablishmentFeignHandler;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanScheduleRepaymentFeignHandler;
import ir.rahgozin.loan.retail.client.loanonboarding.ProductOnboardingFeignHandler;
import ir.rahgozin.loan.retail.client.loanorigination.LoanOriginationFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.constants.GlobalSystemConstant;
import ir.rahgozin.loan.retail.infrastructure.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.PlaceHolderUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ByteStringUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.GeneralTypeUtils;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtil;
import ir.rahgozin.loan.retail.model.BannerAlert;
import ir.rahgozin.loan.retail.model.command.CreateContractDownloadLinkCommand;
import ir.rahgozin.loan.retail.model.command.CreateContractDraftCommand;
import ir.rahgozin.loan.retail.model.command.CreateLoanApplicationCommand;
import ir.rahgozin.loan.retail.model.command.SignLoanApplicationCommand;
import ir.rahgozin.loan.retail.model.dto.*;
import ir.rahgozin.loan.retail.model.enumuration.*;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapper;
import ir.rahgozin.loan.retail.repository.bffconfiguration.entity.BFFConfiguration;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.service.blacklist.LoyaltyCardBlackListService;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.facade.SelfFacadeService;
import ir.rahgozin.loan.retail.service.facade.mapper.SelfFacadeServiceMapper;
import ir.rahgozin.loan.retail.service.hint.HintManagementService;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapper;
import ir.rahgozin.loan.retail.service.loanapplication.LoanApplicationValidationService;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.service.product.ProductStatusService;
import ir.rahgozin.loan.retail.service.productplan.ProductPlanService;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import solutions.saman.base.URI;
import solutions.saman.bluebank.*;
import solutions.saman.bluebank.services.*;
import solutions.saman.presentation.ActionButton;

import javax.annotation.Nullable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
@Log4j2(topic = "service")
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SelfFacadeServiceImpl implements SelfFacadeService {
    ProductOnboardingFeignHandler productOnboardingFeignHandler;
    ProductPlanService productPlanService;
    ConfigFeignHandler configFeignHandler;
    LoanScheduleRepaymentFeignHandler loanScheduleRepaymentFeignHandler;
    LoanOriginationFeignHandler loanOriginationFeignHandler;
    LoanEstablishmentFeignHandler loanEstablishmentFeignHandler;
    AccountFeignHandler accountFeignHandler;
    SelfFacadeServiceMapper mapper;
    ProtoMapperUtil protoMapperUtil;
    StringMapperUtil stringMapperUtil;
    final BFFConfigurationService bFFConfigurationService;
    final LoyaltyCardBlackListService loyaltyCardBlackListService;
    ProductService productService;
    ImageAssetFactory imageAssetFactory;
    LoanApplicationValidationService loanApplicationValidationService;
    ProductStatusService productStatusService;
    CreditEngineFeignHandler creditEngineFeignHandler;
    final GuarantorMapper guarantorMapper;
    final HintMapper hintMapper;
    final HintManagementService hintManagementService;
    final PlaceHolderUtil placeHolderUtil;
    final BFFConfigurationService bffConfigurationService;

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

        loanDtoMap = loanEstablishmentFeignHandler.getLoanSummaryByCif(cif).stream()
            .filter(this::filterActiveLoan)
            .filter(summaryDto -> hasSelfRepaymentParticipate(summaryDto) || visibleProductCodes.contains(summaryDto.getCreditProductCode()))
            .collect(Collectors.toMap(LoanSummaryDto::getLoanApplicationReference, getLoanDto -> getLoanDto));

        loanApplicationDtoList = loanOriginationFeignHandler.getLoanApplicationsByCif(cif).stream()
            .filter(loanApplicationValidationService::hasValidStatus)
            .filter(loanApplicationDto -> Objects.nonNull(loanDtoMap.get(loanApplicationDto.getLoanApplicationReference())) ||
                visibleProductCodes.contains(loanApplicationDto.getCreditProductCode()))
            .collect(Collectors.toList());

        LoanListAllResponse.Builder responseBuilder = LoanListAllResponse.newBuilder();
        loanApplicationDtoList.forEach(loanApplicationDto ->
            addLoanOrLoanApplication(responseBuilder, loanApplicationDto, loanDtoMap.get(loanApplicationDto.getLoanApplicationReference()))
        );
        return responseBuilder.setContext(protoMapperUtil.buildResponseContext(null)).build();
    }

    @Override
    public LoanListAllResponse getCustomerLoanByLoanAccountNumber(String loanAccountNumber) {
        List<String> visibleProductCodes = productService.getVisibleInListProductCodes().stream().map(Product::getCode).toList();

        LoanSummaryDto loanDto = loanEstablishmentFeignHandler.getLoanSummary(loanAccountNumber)
            .filter(this::filterActiveLoan).stream().findFirst()
            .orElseThrow(() -> new RuntimeException(MessageUtil.getMessage(MessageKey.LONA_ACCOUNT_NUMBER_NOT_FOUND)));   // todo change runtime exception

        GetLoanApplicationDto loanApplicationDto = loanOriginationFeignHandler.getLoanApplicationByReference(loanDto.getLoanApplicationReference());
        validateAccess(loanApplicationDto);
        if (!visibleProductCodes.contains(loanApplicationDto.getCreditProductCode())) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
        }

        LoanListAllResponse.Builder responseBuilder = LoanListAllResponse.newBuilder();
        addLoanOrLoanApplication(responseBuilder, loanApplicationDto, loanDto);
        return responseBuilder.setContext(protoMapperUtil.buildResponseContext(null)).build();
    }

    @Override
    public LoanListAllResponse getCustomerLoanByLoanApplicationReference(String loanApplicationReference) {
        GetLoanApplicationDto loanApplicationDto = loanOriginationFeignHandler.getLoanApplicationByReference(loanApplicationReference);
        validateAccess(loanApplicationDto);
        if (!loanApplicationValidationService.hasValidStatus(loanApplicationDto)) {
            throw new RuntimeException(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_NOT_FOUND));
        }
        List<String> visibleProductCodes = productService.getVisibleInListProductCodes().stream().map(Product::getCode).toList();

        if (!visibleProductCodes.contains(loanApplicationDto.getCreditProductCode())) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
        }

        Optional<LoanSummaryDto> loanDto = loanEstablishmentFeignHandler.getLoanSummaryByReferenceNumber(loanApplicationReference)
            .filter(this::filterActiveLoan);

        LoanListAllResponse.Builder responseBuilder = LoanListAllResponse.newBuilder();
        addLoanOrLoanApplication(responseBuilder, loanApplicationDto, loanDto.orElse(null));
        return responseBuilder.setContext(protoMapperUtil.buildResponseContext(null)).build();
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
        List<AvailableProductDto> availableProducts = productOnboardingFeignHandler.getAvailableProducts(cif);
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
            .setContext(protoMapperUtil.buildResponseContext(request.getContext().getRequestId()))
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

            boolean isObservable = CollectionUtils.isEmpty(availableProducts);

            if (isObservable && !CollectionUtils.isEmpty(productCodes)) {
                log.info("Cif:{} Is Eligible To Have Loyalty Banner Card With Red Color.", cif);
                LoanProductAction loanProductAction = buildLoanProductActionForLoyaltyBanner(bannerActionTitle, bannerDeepLink);
                LoanProduct loanProduct = mapper.toLoanProduct(bannerTitle, new BigDecimal(interestRate), new BigDecimal(maximumAmount),
                    Integer.valueOf(maximumInstallments));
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
        GetLoanApplicationDto getLoanApplicationDto = loanOriginationFeignHandler.getLoanApplicationByReference(request.getLoanApplicationId());
        validateAccess(getLoanApplicationDto);
        validateCustomerCanCancel(getLoanApplicationDto);

        GetLoanApplicationDto cancelDto = loanOriginationFeignHandler.cancelLoanApplication(requestId, request.getLoanApplicationId());

        LoanApplication.Builder loanApplication = mapper.toLoanApplication(cancelDto, getLayoutType(getLoanApplicationDto)).toBuilder();
        loanApplication.setStatus(LocalizedLoanApplicationStatus.newBuilder().setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_WITHDRAWN));
        loanApplication.setCurrentStep(LoanApplicationStep.newBuilder().setAlert(LoanApplicationStepAlert.newBuilder()
            .setDuration(Duration.newBuilder().setSeconds(5).build())
            .setMessage(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_CANCEL_ALERT))
            .build()).build());

        return LoanCancelApplicationResponse.newBuilder().setLoanApplication(loanApplication.build())
            .setContext(protoMapperUtil.buildResponseContext(ByteStringUtil.map(requestId)))
            .build();
    }

    @Override
    @Transactional
    public LoanInquiryApplicationResponse reInquiryLoanApplication(String requestId, LoanInquiryApplicationRequest request) {

        GetLoanApplicationDto loanApplicationDto = loanOriginationFeignHandler.getLoanApplicationByReference(request.getLoanApplicationId());
        validateAccess(loanApplicationDto);
        GetLoanApplicationDto reInquiryDto = loanOriginationFeignHandler.reInquiryLoanApplication(request.getLoanApplicationId());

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
            .setContext(protoMapperUtil.buildResponseContext(ByteStringUtil.map(requestId)))
            .build();
    }

    @Override
    public LoanListInstallmentsResponse getListInstallments(LoanListInstallmentsRequest request) {
        String loanAccountNumber = request.getLoanInstallmentQuery().getAccountIdsList().get(0).getRawValue();
        // todo performance consideration
        LoanSummaryDto summaryDto = loanEstablishmentFeignHandler.getLoanSummary(loanAccountNumber).orElseThrow(
            () -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_APPLICATION_NOT_FOUND));
        validateAccess(summaryDto);
        GetInstallmentsDto repaymentDto = loanScheduleRepaymentFeignHandler.getInstallments(loanAccountNumber);
        LoanListInstallmentsResponse.Builder response = LoanListInstallmentsResponse.newBuilder();

        var installmentPenaltyDto = new AggregatedInstallmentPenaltyDto();

        response.addAllLoanInstallments(repaymentDto.getRepayments().stream().map(installment -> {
            calculateAggregatedInstallmentPenaltyAmounts(installmentPenaltyDto, installment);
            LoanInstallment.Builder builder = LoanInstallment.newBuilder()
                .setAccountId(protoMapperUtil.mapAccountNumber(loanAccountNumber))
                .setOrdinalNumber(installment.getRepaymentNumber())
                .setStatus(resolveInstallmentStatus(installment))
                .setAmounts(fillInstallmentAmounts(installmentPenaltyDto, installment))
                    .setDates(LoanInstallmentDates.newBuilder()
                            .setDueDate(protoMapperUtil.mapDateTime(installment.getDueDate()))
                            .build());
            if (installment.isGuarantorPaid()) {
                Optional<Hint> paidHint = getGuarantorPaidHint();
                ActionButton actionButton = ActionButton
                        .newBuilder()
                        .setActionUri(URI.newBuilder().setAbsoluteString(getDetailHintActionUri(loanAccountNumber,installment.getRepaymentNumber())).build())
                        .setTitle(MessageUtil.getMessage(MessageKey.GUARANTOR_INSTALLMENT_DETAIL_BUTTON_TITLE))
                        .build();
                paidHint.ifPresent(hint -> builder.setLoanHint(hintMapper.mapLoanHint(hint).toBuilder()
                        .setActionButton(actionButton)));
            }
            return builder.build();
        }).toList());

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

        if (getLayoutType(repaymentDto.getCreditProductCode(), repaymentDto.getRepaymentParticipates()) == LoanLayoutType.REGULAR) {
            repaymentDto.getRepayments().stream()
                .filter(installment -> installment.getStatus() != InstallmentDto.Status.PAID)
                .findFirst()
                .ifPresent(nextUnpaidInstallment -> response.setAlert(generateAlertBanner(repaymentDto, nextUnpaidInstallment)));
        }

        return response.setContext(protoMapperUtil.buildResponseContext(request.getContext().getRequestId())).build();
    }

    @Override
    @Transactional
    public LoanRegisterApplicationResponse registerLoanApplication(String requestId, LoanRegisterApplicationRequest request) {
        String cif = SecurityUtils.getCif();
        String productCode;
        if (request.getLoanProductId().contains("/")) {
            productCode = protoMapperUtil.extractId(request.getLoanProductId());
        } else {
            productCode = request.getLoanProductId();
        }

        Product product = productService.getByCode(productCode);

        ProductStatusDto productStatusDto = productOnboardingFeignHandler.getEligibleProductStatus(cif, List.of(productCode))
                .stream().findFirst().orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));

        if (!productStatusService.isWhiteList(productStatusDto)) {
            log.info("register request for not white list product: {}, cif: {}", productCode, cif);
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_BAD_REQUEST_INPUT);
        }

        BigDecimal principalAmount = protoMapperUtil.mapBigDecimal(request.getLoanCustomization().getPrincipalAmount());
        Optional<BigDecimal> minAndMaxAmount = Optional.empty();

        if (product.isHasPreInitiate()) {
            validateCreditEngineActionIds(cif, productStatusDto, principalAmount, request.getLoanCustomization().getActionIdsList().stream().toList());
            minAndMaxAmount = Optional.of(principalAmount);
        }

        productPlanService.generateDecisionParams(productStatusDto, minAndMaxAmount, minAndMaxAmount).stream().filter(param ->
                BigDecimalUtils.areEqual(param.getLoanPrincipalAmount(), principalAmount) &&
                param.getLoanTerm().equals(request.getLoanCustomization().getInstallments())).findFirst().orElseThrow(() ->
                new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_BAD_REQUEST_INPUT));

        CreateLoanApplicationCommand createLoanApplicationCommand = mapper.toCreateLoanApplicationCommand(cif, request);
        createLoanApplicationCommand.setFundingAccount(accountFeignHandler.getAccountInfo(cif).getFindingAccountNumber());
        createLoanApplicationCommand.setRepaymentTenor(new TenorDto(TenorCode.MONTH, 1));
        createLoanApplicationCommand.setLoanTermTenor(new TenorDto(TenorCode.MONTH, createLoanApplicationCommand.numberOfRepayments));
        //set action ids in CreateLoanApplicationCommand
        if (product.isHasPreInitiate()) {
            Map<CreateLoanApplicationCommand.LoanApplicationNoteKey, Object> note = Map.of(CreateLoanApplicationCommand.LoanApplicationNoteKey.EXTERNAL_REFERENCES,
                    String.join(",", request.getLoanCustomization().getActionIdsList()));
            createLoanApplicationCommand.setNote(note);
        }

        GetLoanApplicationDto loanApplicationDto = loanOriginationFeignHandler.createLoanApplication(requestId, createLoanApplicationCommand);
        return LoanRegisterApplicationResponse.newBuilder()
            .setContext(protoMapperUtil.buildResponseContext(ByteStringUtil.map(requestId)))
            .setLoanApplication(buildLoanApplication(loanApplicationDto))
            .build();
    }

    @Override
    @Transactional
    public LoanSignContractResponse signContract(String requestId, LoanSignContractRequest request) {
        GetLoanApplicationDto getLoanApplicationDto = loanOriginationFeignHandler.getLoanApplicationByReference(request.getLoanApplicationId());
        validateCustomerOrGuarantorAccess(getLoanApplicationDto);
        SignLoanApplicationCommand signCommand = mapper.mapSignLoanApplicationCommand(requestId, request);
        if (request.hasChallenge()) {
            signCommand.setSignature(Base64.getEncoder().encodeToString(request.getChallenge().getSignature().toByteArray()));
        }
        return getLoanSignContractResponse(requestId, getLoanApplicationDto, signCommand);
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
        GetLoanApplicationDto loanApplicationDto = loanOriginationFeignHandler.getLoanApplicationByReference(loanApplicationRef);
        validateCustomerOrGuarantorAccess(loanApplicationDto);
        CreateContractDownloadLinkCommand command
            = new CreateContractDownloadLinkCommand(loanApplicationRef, CreateContractDownloadLinkCommand.ReportType.valueOf(reportType.name()));
        String downloadLink = loanOriginationFeignHandler.createCustomerContractDownloadLink(command);

        return ContractGetTermsResponse.newBuilder()
            .setDownloadUri(URI.newBuilder().setAbsoluteString(downloadLink).build())
            .setContext(protoMapperUtil.buildResponseContext(ByteStringUtil.map(requestId)))
            .build();
    }

    @Override
    public LoanGetSignatureDataResponse getPdfContractHash(String requestId, LoanGetSignatureDataRequest request) {
        CreateContractDraftCommand createContractDraftCommand = mapper.toCreateContractDraftCommand(requestId, request);
        GetLoanApplicationDto loanApplicationDto = loanOriginationFeignHandler.getLoanApplicationByReference(request.getLoanApplicationId());
        validateCustomerOrGuarantorAccess(loanApplicationDto);
        DraftContractDto draftContractDto = loanOriginationFeignHandler.createContractDraft(createContractDraftCommand);
        return LoanGetSignatureDataResponse.newBuilder()
            .setMessageDigest(GeneralTypeUtils.base64StringToByteArray(draftContractDto.getHash()))
            .setContext(protoMapperUtil.buildResponseContext(ByteStringUtil.map(requestId)))
            .build();
    }

    private void calculateAggregatedInstallmentPenaltyAmounts(AggregatedInstallmentPenaltyDto installmentPenaltyDto, InstallmentDto installment) {
        installmentPenaltyDto.getAggregatedUnpaidRepaymentAmount().updateAndGet(previousAmount -> previousAmount.add(installment.getUnpaidRepaymentAmount()));
        installmentPenaltyDto.getAggregatedUnpaidPenaltyAmount().updateAndGet(previousAmount -> previousAmount.add(installment.getUnpaidPenaltyAmount()));
        installmentPenaltyDto.getAggregatedUnpaidExtraPenaltyAmount().updateAndGet(previousAmount -> previousAmount.add(installment.getUnpaidExtraPenaltyAmount()));

        if (BigDecimalUtils.isGreaterThan(installment.getGracedPenaltyAmount(), BigDecimal.ZERO)) {
            installmentPenaltyDto.getAggregatedUnpaidPenaltyAmountForClientShow().getAndUpdate(previousAmount -> previousAmount.add(installment.getPenaltyAmount()));
        } else {
            installmentPenaltyDto.getAggregatedUnpaidPenaltyAmountForClientShow().getAndUpdate(previousAmount -> previousAmount.add(installment.getUnpaidPenaltyAmount()));
        }

        if (BigDecimalUtils.isGreaterThan(installment.getGracedExtraPenaltyAmount(), BigDecimal.ZERO)) {
            installmentPenaltyDto.getAggregatedUnpaidExtraPenaltyAmountForClientShow().getAndUpdate(previousAmount -> previousAmount.add(installment.getExtraPenaltyAmount()));
        } else {
            installmentPenaltyDto.getAggregatedUnpaidExtraPenaltyAmountForClientShow().getAndUpdate(previousAmount -> previousAmount.add(installment.getUnpaidExtraPenaltyAmount()));
        }
    }

    private LoanInstallmentAmounts fillInstallmentAmounts(AggregatedInstallmentPenaltyDto aggregatedInstallmentPenaltyDto, InstallmentDto installment) {
        LoanInstallmentAmounts.Builder loanInstallmentAmounts = LoanInstallmentAmounts.newBuilder();

        // Sude dirkard va Jarime dirkard
        if (BigDecimalUtils.isGreaterThan(aggregatedInstallmentPenaltyDto.getAggregatedUnpaidPenaltyAmountForClientShow().get(), BigDecimal.ZERO)
            || BigDecimalUtils.isGreaterThan(aggregatedInstallmentPenaltyDto.getAggregatedUnpaidExtraPenaltyAmountForClientShow().get(), BigDecimal.ZERO)) {
            loanInstallmentAmounts.setCumulativeOverallPenaltyAmount(protoMapperUtil.mapAmount(
                aggregatedInstallmentPenaltyDto.getAggregatedUnpaidPenaltyAmountForClientShow().get().add(aggregatedInstallmentPenaltyDto.getAggregatedUnpaidExtraPenaltyAmountForClientShow().get())));
        }

        // Sude dirkard
        if (BigDecimalUtils.notEqual(installment.getUnpaidPenaltyAmount(), BigDecimal.ZERO)) {
            loanInstallmentAmounts.setInterestInArrearsAmount(protoMapperUtil.mapAmount(installment.getUnpaidPenaltyAmount()));
        }

        // Jarime dirkard
        if (BigDecimalUtils.notEqual(installment.getUnpaidExtraPenaltyAmount(), BigDecimal.ZERO)) {
            loanInstallmentAmounts.setPenaltyAmount(protoMapperUtil.mapAmount(installment.getUnpaidExtraPenaltyAmount()));
        }

        if (BigDecimalUtils.notEqual(installment.getGracedPenaltyAmount(), BigDecimal.ZERO) || BigDecimalUtils.notEqual(installment.getGracedExtraPenaltyAmount(), BigDecimal.ZERO)) {
            loanInstallmentAmounts.setGracedPenaltyAmount(protoMapperUtil.mapAmount(installment.getGracedPenaltyAmount().add(installment.getGracedExtraPenaltyAmount())));
        }

        return loanInstallmentAmounts
            .setAmount(protoMapperUtil.mapAmount(installment.getRepaymentAmount().subtract(installment.getTotalNotGracedPenaltyAmount())))
            .setRemainingAmount(protoMapperUtil.mapAmount(installment.getUnpaidRepaymentAmount()))
            .setRepaymentAmount(protoMapperUtil.mapAmount(aggregatedInstallmentPenaltyDto.getAggregatedUnpaidRepaymentAmount().get()
                .subtract(aggregatedInstallmentPenaltyDto.getAggregatedUnpaidPenaltyAmount().get())
                .subtract(aggregatedInstallmentPenaltyDto.getAggregatedUnpaidExtraPenaltyAmount().get())))
            .setActualRepaymentAmount(protoMapperUtil.mapAmount(aggregatedInstallmentPenaltyDto.getAggregatedUnpaidRepaymentAmount().get()))
            .build();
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
        return accountFeignHandler.getAccountInfo(cif).getFullName();
    }

    private String generateGreetingMessage(String cif) {
        return getCustomerFullName(cif) + " " + MessageUtil.getMessage(MessageKey.LOAN_GREETING_WORD);
    }

    private LoanApplication buildLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        switch (loanApplicationDto.getLoanApplicationStatus()) {
            case WAITING_FOR_ADD_GUARANTOR:
                return buildWaitingForAddGuarantorLoanApplication(loanApplicationDto);
            case WAITING_FOR_GUARANTOR_APPROVE:
                return buildWaitingForGuarantorApproveLoanApplication(loanApplicationDto);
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
                Optional<LoanSummaryDto> loanSummaryDto = loanEstablishmentFeignHandler.getLoanSummaryByReferenceNumber(loanApplicationDto.getLoanApplicationReference());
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

        if (loanApplicationDto.getLastInquiryDate().plusMinutes(configFeignHandler.getInquiryCoolDownCuration().getValue()).isAfter(CurrentDateUtils.getCurrentZonedDateTime())) {
            stepBuilder.setInquiryAvailable(false);
        } else {
            stepBuilder.setInquiryAvailable(true);
        }

        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto)).toBuilder()
            .setCurrentStep(LoanApplicationStep.newBuilder().setInquiryResult(stepBuilder))
            .setStatus(LocalizedLoanApplicationStatus
                .newBuilder()
                .setRawValue(LoanApplicationStatus.LOAN_APPLICATION_STATUS_DENIED)
                .setLocalizedDescription(inquiryRejectedMessage)
                .build())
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

    private long getDaysUntilNextInquiryAvailable(GetLoanApplicationDto loanApplicationDto, Long inquiryCoolDown) {
        long daysBetweenInquiries = DateUtils.calculateDaysBetween(CurrentDateUtils.getCurrentZonedDateTime(), loanApplicationDto.getLastInquiryDate().plusMinutes(inquiryCoolDown));
        daysBetweenInquiries = BigDecimalUtils.max(BigDecimal.ONE, BigDecimal.valueOf(daysBetweenInquiries)).intValue();
        return daysBetweenInquiries;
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

    private LoanSignContractResponse getLoanSignContractResponse(String requestId, GetLoanApplicationDto getLoanApplicationDto, SignLoanApplicationCommand signCommand) {
        String cif = SecurityUtils.getCif();
        if (cif.equals(getLoanApplicationDto.getCif())) {
            GetLoanApplicationDto loanApplicationDto = loanOriginationFeignHandler.signLoanApplication(signCommand);
            return LoanSignContractResponse.newBuilder()
                .setLoanApplication(buildLoanApplication(loanApplicationDto))
                .setContext(protoMapperUtil.buildResponseContext(ByteStringUtil.map(requestId)))
                .build();
        }
        if ( Optional.ofNullable(getLoanApplicationDto.getGuarantorDetail()).isPresent()
            && getLoanApplicationDto.getGuarantorDetail().getGuarantorsCount() > 0) {
            var guarantee = loanOriginationFeignHandler.getGuaranteeGuarantorByCif(getLoanApplicationDto.getLoanApplicationReference(), cif);
            var signGuarantorInfo = loanOriginationFeignHandler.signLoanApplicationByGuarantor(requestId, guarantee.getGuaranteeId());
            log.info("signGuarantorInfo {}", signGuarantorInfo);
            return LoanSignContractResponse.newBuilder()
                .setLoanApplication(buildLoanApplication(getLoanApplicationDto))
                .setContext(protoMapperUtil.buildResponseContext(ByteStringUtil.map(requestId)))
                .build();
        }
        throw new IllegalArgumentException("Invalid Loan Application or CIF mismatch");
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
        // products that could not download contract
        List<String> notAllowedProductCodes = Optional.ofNullable(bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.NOT_DOWNLOADABLE_CONTRACT_PRODUCT_CODE))
                .orElseGet(BFFConfiguration::new)
                .getListValue();
        boolean downloadableContract = !notAllowedProductCodes.contains(loanSummaryDto.getCreditProductCode());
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
        Loan.Builder builder = mapper.mapLoan(loanApplicationDto, loanSummaryDto, getLayoutType(loanApplicationDto, loanSummaryDto), downloadableContract).toBuilder()
            .setStatus(LocalizedLoanStatus.newBuilder().setRawValue(LoanStatus.LOAN_STATUS_MATURED)
                .setLocalizedDescription(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_SETTLED_STATUS)).build());
        if (loanSummaryDto.getDisburseType() == DisburseTypeEnum.LOAN_BOX) {
            builder.setDisbursementInfo(buildDisburseInfo(loanSummaryDto));
        }

        if (BigDecimalUtils.notEqual(Optional.ofNullable(loanSummaryDto.getTotalLegalCostAmount()).orElse(BigDecimal.ZERO), BigDecimal.ZERO)) {
            builder.addAllExtraAmounts(List.of(addAllExtraAmountsToLoan(loanSummaryDto)));
        }
        return builder.setContractNumber(loanApplicationDto.getLoanApplicationReference().concat("/").concat(loanSummaryDto.getLoanAccountNumber()))
            .build();
    }

    private Loan buildEstablishedLoan(GetLoanApplicationDto loanApplicationDto, LoanSummaryDto loanSummaryDto, boolean downloadableContract) {
        Loan.Builder loanBuilder = mapper.mapLoan(loanApplicationDto, loanSummaryDto, getLayoutType(loanApplicationDto, loanSummaryDto), downloadableContract).toBuilder();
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
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto)).toBuilder()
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
        return mapper.toLoanApplication(loanApplicationDto, getLayoutType(loanApplicationDto)).toBuilder()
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

    private String buildLoanDescription(LoanSummaryDto loanSummaryDto) {
        if (loanSummaryDto.getNextRepaymentDate().isBefore(CurrentDateUtils.getCurrentLocalDate())) { //Loan repayment due date has passed
            return MessageUtil.getMessage(MessageKey.LOAN_STATUS_ARREARS_STAGE);

        } else if (loanSummaryDto.getNextRepaymentDate().isEqual(CurrentDateUtils.getCurrentLocalDate())) { //Loan repayment due date is today
            return MessageUtil.getMessage(MessageKey.LOAN_STATUS_DUE_DATE_HAS_ARRIVED);

        } else { //Loan repayment due date has not arrived
            if (loanSummaryDto.getAutomaticRepaymentStatus() == AutomaticRepaymentStatus.AUTOMATIC) {
                return MessageUtil.getMessage(MessageKey.LOAN_STATUS_AUTOMATIC_REPAYMENT)
                    + " " + BDateTime.fromProto(protoMapperUtil.mapDateTime(loanSummaryDto.getNextRepaymentDate()), LocaleContextHolder.getLocale()).getDateFormatted().getRelativeFullFormatted();
            } else {
                return MessageUtil.getMessage(MessageKey.LOAN_STATUS_MANUAL_REPAYMENT)
                    + " " + BDateTime.fromProto(protoMapperUtil.mapDateTime(loanSummaryDto.getNextRepaymentDate()), LocaleContextHolder.getLocale()).getDateFormatted().getRelativeFullFormatted();
            }
        }
    }

    private LoanLayoutType getLayoutType(String productCode, List<GetInstallmentsDto.RepaymentParticipate> repaymentParticipates) {
        return (CollectionUtils.isEmpty(repaymentParticipates))
            ? productService.getByCode(productCode).getInstallmentLayoutType()
            : repaymentParticipates.contains(GetInstallmentsDto.RepaymentParticipate.SELF)
            ? LoanLayoutType.REGULAR : LoanLayoutType.DELEGATED;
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

    private boolean isNullRepaymentParticipate(LoanSummaryDto summaryDto) {
        return Objects.isNull(summaryDto.getRepaymentParticipates()) || summaryDto.getRepaymentParticipates().isEmpty();
    }

    private boolean hasSelfRepaymentParticipate(LoanSummaryDto summaryDto) {
        return summaryDto.getRepaymentParticipates().contains(LoanSummaryDto.RepaymentParticipate.SELF);
    }

    private void validateCustomerCanCancel(GetLoanApplicationDto loanApplicationDto) {
        if (Boolean.FALSE == productService.getByCode(loanApplicationDto.getCreditProductCode()).getCancelable()) {
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_YOU_CAN_NOT_CANCEL_THE_LOAN_APPLICATION,
                loanApplicationDto.getLoanApplicationReference());
        }
    }

    private void validateAccess(GetLoanApplicationDto loanApplication) {
        if (!loanApplication.getCif().equals(SecurityUtils.getCif())) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
        }
    }

    private void validateCustomerOrGuarantorAccess(GetLoanApplicationDto loanApplication) {
        var cif = SecurityUtils.getCif();
        if (!Objects.equals(loanApplication.getCif(), cif)) {
            boolean hasGuarantors = Objects.nonNull(loanApplication.getGuarantorDetail().getGuarantorsCount()) &&
                                    loanApplication.getGuarantorDetail().getGuarantorsCount() > 0;
            if (hasGuarantors) {
                var noneMatch = loanApplication.getGuarantorDetail().getGuarantors().stream()
                        .map(GuarantorDTO::getCif)
                        .anyMatch(cif::equals);
                if (!noneMatch) {
                    throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
                }
            } else {
                throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
            }
        }
    }

    private void validateAccess(LoanSummaryDto summaryDto) {
        if (!summaryDto.getCif().equals(SecurityUtils.getCif())) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
        }
    }

    private LoanAlert generateAlertBanner(GetInstallmentsDto repayments, InstallmentDto nextUnpaidInstallment) {
        BannerAlert.BannerAlertBuilder bannerAlertBuilder = BannerAlert.builder();
        BannerAlert bannerAlert = null;
        if (showSuccessBanner(repayments)) {
            var ordinalPersianNumber = "";
            if (repayments.getSettlementFullyGrantMonth() == 1) {
                ordinalPersianNumber = MessageUtil.getMessage(MessageKey.NUMBER_ONE_PERSIAN_ORDINAL);
            } else {
                ordinalPersianNumber = stringMapperUtil.formatToCardinalNumber(repayments.getSettlementFullyGrantMonth())
                    .concat(MessageUtil.getMessage(MessageKey.PERSIAN_ORDINAL_SUFFIX_FOR_NUMBERS_THAN_ONE));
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


    private void validateCreditEngineActionIds(String cif, ProductStatusDto productStatusDto, BigDecimal principalAmount, List<String> actionIds) {
        if (actionIds.isEmpty()) {
            log.info("entered action id list is empty, cif: {}, productCode: {}", cif, productStatusDto.getCode());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_ACTION_ID_LIST_IS_EMPTY);
        }

        if (new HashSet<>(actionIds).size() != actionIds.size()) {
            log.info("entered reference numbers are duplicated, cif: {}, productCode: {}, entered references: {}", cif, productStatusDto.getCode(), actionIds);
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_BAD_REQUEST_INPUT);
        }

        Integer maxReferencesCount = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.ACTION_REFERENCES_MAX_NUMBER).getIntegerValue();
        if (maxReferencesCount < actionIds.size()) {
            log.info("entered references count is greater than maximum number, cif: {}, productCode: {}, max reference number: {}, entered references size:{}", cif, productStatusDto.getCode(), maxReferencesCount, actionIds.size());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_NUMBER_OF_REFERENCE_NUMBERS_EXCEEDS_THE_LIMIT, String.valueOf(maxReferencesCount));
        }

        List<CreditEngineCustomerActionDto> customerActions = creditEngineFeignHandler.getCustomerActions(cif, productStatusDto.getCode(), productStatusDto.getMaxAmount());
        List<CreditEngineCustomerActionDto> selectedActions = customerActions.stream().filter(creditEngineCustomerActionDto -> actionIds.contains(creditEngineCustomerActionDto.getReferenceNumber()))
            .toList();
        BigDecimal sumOfSelectedActions = selectedActions.stream().map(CreditEngineCustomerActionDto::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (!BigDecimalUtils.areEqual(sumOfSelectedActions, principalAmount) || selectedActions.size() != actionIds.size()) {
            log.info("sum of entered action's amount is not equal to principal amount, cif: {}, product code: {}, actionIds: {}, sum of selected actions: {}, principal amount: {}, selected actions count: {}",
                cif, productStatusDto.getCode(), actionIds, sumOfSelectedActions, principalAmount, selectedActions.size());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_REQUESTED_AMOUNT_IS_NOT_EQUAL_TO_SELECTED_ACTION_AMOUNTS);
        }
    }

    private Optional<Hint> getGuarantorPaidHint() {
        log.info("Build guarantor installment hint");
        return hintManagementService.getHintsByKeysInAndPagesIn(
                List.of(HintKey.INSTALLMENT_REPAID_BY_GUARANTOR_DETAIL),
                List.of(Hint.Page.INSTALLMENT_PAGE)).stream().findFirst();

    }

    private String getDetailHintActionUri(String accountNumber, Integer repaymentNumber) {
        String repaymentDetailUri = bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.GUARANTOR_REPAYMENT_DETAILS_PAGE_DEEP_LINK).getStringValue();
        repaymentDetailUri = GlobalSystemConstant.BASE_ACTION_URI.concat(repaymentDetailUri);

        return placeHolderUtil.render(repaymentDetailUri, Map.of(
                "accountNumber", accountNumber,
                "repaymentNumber", repaymentNumber
        ));
    }

}