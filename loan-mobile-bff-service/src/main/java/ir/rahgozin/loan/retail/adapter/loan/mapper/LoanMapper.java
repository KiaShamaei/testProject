package ir.rahgozin.loan.retail.adapter.loan.mapper;

import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.retail.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.BannerAlert;
import ir.rahgozin.loan.retail.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.retail.model.enumuration.LoanLayoutType;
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
    @Mapping(target = "downloadableContract", source = "downloadableContract")
    public abstract Loan mapLoan(LoanSummaryDto loanSummaryDto, LoanLayoutType layoutType, String bucketPath, boolean downloadableContract);

    public LoanAmounts mapLoanAmounts(LoanSummaryDto loanSummaryDto) {
        BigDecimal remainedPercentage = BigDecimalUtils.isZero(loanSummaryDto.getTotalAmount()) ? BigDecimal.ZERO :
                BigDecimalUtils.divide(loanSummaryDto.getTotalPaidAmount(), loanSummaryDto.getTotalAmount()).multiply(BigDecimal.valueOf(100));
        BigDecimal maturityAmount = loanSummaryDto.getTotalAmount().subtract(loanSummaryDto.getTotalPenaltyAmount());
        BigDecimal outstandingBalance = loanSummaryDto.getTotalAmount().subtract(loanSummaryDto.getTotalPaidAmount());
        BigDecimal actualRepaymentAmount;
        if (BigDecimalUtils.isZero(loanSummaryDto.getTotalOverdueAmount())) {
            actualRepaymentAmount = loanSummaryDto.getCurrentUnpaidRepaymentAmount();
        } else if (!BigDecimalUtils.isZero(loanSummaryDto.getTotalOverdueAmount()) &&
                CurrentDateUtils.getCurrentLocalDate().isEqual(loanSummaryDto.getNextRepaymentDate())) {
            actualRepaymentAmount = loanSummaryDto.getTotalOverdueAmount().add(loanSummaryDto.getCurrentUnpaidRepaymentAmount());
        } else {
            actualRepaymentAmount = loanSummaryDto.getTotalOverdueAmount();
        }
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
