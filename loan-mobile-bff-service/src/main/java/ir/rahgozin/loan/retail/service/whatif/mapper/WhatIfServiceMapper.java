package ir.rahgozin.loan.retail.service.whatif.mapper;

import ir.rahgozin.loan.retail.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtil;
import ir.rahgozin.loan.retail.model.ProductHint;
import ir.rahgozin.loan.retail.model.dto.GetWhatifDto;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.BannerColorEnum;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.service.whatif.model.WhatIfResult;
import ir.rahgozin.loanschedule.enumerations.LoanScheduleTypeEnum;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ValueMapping;
import org.springframework.beans.factory.annotation.Autowired;
import solutions.saman.bluebank.*;

import java.util.List;

@Mapper(config = MapstructConfig.class)
public abstract class WhatIfServiceMapper {

    @Autowired
    protected ImageAssetFactory imageAssetFactory;
    @Autowired
    protected GlobalAppInfo globalAppInfo;
    @Autowired
    protected ProtoMapperUtil protoMapperUtil;
    @Autowired
    protected StringMapperUtil stringMapperUtil;

    @ValueMapping(target = "SINGLE_REPAYMENT", source = "SINGLE")
    @ValueMapping(target = "MULTI_REPAYMENT", source = "MULTIPLE_EQUAL")
    @ValueMapping(target = "COMPOUND_MULTI_REPAYMENT", source = "COMPOUND_INTEREST_MULTI")
    @ValueMapping(target = "CUSTOM", source = "CUSTOM")
    @ValueMapping(target = MappingConstants.THROW_EXCEPTION, source = MappingConstants.ANY_UNMAPPED)
    public abstract LoanScheduleTypeEnum toLoanScheduleTypeEnumGrayListProduct(ProductStatusDto.InstallmentType installmentType);

    @Mapping(target = "id", source = "productStatusDto.code", qualifiedByName = "mapId")
    @Mapping(target = "maximumAmount", source = "productStatusDto.maxAmount")
    @Mapping(target = "maximumInstallments", source = "productStatusDto.maxInstallmentCount")
    @Mapping(target = "image", expression = "java(imageAssetFactory.createImagePath(globalAppInfo.getProductCardBaseImagePath().concat(BannerColorEnum.BLUE.getBannerColor()), BannerColorEnum.BLUE.getBannerColor()))")
    @Mapping(target = "icon", expression = "java(imageAssetFactory.createImagePath(globalAppInfo.getProductCardBaseImagePath().concat(BannerColorEnum.BLUE.getBannerColor()), BannerColorEnum.BLUE.getBannerColor()))")
    public abstract LoanProduct toLoanProduct(ProductStatusDto productStatusDto, BannerColorEnum bannerColorEnum);

    public abstract GetWhatifDto toGetWhatifDto(WhatIfResult whatIfResult);

    @Mapping(target = "principalAmount", source = "whatifItem.loanAmount")
    @Mapping(target = "casesList", source = "whatifItem.repaymentOptions")
    public abstract LoanApplicationCustomizationPrincipal toLoanApplicationCustomizationPrincipal(GetWhatifDto.WhatifItem whatifItem, Integer settlementFullyGrantMonth);

    public LoanApplicationCustomizationCase toLoanApplicationCustomizationCase(GetWhatifDto.WhatifRepaymentOptions repaymentOptions) {
        LoanApplicationCustomizationCase.Builder builder = LoanApplicationCustomizationCase.newBuilder()
                .setInstallmentAmount(protoMapperUtil.mapAmount(repaymentOptions.getRepaymentAmount()))
                .setLoanTerm(repaymentOptions.getNumberOfRepayments())
                .setTotalRepaymentAmount(protoMapperUtil.mapAmount(repaymentOptions.getLoanAmountPlusInterest().add(repaymentOptions.getDisburseFeeAmount())))
                .setInterestAmount(protoMapperUtil.mapAmount(repaymentOptions.getLoanInterestAmount()))
                .addAllInstallmentRepayments(mapInstallmentRepayments(repaymentOptions));
        //when we have single repayment, we shouldn't set outstanding amount
        if (repaymentOptions.getNumberOfRepayments() > 1) {
            builder.setOutstandingAmount(protoMapperUtil.mapAmount(repaymentOptions.getLoanAmountPlusInterest()));
        }
        return builder.build();
    }

    public List<LoanApplicationCustomizationInstallmentRepayment> mapInstallmentRepayments(GetWhatifDto.WhatifRepaymentOptions repaymentOption) {
        if (repaymentOption.getNumberOfRepayments() > 1) {
            return List.of(LoanApplicationCustomizationInstallmentRepayment.newBuilder()
                    .setTitle(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_PRODUCT_MULTIPLE_REPAYMENT))
                    .setAmount(protoMapperUtil.mapAmount(repaymentOption.getRepaymentAmount())).build());
        }
        //when we have one repayment we should set repayment message for single repayment
        return List.of(LoanApplicationCustomizationInstallmentRepayment.newBuilder()
                .setTitle(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_PRODUCT_SINGLE_REPAYMENT))
                .setAmount(protoMapperUtil.mapAmount(repaymentOption.getRepaymentAmount())).build());
    }


    public abstract LoanApplicationStepCustomizeProductHint toLoanApplicationStepCustomizeProductHint(ProductHint productHint);
}
