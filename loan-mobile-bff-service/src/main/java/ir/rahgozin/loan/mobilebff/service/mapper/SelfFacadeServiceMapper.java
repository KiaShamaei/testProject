package ir.rahgozin.loan.mobilebff.service.mapper;


import com.blubank.commons.types.types.BAmount;
import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.loaninterface.config.model.command.GetHierarchicalConfigCommand;
import ir.rahgozin.loan.loaninterface.config.model.enumuration.LoanLayoutType;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.loaninterface.loanorigination.model.command.CreateContractDraftCommand;
import ir.rahgozin.loan.loaninterface.loanorigination.model.command.CreateLoanApplicationCommand;
import ir.rahgozin.loan.loaninterface.loanorigination.model.command.SignLoanApplicationCommand;
import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.loaninterface.loanschedulerepayment.model.dto.GetWhatifDto;
import ir.rahgozin.loan.loaninterface.onboarding.dto.AvailableProductDto;
import ir.rahgozin.loan.mobilebff.config.MapstructConfig;
import ir.rahgozin.loan.mobilebff.model.BannerAlert;
import ir.rahgozin.loan.mobilebff.model.enumuration.BannerColorEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.MessageKey;
import ir.rahgozin.loan.mobilebff.utils.ImageAssetFactory;
import ir.rahgozin.loan.mobilebff.utils.MessageUtil;
import ir.rahgozin.loan.mobilebff.utils.ProtoMathUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.StringMapperUtil;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import solutions.saman.bluebank.*;
import solutions.saman.bluebank.services.LoanGetSignatureDataRequest;
import solutions.saman.bluebank.services.LoanRegisterApplicationRequest;
import solutions.saman.bluebank.services.LoanSignContractRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;


@Mapper(config = MapstructConfig.class)
public abstract class SelfFacadeServiceMapper {

    @Autowired
    protected ProtoMapperUtil protoMapperUtil;
    @Autowired
    ProtoMathUtil protoMathUtil;
    @Autowired
    protected ImageAssetFactory imageAssetFactory;
    @Autowired
    protected StringMapperUtil stringMapperUtil;

    @Mapping(target = "id", source = "getLoanApplicationDto.loanApplicationReference")
    @Mapping(target = "product", expression = "java(toLoanProduct(getLoanApplicationDto, loanLayoutType, null))")
    public abstract LoanApplication toLoanApplication(GetLoanApplicationDto getLoanApplicationDto, LoanLayoutType loanLayoutType);

    @Mapping(target = "creditProductCode", source = "request.loanProductId", qualifiedByName = "extractId")
    @Mapping(target = "loanAmount", source = "request.loanCustomization.principalAmount")
    @Mapping(target = "numberOfRepayments", source = "request.loanCustomization.installments")
    public abstract CreateLoanApplicationCommand toCreateLoanApplicationCommand(String cif, LoanRegisterApplicationRequest request);

    @Mapping(target = "id", source = "availableProduct.code", qualifiedByName = "mapId")
    @Mapping(target = "maximumAmount", source = "availableProduct.maxAmount")
    @Mapping(target = "maximumInstallments", source = "availableProduct.maxInstallmentCount")
    @Mapping(target = "image", expression = "java(imageAssetFactory.loanProductBanner(availableProduct.getCode(), BannerColorEnum.BLUE))")
    @Mapping(target = "action", source = "loanProductAction")
    public abstract LoanProduct toLoanProduct(LoanProductAction loanProductAction,AvailableProductDto availableProduct,BannerColorEnum bannerColorEnum);

    @Mapping(target = "id", source = "availableProduct.code", qualifiedByName = "mapId")
    @Mapping(target = "maximumAmount", source = "availableProduct.maxAmount")
    @Mapping(target = "maximumInstallments", source = "availableProduct.maxInstallmentCount")
    @Mapping(target = "image", expression = "java(imageAssetFactory.loanProductBanner(availableProduct.getCode(), BannerColorEnum.BLUE))")
    public abstract LoanProduct toLoanProduct(AvailableProductDto availableProduct,BannerColorEnum bannerColorEnum);

    @Mapping(target = "maximumAmount", source = "maximumAmount")
    @Mapping(target = "interestRate", source = "interestRate")
    @Mapping(target = "maximumInstallments", source = "maximumInstallments")
    @Mapping(target = "image", expression = "java(imageAssetFactory.loanProductBanner(bannerColorEnum))")
    @Mapping(target = "action", source = "loanProductAction")
    public abstract LoanProduct toLoanProduct(LoanProductAction loanProductAction,BigDecimal interestRate,BigDecimal maximumAmount, Integer maximumInstallments, BannerColorEnum bannerColorEnum);
    @Named("toLoanProduct")
    @Mapping(target = "id", source = "loanApplicationDto.creditProductCode", qualifiedByName = "mapId")
    @Mapping(target = "name", source = "loanApplicationDto.creditProductName")
    @Mapping(target = "type", source = "loanLayoutType")
    @Mapping(target = "image", expression = "java(imageAssetFactory.loanProductBanner(loanApplicationDto.getCreditProductCode(), BannerColorEnum.BLUE))")
    public abstract LoanProduct toLoanProduct(GetLoanApplicationDto loanApplicationDto, LoanLayoutType loanLayoutType, BigDecimal penaltyRate);

    @ValueMapping(target = "LOAN_PRODUCT_TYPE_REGULAR", source = "REGULAR")
    @ValueMapping(target = "LOAN_PRODUCT_TYPE_DELEGATED", source = "DELEGATED")
    @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "LOAN_PRODUCT_TYPE_UNSPECIFIED")
    public abstract LoanProductType mapLoanProductType(LoanLayoutType layoutType);

    @Mapping(target = "principalAmount", source = "whatifItem.loanAmount")
    @Mapping(target = "casesList", source = "whatifItem.repaymentOptions")
    public abstract LoanApplicationCustomizationPrincipal toLoanApplicationCustomizationPrincipal(GetWhatifDto.WhatifItem whatifItem,
                                                                                                  Integer settlementFullyGrantMonth,
                                                                                                  BigDecimal disburseFee);

    @AfterMapping
    public void fillDiscountAmounts(GetWhatifDto.WhatifItem whatifItem, Integer settlementFullyGrantMonth, BigDecimal disburseFee,
                                    @MappingTarget LoanApplicationCustomizationPrincipal.Builder builder) {
        IntStream.range(0, builder.getCasesList().size()).forEach(i -> {
            LoanApplicationCustomizationCase.Builder caseBuilder = builder.getCases(i).toBuilder();
            GetWhatifDto.WhatifRepaymentOptions option = whatifItem.getRepaymentOptions().get(i);
            BigDecimal feeAmount = whatifItem.getLoanAmount().multiply(disburseFee);
            if (!BigDecimalUtils.isZero(feeAmount)) {
                caseBuilder.setFeeAmount(protoMapperUtil.mapAmount(feeAmount));
            }
            if (option.getNumberOfRepayments() <= settlementFullyGrantMonth) {
                caseBuilder.setDiscountAmount(protoMapperUtil.mapAmount(option.getLoanInterestAmount()));
                caseBuilder.setOutstandingAmount(protoMathUtil.subtract(caseBuilder.getOutstandingAmount(), caseBuilder.getDiscountAmount()));
            }
            builder.setCases(i, caseBuilder.build());
        });

    }

    @Mapping(target = "loanApplicationReference", source = "request.loanApplicationId")
    @Mapping(target = "deviceId", expression = "java(org.springframework.util.Base64Utils.encodeToString(request.getContext().getApp().getDeviceId().toByteArray()))")
    public abstract SignLoanApplicationCommand mapSignLoanApplicationCommand(String requestId, LoanSignContractRequest request);

    @Mapping(target = "loanApplicationRef", source = "request.loanApplicationId")
    @Mapping(target = "deviceId", expression = "java(org.springframework.util.Base64Utils.encodeToString(request.getContext().getApp().getDeviceId().toByteArray()))")
    public abstract CreateContractDraftCommand toCreateContractDraftCommand(String requestId, LoanGetSignatureDataRequest request);

    public abstract GetHierarchicalConfigCommand mapGetHierarchicalConfigCommand(GetLoanApplicationDto loanApplicationDto);

    @Mapping(target = "accountId", source = "loanSummaryDto.loanAccountNumber", qualifiedByName = "mapAccountNumber")
    @Mapping(target = "amounts", expression = "java(mapLoanAmounts(loanSummaryDto))")
    @Mapping(target = "dates", expression = "java(mapLoanDates(loanSummaryDto, loanApplicationDto.getLoanApplicationDate().toLocalDate()))")
    @Mapping(target = "product", expression = "java(toLoanProduct(loanApplicationDto, layoutType, loanSummaryDto.getPenaltyRate()))")
    @Mapping(target = "downloadableContract", constant = "true") // todo will be mapped by a config.
    public abstract Loan mapLoan(GetLoanApplicationDto loanApplicationDto, LoanSummaryDto loanSummaryDto, LoanLayoutType layoutType);

    @Mapping(target = "nextInstallmentDate", source = "loanSummaryDto.nextRepaymentDate")
    @Mapping(target = "originationDate", source = "loanApplicationDate")
    @Mapping(target = "disbursalDate", source = "loanSummaryDto.disburseDate")
    public abstract LoanDates mapLoanDates(LoanSummaryDto loanSummaryDto, LocalDate loanApplicationDate);

    public abstract LoanAlert toLoanAlert(BannerAlert bannerAlert);

    public LoanAmounts mapLoanAmounts(LoanSummaryDto loanSummaryDto) {
        BigDecimal remainedPercentage = BigDecimalUtils.isZero(loanSummaryDto.getTotalAmount()) ? BigDecimal.ZERO :
                BigDecimalUtils.divide(loanSummaryDto.getTotalPaidAmount(), loanSummaryDto.getTotalAmount()).multiply(BigDecimal.valueOf(100));
        BigDecimal maturityAmount = loanSummaryDto.getTotalAmount().subtract(loanSummaryDto.getTotalPenaltyAmount());
        BigDecimal outstandingBalance = loanSummaryDto.getTotalAmount().subtract(loanSummaryDto.getTotalPaidAmount());
        return LoanAmounts.newBuilder()
                .setOutstandingBalance(protoMapperUtil.mapAmount(outstandingBalance))
                .setPrincipalAmount(protoMapperUtil.mapAmount(loanSummaryDto.getTotalPrincipalAmount()))
                .setMaturityAmount(protoMapperUtil.mapAmount(maturityAmount))
                .setRepaidAmount(protoMapperUtil.mapAmount(loanSummaryDto.getTotalPaidAmount()))
                .setRepaidPercentage(protoMapperUtil.mapPercent(remainedPercentage))
                .build();
    }

    public LoanApplicationCustomizationCase toLoanApplicationCustomizationCase(GetWhatifDto.WhatifRepaymentOptions repaymentOptions) {
        LoanApplicationCustomizationCase.Builder builder = LoanApplicationCustomizationCase.newBuilder()
                .setInstallmentAmount(protoMapperUtil.mapAmount(repaymentOptions.getRepaymentAmount()))
                .setInstallments(repaymentOptions.getNumberOfRepayments())
                .setOutstandingAmount(protoMapperUtil.mapAmount(repaymentOptions.getLoanAmountPlusInterest()))
                .addAllInstallmentRepayments(mapInstallmentRepayments(repaymentOptions));
        return builder.build();
    }

    public List<LoanApplicationCustomizationInstallmentRepayment> mapInstallmentRepayments(GetWhatifDto.WhatifRepaymentOptions repaymentOption) {
        String word = MessageUtil.getMessage(MessageKey.LOAN_WHATIF_PRODUCT_WORD);
        if (repaymentOption.hasLastRepaymentAmount()) {
            return List.of(LoanApplicationCustomizationInstallmentRepayment.newBuilder()
                            .setTitle(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_PRODUCT_REPAYMENT) + " " +
                                    stringMapperUtil.generateCardinalInterval(1, repaymentOption.getNumberOfRepayments() - 1, word))
                            .setAmount(new BAmount(repaymentOption.getRepaymentAmount().toString(), LocaleContextHolder.getLocale()).toProto()).build(),
                    LoanApplicationCustomizationInstallmentRepayment.newBuilder()
                            .setTitle(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_PRODUCT_LAST_REPAYMENT))
                            .setAmount(new BAmount(repaymentOption.getLastRepaymentAmount().toString(), LocaleContextHolder.getLocale()).toProto()).build());
        }
        return List.of(LoanApplicationCustomizationInstallmentRepayment.newBuilder()
                .setTitle(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_PRODUCT_REPAYMENT))
                .setAmount(new BAmount(repaymentOption.getRepaymentAmount().toString(), LocaleContextHolder.getLocale()).toProto()).build());
    }

}
