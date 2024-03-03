package ir.rahgozin.loan.mobilebff.adapter.loan.mapper;

import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.loaninterface.config.model.enumuration.LoanLayoutType;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.mobilebff.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.mobilebff.model.BannerAlert;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping.ProtoMapperUtil;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import solutions.saman.bluebank.*;

import java.math.BigDecimal;

@Mapper(config = MapstructConfig.class)
public abstract class LoanMapper {

    @Autowired
    protected ProtoMapperUtil protoMapperUtil;
    @Autowired
    protected ImageAssetFactory imageAssetFactory;

    @Mapping(target = "accountId", source = "loanSummaryDto.loanAccountNumber", qualifiedByName = "mapAccountNumber")
    @Mapping(target = "amounts", expression = "java(mapLoanAmounts(loanSummaryDto))")
    @Mapping(target = "dates", expression = "java(mapLoanDates(loanSummaryDto))")
    @Mapping(target = "product", expression = "java(toLoanProduct(loanSummaryDto, layoutType, loanSummaryDto.getPenaltyRate(),bucketPath))")
    @Mapping(target = "downloadableContract", constant = "true") // todo will be mapped by a config.
    public abstract Loan mapLoan(LoanSummaryDto loanSummaryDto, LoanLayoutType layoutType, String bucketPath);

    public LoanAmounts mapLoanAmounts(LoanSummaryDto loanSummaryDto) {
        BigDecimal remainedPercentage = BigDecimalUtils.isZero(loanSummaryDto.getTotalAmount()) ? BigDecimal.ZERO :
                BigDecimalUtils.divide(loanSummaryDto.getTotalPaidAmount(), loanSummaryDto.getTotalAmount()).multiply(BigDecimal.valueOf(100));
        BigDecimal maturityAmount = loanSummaryDto.getTotalAmount().subtract(loanSummaryDto.getTotalPenaltyAmount());
        BigDecimal outstandingBalance = loanSummaryDto.getTotalAmount().subtract(loanSummaryDto.getTotalPaidAmount());
        BigDecimal actualRepaymentAmount = loanSummaryDto.getTotalOverdueAmount().add(loanSummaryDto.getCurrentUnpaidRepaymentAmount());
        return LoanAmounts.newBuilder()
                .setOutstandingBalance(protoMapperUtil.mapAmount(outstandingBalance))
                .setPrincipalAmount(protoMapperUtil.mapAmount(loanSummaryDto.getTotalPrincipalAmount()))
                .setMaturityAmount(protoMapperUtil.mapAmount(maturityAmount))
                .setRepaidAmount(protoMapperUtil.mapAmount(loanSummaryDto.getTotalPaidAmount()))
                .setRepaidPercentage(protoMapperUtil.mapPercent(remainedPercentage))
                .setActualRepaymentAmount(protoMapperUtil.mapAmount(actualRepaymentAmount))
                .build();
    }

    @Mapping(target = "nextInstallmentDate", source = "loanSummaryDto.nextRepaymentDate")
    @Mapping(target = "disbursalDate", source = "loanSummaryDto.disburseDate")
    public abstract LoanDates mapLoanDates(LoanSummaryDto loanSummaryDto);

    @Named("toLoanProduct")
    @Mapping(target = "id", source = "loanSummaryDto.creditProductCode")
    @Mapping(target = "name", source = "loanSummaryDto.creditProductName")
    @Mapping(target = "type", source = "loanLayoutType")
    @Mapping(target = "penaltyRate", source = "penaltyRate")
    @Mapping(target = "image", expression = "java(imageAssetFactory.createImagePath(bucketPath.concat(loanSummaryDto.getCreditProductCode()), loanSummaryDto.getCreditProductCode()))")
    @Mapping(target = "icon", expression = "java(imageAssetFactory.createImagePath(bucketPath.concat(loanSummaryDto.getCreditProductCode()), loanSummaryDto.getCreditProductCode()))")
    public abstract LoanProduct toLoanProduct(LoanSummaryDto loanSummaryDto, LoanLayoutType loanLayoutType, BigDecimal penaltyRate, String bucketPath);

    @ValueMapping(target = "LOAN_PRODUCT_TYPE_REGULAR", source = "REGULAR")
    @ValueMapping(target = "LOAN_PRODUCT_TYPE_DELEGATED", source = "DELEGATED")
    @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "LOAN_PRODUCT_TYPE_UNSPECIFIED")
    public abstract LoanProductType mapLoanProductType(LoanLayoutType layoutType);

    public abstract LoanAlert toLoanAlert(BannerAlert bannerAlert);
}
