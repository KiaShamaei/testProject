package ir.rahgozin.loan.retail.service.facade.mapper;

import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.retail.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.retail.model.BannerAlert;
import ir.rahgozin.loan.retail.model.ProductHint;
import ir.rahgozin.loan.retail.model.command.CreateContractDraftCommand;
import ir.rahgozin.loan.retail.model.command.CreateLoanApplicationCommand;
import ir.rahgozin.loan.retail.model.command.GetHierarchicalConfigCommand;
import ir.rahgozin.loan.retail.model.command.SignLoanApplicationCommand;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.GetWhatifDto;
import ir.rahgozin.loan.retail.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.BannerColorEnum;
import ir.rahgozin.loan.retail.model.enumuration.LoanLayoutType;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.ProtoMathUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtil;
import ir.rahgozin.loan.retail.service.whatif.model.WhatIfResult;
import ir.rahgozin.loanschedule.enumerations.LoanScheduleTypeEnum;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import solutions.saman.bluebank.*;
import solutions.saman.bluebank.services.LoanGetSignatureDataRequest;
import solutions.saman.bluebank.services.LoanRegisterApplicationRequest;
import solutions.saman.bluebank.services.LoanSignContractRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


@Mapper(config = MapstructConfig.class)
public abstract class SelfFacadeServiceMapper {

    @Autowired
    protected ProtoMapperUtil protoMapperUtil;
    @Autowired
    ProtoMathUtil protoMathUtil;
    @Autowired
    protected ImageAssetFactory imageAssetFactory;
    @Autowired
    protected GlobalAppInfo globalAppInfo;
    @Autowired
    protected StringMapperUtil stringMapperUtil;

    @Mapping(target = "id", source = "getLoanApplicationDto.loanApplicationReference")
    @Mapping(target = "product", expression = "java(toLoanProduct(getLoanApplicationDto, loanLayoutType, null))")
    public abstract LoanApplication toLoanApplication(GetLoanApplicationDto getLoanApplicationDto, LoanLayoutType loanLayoutType);

    @Mapping(target = "creditProductCode", source = "request.loanProductId", qualifiedByName = "extractId")
    @Mapping(target = "loanAmount", source = "request.loanCustomization.principalAmount")
    @Mapping(target = "numberOfRepayments", source = "request.loanCustomization.installments")
    public abstract CreateLoanApplicationCommand toCreateLoanApplicationCommand(String cif, LoanRegisterApplicationRequest request);

    @Mapping(target = "id", source = "productStatusDto.code", qualifiedByName = "mapId")
    @Mapping(target = "maximumAmount", source = "productStatusDto.maxAmount")
    @Mapping(target = "maximumInstallments", source = "productStatusDto.maxInstallmentCount")
    @Mapping(target = "image", expression = "java(imageAssetFactory.createImagePath(globalAppInfo.getProductCardBaseImagePath().concat(BannerColorEnum.BLUE.getBannerColor()), BannerColorEnum.BLUE.getBannerColor()))")
    public abstract LoanProduct toLoanProduct(ProductStatusDto productStatusDto, BannerColorEnum bannerColorEnum);

    @Mapping(target = "name", source = "title")
    @Mapping(target = "maximumAmount", source = "maximumAmount")
    @Mapping(target = "interestRate", source = "interestRate")
    @Mapping(target = "maximumInstallments", source = "maximumInstallments")
    @Mapping(target = "image", expression = "java(imageAssetFactory.createImagePath(globalAppInfo.getProductCardBaseImagePath().concat(BannerColorEnum.RED.getBannerColor()), BannerColorEnum.RED.getBannerColor()))")
    public abstract LoanProduct toLoanProduct(String title, BigDecimal interestRate, BigDecimal maximumAmount, Integer maximumInstallments);

    @Named("toLoanProduct")
    @Mapping(target = "id", source = "loanApplicationDto.creditProductCode", qualifiedByName = "mapId")
    @Mapping(target = "name", source = "loanApplicationDto.creditProductName")
    @Mapping(target = "type", source = "loanLayoutType")
    @Mapping(target = "image", expression = "java(imageAssetFactory.createImagePath(globalAppInfo.getProductCardBaseImagePath().concat(BannerColorEnum.BLUE.getBannerColor()), BannerColorEnum.BLUE.getBannerColor()))")
    @Mapping(target = "icon", expression = "java(imageAssetFactory.createImagePath(globalAppInfo.getWhiteListProductImagePath().concat(loanApplicationDto.getCreditProductCode()), loanApplicationDto.getCreditProductCode()))")
    public abstract LoanProduct toLoanProduct(GetLoanApplicationDto loanApplicationDto, LoanLayoutType loanLayoutType, BigDecimal penaltyRate);

    @ValueMapping(target = "LOAN_PRODUCT_TYPE_REGULAR", source = "REGULAR")
    @ValueMapping(target = "LOAN_PRODUCT_TYPE_DELEGATED", source = "DELEGATED")
    @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "LOAN_PRODUCT_TYPE_UNSPECIFIED")
    public abstract LoanProductType mapLoanProductType(LoanLayoutType layoutType);

    @Mapping(target = "principalAmount", source = "whatifItem.loanAmount")
    @Mapping(target = "casesList", source = "whatifItem.repaymentOptions")
    public abstract LoanApplicationCustomizationPrincipal toLoanApplicationCustomizationPrincipal(GetWhatifDto.WhatifItem whatifItem,
                                                                                                  Integer settlementFullyGrantMonth);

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
    @Mapping(target = "downloadableContract", source = "downloadableContract")
    public abstract Loan mapLoan(GetLoanApplicationDto loanApplicationDto, LoanSummaryDto loanSummaryDto, LoanLayoutType layoutType, boolean downloadableContract);

    @Mapping(target = "nextInstallmentDate", source = "loanSummaryDto.nextRepaymentDate")
    @Mapping(target = "originationDate", source = "loanApplicationDate")
    @Mapping(target = "disbursalDate", source = "loanSummaryDto.disburseDate")
    public abstract LoanDates mapLoanDates(LoanSummaryDto loanSummaryDto, LocalDate loanApplicationDate);

    @ValueMapping(target = "SINGLE_REPAYMENT", source = "SINGLE")
    @ValueMapping(target = "MULTI_REPAYMENT", source = "MULTIPLE_EQUAL")
    @ValueMapping(target = "COMPOUND_MULTI_REPAYMENT", source = "COMPOUND_INTEREST_MULTI")
    @ValueMapping(target = "CUSTOM", source = "CUSTOM")
    @ValueMapping(target = MappingConstants.THROW_EXCEPTION, source = MappingConstants.ANY_UNMAPPED)
    public abstract LoanScheduleTypeEnum toLoanScheduleTypeEnumGrayListProduct(ProductStatusDto.InstallmentType installmentType);

    public abstract LoanAlert toLoanAlert(BannerAlert bannerAlert);

    public abstract LoanApplicationStepCustomizeProductHint toLoanApplicationStepCustomizeProductHint(ProductHint productHint);

    public abstract GetWhatifDto toGetWhatifDto(WhatIfResult whatIfResult);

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
                .setLoanTerm(repaymentOptions.getNumberOfRepayments())
                .setOutstandingAmount(protoMapperUtil.mapAmount(repaymentOptions.getLoanAmountPlusInterest()))
                .addAllInstallmentRepayments(mapInstallmentRepayments(repaymentOptions));
        return builder.build();
    }

    public List<LoanApplicationCustomizationInstallmentRepayment> mapInstallmentRepayments(GetWhatifDto.WhatifRepaymentOptions repaymentOption) {
        String word = MessageUtil.getMessage(MessageKey.LOAN_WHATIF_PRODUCT_WORD);
        if (repaymentOption.hasLastRepaymentAmount()) {
            return List.of(LoanApplicationCustomizationInstallmentRepayment.newBuilder()
                            .setTitle(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_PRODUCT_MULTIPLE_REPAYMENT) + " " +
                                    stringMapperUtil.generateCardinalInterval(1, repaymentOption.getNumberOfRepayments() - 1, word))
                            .setAmount(protoMapperUtil.mapAmount(repaymentOption.getRepaymentAmount())).build(),
                    LoanApplicationCustomizationInstallmentRepayment.newBuilder()
                            .setTitle(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_PRODUCT_LAST_REPAYMENT))
                            .setAmount(protoMapperUtil.mapAmount(repaymentOption.getLastRepaymentAmount())).build());
        }
        return List.of(LoanApplicationCustomizationInstallmentRepayment.newBuilder()
                .setTitle(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_PRODUCT_MULTIPLE_REPAYMENT))
                .setAmount(protoMapperUtil.mapAmount(repaymentOption.getRepaymentAmount())).build());
    }

}
