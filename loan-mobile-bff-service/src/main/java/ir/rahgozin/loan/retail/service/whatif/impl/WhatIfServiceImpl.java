package ir.rahgozin.loan.retail.service.whatif.impl;

import com.blubank.commons.types.types.BDecimalValue;
import com.blubank.commons.types.util.NumberUtil;
import com.google.protobuf.ByteString;
import com.google.protobuf.Duration;
import com.ibm.icu.number.NumberFormatter;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.http.Method;
import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.config.SystemConfig;
import ir.rahgozin.loan.common.dto.TenorCode;
import ir.rahgozin.loan.common.dto.TenorDto;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.common.exception.LogUtils;
import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.retail.client.exception.ExternalServiceErrorCodeEnums;
import ir.rahgozin.loan.retail.client.loanonboarding.ProductOnboardingFeignHandler;
import ir.rahgozin.loan.retail.client.loanproduct.client.ProductFeign;
import ir.rahgozin.loan.retail.client.loanproduct.model.DecisionParam;
import ir.rahgozin.loan.retail.client.loanproduct.model.DecisionResultDto;
import ir.rahgozin.loan.retail.client.loanproduct.model.ProductBulkDecisionMakerRequest;
import ir.rahgozin.loan.retail.infrastructure.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.ProtoMathUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.ProductHint;
import ir.rahgozin.loan.retail.model.dto.GetWhatifDto;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.*;
import ir.rahgozin.loan.retail.repository.bffconfiguration.entity.BFFConfiguration;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapper;
import ir.rahgozin.loan.retail.service.product.ProductStatusService;
import ir.rahgozin.loan.retail.service.productgraylist.ProductGrayListManagementService;
import ir.rahgozin.loan.retail.service.productplan.ProductPlanService;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.hint.HintProfileService;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.service.whatif.WhatIfService;
import ir.rahgozin.loan.retail.service.whatif.config.EMICalcCacheConfig;
import ir.rahgozin.loan.retail.service.whatif.mapper.WhatIfServiceMapper;
import ir.rahgozin.loan.retail.service.whatif.model.LoanScheduleItem;
import ir.rahgozin.loan.retail.service.whatif.model.RepaymentOptions;
import ir.rahgozin.loan.retail.service.whatif.model.WhatIfResult;
import ir.rahgozin.loanschedule.enumerations.LoanScheduleTypeEnum;
import ir.rahgozin.loanschedule.schedule.data.LoanScheduleDataResponse;
import ir.rahgozin.loanschedule.schedule.data.servicedata.LoanScheduleRequest;
import ir.rahgozin.loanschedule.schedule.service.ScheduleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import solutions.saman.base.AmountRange;
import solutions.saman.bluebank.*;
import solutions.saman.bluebank.services.LoanInitiateApplicationRequest;
import solutions.saman.bluebank.services.LoanInitiateApplicationResponse;

import java.math.BigDecimal;
import java.net.URL;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WhatIfServiceImpl implements WhatIfService {

    final ProductGrayListManagementService productGrayListManagementService;
    final ProductOnboardingFeignHandler productOnboardingFeignHandler;
    final CacheableGenerateEMIService cacheableGenerateEMIService;
    final BFFConfigurationService bFFConfigurationService;
    final ProductStatusService productStatusService;
    final ProductPlanService productPlanService;
    final HintProfileService hintProfileService;
    final ProtoMapperUtil protoMapperUtil;
    final ProductService productService;
    final ProtoMathUtil protoMathUtil;
    final ProductFeign productFeign;
    final WhatIfServiceMapper mapper;
    final HintMapper hintMapper;
    final GlobalAppInfo globalAppInfo;
    final MinioClient minioClient;
    final SystemConfig systemConfig;


    public static final String TERMS_CONDITION_TEMPLATE_BUCKET_NAME = "loan-terms-condition";


    public LoanInitiateApplicationResponse whatIf(LoanInitiateApplicationRequest request) {
        String productCode;
        validateAppVersion(request);
        String cif = SecurityUtils.getCif();

        if (request.getLoanProductId().contains("/")) {
            productCode = protoMapperUtil.extractId(request.getLoanProductId());
        } else if (request.getLoanApplicationInitiateQuery().getLoanProductId().isEmpty()) {
            productCode = request.getLoanProductId();
        } else {
            productCode = request.getLoanApplicationInitiateQuery().getLoanProductId();
        }

        ProductStatusDto productStatusDto = productOnboardingFeignHandler.getEligibleProductStatus(cif, List.of(productCode))
                .stream().findFirst().orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));
        log.info("product status fetched with code {} for cif {}", productStatusDto.getCode(), cif);

        Product product = productService.getByCode(productStatusDto.getCode());
        boolean isGrayList = productGrayListManagementService.isGrayList(product, productStatusDto, cif);
        boolean isWhiteList = productStatusService.isWhiteList(productStatusDto);

        validateProduct(productStatusDto, cif, isWhiteList, isGrayList);

        if (BigDecimalUtils.areEqual(productStatusDto.getMaxAmount(), BigDecimal.ZERO)) {
            return buildAlertResponse(ErrorMessageKey.LOAN_APPLICATION_HAS_NOT_REMINDED_CREDIT, request.getContext().getRequestId());
        }

        Optional<BigDecimal> minAmount = Optional.empty();
        Optional<BigDecimal> maxAmount = Optional.empty();
        if (!AmountRange.getDefaultInstance().equals(request.getLoanApplicationInitiateQuery().getAmountRange())) {
            if (product.isCreditEngineInquiryRequired() && isGrayList || (product.isHasPreInitiate() && isWhiteList)) {
                minAmount = Optional.of(new BigDecimal(request.getLoanApplicationInitiateQuery().getAmountRange().getMinimumDecimalValue()));
                maxAmount = Optional.of(new BigDecimal(request.getLoanApplicationInitiateQuery().getAmountRange().getMaximumDecimalValue()));
                validateInputAmountRange(productStatusDto, minAmount.get(), maxAmount.get(), product.isHasPreInitiate());
            } else if (product.isHasPreInitiate()) {
                log.info("User by cif {} requested what if for product {} in not white list state", cif, product.getCode());
                throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_PRODUCT_IS_NOT_AVAILABLE_FOR_USER);
            } else {
                log.info("User by cif {} tries to change whatif deep link, product code: {}, isCreditEngineInquiryRequired: {}, has pre-initiate: {}", cif, productCode, product.isCreditEngineInquiryRequired(), product.isHasPreInitiate());
            }
        }

        GetWhatifDto whatIfDto = mapper.toGetWhatifDto(getWhatIfSteps(productStatusDto, minAmount, maxAmount));
        List<Hint> hints = productService.getProductHintsByPages(productStatusDto.getCode(),
                hintMapper.toHintPages(List.of(HintPage.CALCULATOR_PAGE,HintPage.LOAN_APPLICATION_REGISTER)));

        LoanApplicationStepCustomizeProduct.Builder customizeProductBuilder = LoanApplicationStepCustomizeProduct.newBuilder();
        setTerms(product, customizeProductBuilder);
        setProductDescription(productStatusDto.getCode(), hints, customizeProductBuilder, cif, isWhiteList, isGrayList);
        setHintList(customizeProductBuilder, hints, productStatusDto.getCode(), cif, isWhiteList, isGrayList);
        List<LoanHint> discountHints = getLoanHintsByKeys(hints, productStatusDto.getCode(), cif,
                Set.of(HintKey.DISCOUNT_APPLIED_NOTE, HintKey.DISCOUNT_NOT_APPLIED_NOTE), isWhiteList, isGrayList);
        String cardPath = isWhiteList ? globalAppInfo.getWhiteListProductImagePath() : globalAppInfo.getGrayListProductImagePath();
        LoanApplication loanApplication = LoanApplication.newBuilder()
                .setProduct(mapper.toLoanProduct(productStatusDto, cardPath))
                .setCurrentStep(LoanApplicationStep.newBuilder()
                        .setCustomizeProduct(customizeProductBuilder.addAllHints(buildAllHints(productStatusDto, hints))
                                .addAllPrincipalCustomizations(whatIfDto.getLoanSchedules().stream()
                                        .map(whatifItem -> {
                                            var customizationPrincipal = mapper.toLoanApplicationCustomizationPrincipal(whatifItem, productStatusDto.getGuarantorsCount());
                                            customizationPrincipal = fillDiscountAmountsAndHintsAndGuarantorsCount(discountHints,
                                                    whatifItem, whatIfDto.getSettlementFullyGrantMonth(),
                                                    customizationPrincipal.toBuilder(), productStatusDto.getGuarantorsCount());
                                            return customizationPrincipal;
                                        }).collect(Collectors.toList()))
                                .build()))
                .build();
        if (!whatIfDto.getSettlementFullyGrantMonth().equals(0)
                && whatIfDto.getLoanSchedules().get(0).getRepaymentOptions().get(0).getNumberOfRepayments() <= whatIfDto.getSettlementFullyGrantMonth()) {
            loanApplication.toBuilder().getCurrentStep().toBuilder().getCustomizeProduct().toBuilder()
                    .setHint(buildProductHint(whatIfDto))
                    .build();
        }

        return LoanInitiateApplicationResponse.newBuilder()
                .setContext(protoMapperUtil.buildResponseContext(request.getContext().getRequestId()))
                .setLoanApplication(loanApplication)
                .build();
    }

    private void setTerms(Product product, LoanApplicationStepCustomizeProduct.Builder customizeProductBuilder) {
        log.info("Product on showing terms and conditions {}", product);
        var terms = productService.getByProduct(product);
        log.info("Terms of Product {} is {} or null", product, terms);
        if (terms.isPresent()) {
            LoanProductTermsAndCondition.Builder termsBuilder = LoanProductTermsAndCondition.newBuilder();
            HashMap<String, String> header = new HashMap<>();
            header.put("response-content-type", MediaType.TEXT_HTML_VALUE);
            URL minioURL = null;
            try {
                var args = GetPresignedObjectUrlArgs.builder()
                    .bucket(TERMS_CONDITION_TEMPLATE_BUCKET_NAME)
                    .object("product".concat("_").concat(product.getCode()).concat(".html"))
                    .method(Method.GET)
                    .extraQueryParams(header)
                    .expiry(systemConfig.getMinioConfig().getDownloadExpiration())
                    .build();
                log.info("Args on terms and condition methods {}", args);
                var minioObject = minioClient.getPresignedObjectUrl(args);
                if (minioObject == null) {
                    log.error("Failed to generate Pre signed URL: minioObject is null");
                    throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_BAD_REQUEST_INPUT);
                }
                minioURL = new URL(minioObject);
            } catch (Exception e) {
                log.error(LogUtils.getErrorPattern(e));
            }
            var link = systemConfig.getMinioConfig().getDownloadAddress() + minioURL.getPath() + "?" + minioURL.getQuery();
            termsBuilder.setTitle(terms.get().getTitle());
            termsBuilder.setLinkTitle(terms.get().getLinkTitle());
            termsBuilder.setTermConditionLink(link);
            termsBuilder.setErrorMessage(terms.get().getErrorMessage());
            customizeProductBuilder.setLoanProductTermsCondition(termsBuilder);
        }
    }

    @RequiredArgsConstructor
    @Component
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class CacheableGenerateEMIService {
        @Cacheable(value = EMICalcCacheConfig.EMI_LOAN_SCHEDULES, key = "{#schedulerRequestData.interestDetails.interestRate,#schedulerRequestData.interestDetails.interestRateBase,#schedulerRequestData.loanAmount,#numberOfRepayments}")
        public List<LoanScheduleDataResponse> calculate(LoanScheduleRequest schedulerRequestData, Integer numberOfRepayments) {
            return ScheduleService.scheduleByEMICalculator(schedulerRequestData);
        }
    }

    private void validateProduct(ProductStatusDto dto, String cif, boolean isWhiteList, boolean isGrayList) {
        List<String> visibleProductCodes = productService.getVisibleBannerProductCodes().stream().map(Product::getCode).toList();

        if (BigDecimalUtils.areEqual(dto.getMaxAmount(), BigDecimal.ZERO)) {
            log.error("product status max amount equals zero, code {} for cif {}", dto.getCode(), cif);
            throw new LoanGeneralException(ExternalServiceErrorCodeEnums.ERROR_LOAN_APPLICATION_HAS_NOT_REMINDED_CREDIT);
        }

        validateAccess(visibleProductCodes, dto, cif, isWhiteList, isGrayList);

        productOnboardingFeignHandler.validateProduct(dto.getCode(), cif);
    }

    private void validateInputAmountRange(ProductStatusDto productStatusDto, BigDecimal minAmount, BigDecimal maxAmount, boolean hasPreInitiate) {
        if (!BigDecimalUtils.isBetween(minAmount, productStatusDto.getMinAmount(), productStatusDto.getMaxAmount()) ||
                !BigDecimalUtils.isBetween(maxAmount, productStatusDto.getMinAmount(), productStatusDto.getMaxAmount())) {
            log.info("entered amount range is not in product's amount's bound product range: {} - {}, input range: {} - {}", productStatusDto.getMinAmount(), productStatusDto.getMaxAmount(), minAmount, maxAmount);
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_REQUESTED_AMOUNT_IS_OUT_OF_PRODUCT_AMOUNT_RANGE);
        }
        if (hasPreInitiate && !BigDecimalUtils.areEqual(minAmount, maxAmount)) {
            log.info("entered amount range is not equal from pre-initiate page, input range: {} - {}", minAmount, maxAmount);
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_REQUESTED_AMOUNT_RANGE_HAS_NOT_EQUAL_MIN_AND_MAX);
        }
    }

    private WhatIfResult getWhatIfSteps(ProductStatusDto productStatusDto, Optional<BigDecimal> minAmount, Optional<BigDecimal> maxAmount) {

        LoanScheduleTypeEnum scheduleType = mapper.toLoanScheduleTypeEnumGrayListProduct(productStatusDto.getInstallmentType());
        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(productStatusDto, minAmount, maxAmount);
        log.info("decision params generated, product status code {}, generated decisions count is {}", productStatusDto.getCode(), decisionParams.size());

        List<DecisionResultDto> decisionResultList = productFeign.getBulkDecision(ProductBulkDecisionMakerRequest.builder()
                .productCode(productStatusDto.getCode())
                .decisionParams(decisionParams).build()).getDecisionList();

        TreeMap<BigDecimal, LoanScheduleItem> whatIfLoanScheduleItems = getScheduleList(scheduleType, decisionResultList);

        return WhatIfResult.builder()
                .whiteListId(Long.valueOf(productStatusDto.getCode()))
                .loanSchedules(whatIfLoanScheduleItems.values().stream().toList())
                .maxLoanAmount(productStatusDto.getMaxAmount())
                .interestRate(productStatusDto.getInterestRate())
                .maxNumberOfRepayments(productStatusDto.getMaxInstallmentCount())
                .settlementFullyGrantMonth(productStatusDto.getSettlementFullyGrantMonth())
                .build();
    }

    private TreeMap<BigDecimal, LoanScheduleItem> getScheduleList(LoanScheduleTypeEnum scheduleType, List<DecisionResultDto> decisionResultList) {
        TreeMap<BigDecimal, LoanScheduleItem> whatIfLoanScheduleItems = new TreeMap<>();

        Map<BigDecimal, List<DecisionResultDto>> decisionResultmap = decisionResultList.stream().collect(Collectors.groupingBy(item -> item.getPrincipalAmount()));

        decisionResultmap.forEach((amount, decisionList) -> {
            ArrayList<RepaymentOptions> whatIfDto = new ArrayList<>();
            decisionList.forEach(decision -> {
                Integer installmentCount = decision.getLoanTerm();

                LoanScheduleRequest schedulerRequestData = ScheduleService.getLoanScheduleRequest(scheduleType,
                        decision.getPrincipalAmount(), installmentCount, new TenorDto(TenorCode.MONTH, 1),
                        decision.getInterestRate(), BigDecimal.ZERO, CurrentDateUtils.getCurrentLocalDate(), new TenorDto(TenorCode.MONTH, installmentCount), null);

                List<LoanScheduleDataResponse> scheduleRepayments = cacheableGenerateEMIService.calculate(schedulerRequestData, installmentCount);
                RepaymentOptions repaymentOptions = new RepaymentOptions();
                repaymentOptions.setNumberOfRepayments(installmentCount);
                int firstRepaymentIndex = scheduleRepayments.get(0).getRepaymentNumber() == 0 ? 1 : 0;
                repaymentOptions.setRepaymentAmount(scheduleRepayments.get(firstRepaymentIndex).getRepaymentAmount());
                if (installmentCount > 1) {
                    repaymentOptions.setLastRepaymentAmount(
                            scheduleRepayments.get(scheduleRepayments.size() - 1).getRepaymentAmount());
                }
                AtomicReference<BigDecimal> repaymentSum = new AtomicReference<>(BigDecimal.ZERO);
                AtomicReference<BigDecimal> interestSum = new AtomicReference<>(BigDecimal.ZERO);

                scheduleRepayments.forEach(loanScheduleDataResponse -> {
                    repaymentSum.getAndUpdate(sum -> sum.add(loanScheduleDataResponse.getRepaymentAmount()));
                    interestSum.getAndUpdate(sum -> sum.add(loanScheduleDataResponse.getInterestAmount()));
                });
                repaymentOptions.setLoanAmountPlusInterest(repaymentSum.get());
                repaymentOptions.setLoanInterestAmount(interestSum.get());
                repaymentOptions.setDisburseFeeAmount(decision.getChargeAmount());
                repaymentOptions.setInterestRate(decision.getInterestRate());

                whatIfDto.add(repaymentOptions);
            });
            if (whatIfDto.isEmpty()) {
                throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND);
            }
            LoanScheduleItem loanScheduleItem = LoanScheduleItem.builder()
                    .loanAmount(amount)
                    .repaymentOptions(whatIfDto)
                    .build();
            whatIfLoanScheduleItems.put(amount, loanScheduleItem);
        });

        return whatIfLoanScheduleItems;
    }

    private void validateAccess(List<String> visibleProductCodes, ProductStatusDto productStatusDto, String cif, boolean isWhiteList, boolean isGrayList) {
        if (visibleProductCodes.contains(productStatusDto.getCode())) {
            if (!isWhiteList) {
                log.error("customer with cif :{} is not whiteList for productCode :{}", cif , productStatusDto.getCode() );
                if (!isGrayList) {
                    log.error("customer with cif :{} is not grayList for productCode :{}", cif , productStatusDto.getCode() );
                    throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
                }
            }
        } else {
            log.error("product with code :{} is not accessible for cif :{}", productStatusDto.getCode() , cif);
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
        }
    }

    private void setProductDescription(String productCode, List<Hint> hints, LoanApplicationStepCustomizeProduct.Builder builder,
                                       String cif, boolean isWhiteList, boolean isGrayList) {
        List<Hint> productDescHints = hints.stream().filter(hint -> hint.getType().equals(HintTypeEnum.PRODUCT_DESC_V2)).toList();

        if (isGrayList) {
            log.info("User with cif {} is gray list for product by code {}", cif, productCode);
            productDescHints.stream().filter(hint -> Hint.State.GRAY_LIST.equals(hint.getState())).findFirst()
                    .ifPresent(hint -> builder.setProductDescription(hint.getMessage()));
        } else if (isWhiteList) {
            log.info("User with cif {} is white list for product by code {}", cif, productCode);
            productDescHints.stream().filter(hint -> Hint.State.WHITE_LIST.equals(hint.getState())).findFirst()
                    .ifPresent(hint -> builder.setProductDescription(hint.getMessage()));
        }
    }

    private String buildProductHint(GetWhatifDto whatIfDto) {
        return String.format(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_HINT_AFTER_INTEREST_GRANT_MONTH),
                NumberFormatter.withLocale(LocaleContextHolder.getLocale()).format(whatIfDto.getSettlementFullyGrantMonth()).toString());
    }

    private List<LoanApplicationStepCustomizeProductHint> buildAllHints(ProductStatusDto productStatusDto, List<Hint> hints) {
        return hints.stream().filter(hint -> getWhatIfHintTypes().contains(hint.getType())).map(hint -> generateHint(hint, productStatusDto)).collect(Collectors.toList());
    }

    private List<HintTypeEnum> getWhatIfHintTypes() {
        return List.of(HintTypeEnum.LESS_FEE, HintTypeEnum.FEE_NOTE, HintTypeEnum.CONFIRMATION, HintTypeEnum.PRODUCT_DESC_V1);
    }

    // Todo remove different methods for mapping Hint entity, create a single mapper for it
    private LoanApplicationStepCustomizeProductHint generateHint(Hint hintEntity, ProductStatusDto productStatusDto) {
        // Todo don't use ProductHint
        ProductHint.ProductHintBuilder productHintBuilder = ProductHint.builder();
        ProductHint productHint;
        List<HintPlaceHoldersEnum> placeHolders = hintProfileService.getHintParameters(hintEntity);
        productHintBuilder.message(hintEntity.getMessage());
        placeHolders.forEach(placeHolder -> {
            switch (placeHolder) {
                case PRODUCT_NAME -> productHintBuilder.addPlaceHolders(productStatusDto.getName());
                case PRODUCT_MAX_AMOUNT -> productHintBuilder.addPlaceHolders(NumberUtil.convertNumberToText(productStatusDto.getMaxAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE)));
                case PRODUCT_MAX_INSTALLMENT -> productHintBuilder.addPlaceHolders(new BDecimalValue(productStatusDto.getMaxInstallmentCount().toString(), LocaleContextHolder.getLocale()).getLocalizedDescription());
                default -> throw new IllegalArgumentException("Unexpected enum constant: " + placeHolder);
            }
        });

        switch (hintEntity.getType()) {
            case PRODUCT_DESC_V1 : productHintBuilder.generalPosition();
            case LESS_FEE : productHintBuilder.generalPosition().addPlaceHolders(hintEntity.getMessage());
            case FEE_NOTE : productHintBuilder.feeNotePosition();
            case CONFIRMATION: productHintBuilder.confirmationPosition();
            case UNSPECIFIED : break;
            default : throw new IllegalArgumentException("Unexpected enum constant: " + hintEntity.getType());
        }

        productHint = switch (hintEntity.getAlertLevel()) {
            case UNSPECIFIED -> productHintBuilder.unspecified();
            case SUCCESS -> productHintBuilder.success();
            case INFO -> productHintBuilder.info();
            case WARNING -> productHintBuilder.warning();
            case TRIVIAL -> productHintBuilder.trivial();
            case HIGH_EMPHASIS -> productHintBuilder.highEmphasis();
            default -> throw new IllegalArgumentException("Unexpected enum constant: " + hintEntity.getType());
        };


        return Optional.ofNullable(productHint)
                .map(mapper::toLoanApplicationStepCustomizeProductHint)
                .orElse(LoanApplicationStepCustomizeProductHint.getDefaultInstance());
    }

//    TODO: we should implement general hint mapping (tech-debt)
    private void setHintList(LoanApplicationStepCustomizeProduct.Builder builder,List<Hint> hints, String productCode,
                             String cif, boolean isWhiteList, boolean isGrayList) {
        Set<HintKey> hintKeys = Set.of(HintKey.PRODUCT_OVERVIEW_DETAIL, HintKey.LOAN_APPLICATION_DEADLINE, HintKey.FEE_NOTE);
        List<LoanHint> loanHints = getLoanHintsByKeys(hints, productCode, cif, hintKeys, isWhiteList, isGrayList);
        builder.addAllHintList(loanHints);
    }

//    TODO: we should implement general hint mapping (tech-debt)
    private List<LoanHint> getLoanHintsByKeys(List<Hint> hints, String productCode, String cif, Set<HintKey> hintKeys,
                                              boolean isWhiteList, boolean isGrayList) {
        List<LoanHint> loanHints = new ArrayList<>();
        List<Hint> filteredHints = hints.stream().filter(hint ->
                hintKeys.contains(hint.getKey())).toList();

        if (isGrayList) {
            log.info("Try to set hints in GrayList State for cif :{} and productCode :{}", cif, productCode);
            filteredHints.stream().filter(hint -> Hint.State.GRAY_LIST.equals(hint.getState()))
                    .forEach(hint -> loanHints.add(hintMapper.mapLoanHint(hint)));

        } else if (isWhiteList) {
            log.info("Try to set hints in WhiteList State for cif :{} and productCode :{}", cif, productCode);
            filteredHints.stream().filter(hint -> Hint.State.WHITE_LIST.equals(hint.getState()))
                    .forEach(hint -> loanHints.add(hintMapper.mapLoanHint(hint)));
        }
        return loanHints;
    }

    private LoanApplicationCustomizationPrincipal fillDiscountAmountsAndHintsAndGuarantorsCount(List<LoanHint> discountHints, GetWhatifDto.WhatifItem whatifItem, Integer settlementFullyGrantMonth,
                                                                                                LoanApplicationCustomizationPrincipal.Builder builder, Integer guarantorsCount) {
        IntStream.range(0, builder.getCasesList().size()).forEach(i -> {
            LoanApplicationCustomizationCase.Builder caseBuilder = builder.getCases(i).toBuilder();
            GetWhatifDto.WhatifRepaymentOptions option = whatifItem.getRepaymentOptions().get(i);
            BigDecimal feeAmount = option.getDisburseFeeAmount();
            BigDecimal interestRate = option.getInterestRate();
            if (!BigDecimalUtils.isZero(feeAmount)) {
                caseBuilder.setFeeAmount(protoMapperUtil.mapAmount(feeAmount));
            }
            caseBuilder.setInterestRate(protoMapperUtil.mapPercent(interestRate));
            //Todo set discount hints using Hint entity instead of MessageUtil
            if (!settlementFullyGrantMonth.equals(0)) {
                if (option.getNumberOfRepayments() <= settlementFullyGrantMonth) {
                    List<LoanHint> discountAppliedNotes = discountHints.stream().filter(discountHint ->
                            discountHint.getId().equals(HintKey.DISCOUNT_APPLIED_NOTE.toString())).toList();

                    caseBuilder.setDiscountAmount(protoMapperUtil.mapAmount(option.getLoanInterestAmount()));
                    caseBuilder.setDiscountHint(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_HINT_BEFORE_INTEREST_GRANT_MONTH));
                    caseBuilder.addAllHints(discountAppliedNotes);
                    caseBuilder.setTotalRepaymentAmount(protoMathUtil.subtract(caseBuilder.getTotalRepaymentAmount(), caseBuilder.getDiscountAmount()));
                    if (option.getNumberOfRepayments() > 1) {
                        caseBuilder.setOutstandingAmount(protoMathUtil.subtract(caseBuilder.getOutstandingAmount(), caseBuilder.getDiscountAmount()));
                    }
                } else {
                    List<LoanHint> discountNotAppliedNotes = discountHints.stream().filter(discountHint ->
                            discountHint.getId().equals(HintKey.DISCOUNT_NOT_APPLIED_NOTE.toString())).toList();

                    caseBuilder.setDiscountHint(String.format(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_HINT_AFTER_INTEREST_GRANT_MONTH),
                            NumberFormatter.withLocale(LocaleContextHolder.getLocale()).format(settlementFullyGrantMonth).toString()));
                    caseBuilder.addAllHints(discountNotAppliedNotes);
                }
            }
            Optional.ofNullable(guarantorsCount).ifPresent(caseBuilder::setRequiredGuarantorsCount);
            builder.setCases(i, caseBuilder.build());
        });
        return builder.build();
    }

    private LoanInitiateApplicationResponse buildAlertResponse(ErrorMessageKey alertMessage, ByteString requestId) {
        return LoanInitiateApplicationResponse.newBuilder()
                .setContext(protoMapperUtil.buildResponseContext(requestId))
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

    private void validateAppVersion(LoanInitiateApplicationRequest request) {
        BFFConfiguration config = bFFConfigurationService.getGeneralConfig(BFFConfigurationEnum.APP_MIN_SUPPORTED_VERSION);
        if (Objects.nonNull(config)) {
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
