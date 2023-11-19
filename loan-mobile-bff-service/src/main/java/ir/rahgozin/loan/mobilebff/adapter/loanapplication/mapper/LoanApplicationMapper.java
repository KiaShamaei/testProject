package ir.rahgozin.loan.mobilebff.adapter.loanapplication.mapper;

import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.loaninterface.config.model.enumuration.LoanLayoutType;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.mobilebff.config.MapstructConfig;
import ir.rahgozin.loan.mobilebff.model.ProductHint;
import ir.rahgozin.loan.mobilebff.utils.ImageAssetFactory;
import ir.rahgozin.loan.mobilebff.utils.ProtoMathUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.StringMapperUtil;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import solutions.saman.bluebank.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Mapper(config = MapstructConfig.class)
public abstract class LoanApplicationMapper {
    @Autowired
    protected ProtoMapperUtil protoMapperUtil;
    @Autowired
    ProtoMathUtil protoMathUtil;
    @Autowired
    protected ImageAssetFactory imageAssetFactory;
    @Autowired
    protected StringMapperUtil stringMapperUtil;

    @Mapping(target = "id", source = "getLoanApplicationDto.loanApplicationReference")
    @Mapping(target = "product", expression = "java(toLoanProduct(getLoanApplicationDto, loanLayoutType, null,cardPath))")
    public abstract LoanApplication toLoanApplication(GetLoanApplicationDto getLoanApplicationDto, LoanLayoutType loanLayoutType, String cardPath);

    @Mapping(target = "accountId", source = "loanSummaryDto.loanAccountNumber", qualifiedByName = "mapAccountNumber")
    @Mapping(target = "amounts", expression = "java(mapLoanAmounts(loanSummaryDto))")
    @Mapping(target = "dates", expression = "java(mapLoanDates(loanSummaryDto, loanApplicationDto.getLoanApplicationDate().toLocalDate()))")
    @Mapping(target = "product", expression = "java(toLoanProduct(loanApplicationDto, layoutType, loanSummaryDto.getPenaltyRate(),cardPath))")
    @Mapping(target = "downloadableContract", constant = "true")
    // todo will be mapped by a config.
    public abstract Loan mapLoan(GetLoanApplicationDto loanApplicationDto, LoanSummaryDto loanSummaryDto, LoanLayoutType layoutType, String cardPath);


    @Named("toLoanProduct")
    @Mapping(target = "id", source = "loanApplicationDto.creditProductCode", qualifiedByName = "mapId")
    @Mapping(target = "name", source = "loanApplicationDto.creditProductName")
    @Mapping(target = "type", source = "loanLayoutType")
    @Mapping(target = "image", expression = "java(imageAssetFactory.generateLoanProductImage(cardPath, loanApplicationDto.getCreditProductCode()))")
    @Mapping(target = "icon", expression = "java(imageAssetFactory.generateLoanProductImage(cardPath, loanApplicationDto.getCreditProductCode()))")
    public abstract LoanProduct toLoanProduct(GetLoanApplicationDto loanApplicationDto, LoanLayoutType loanLayoutType, BigDecimal penaltyRate,
                                              String cardPath);

    @ValueMapping(target = "LOAN_PRODUCT_TYPE_REGULAR", source = "REGULAR")
    @ValueMapping(target = "LOAN_PRODUCT_TYPE_DELEGATED", source = "DELEGATED")
    @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "LOAN_PRODUCT_TYPE_UNSPECIFIED")
    public abstract LoanProductType mapLoanProductType(LoanLayoutType layoutType);

    @Mapping(target = "nextInstallmentDate", source = "loanSummaryDto.nextRepaymentDate")
    @Mapping(target = "originationDate", source = "loanApplicationDate")
    @Mapping(target = "disbursalDate", source = "loanSummaryDto.disburseDate")
    public abstract LoanDates mapLoanDates(LoanSummaryDto loanSummaryDto, LocalDate loanApplicationDate);

    public abstract LoanApplicationStepCustomizeProductHint toLoanApplicationStepCustomizeProductHint(ProductHint productHint);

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

}
