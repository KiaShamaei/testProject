package ir.rahgozin.loan.retail.adapter.loanapplication.mapper;

import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.retail.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.ProtoMathUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtil;
import ir.rahgozin.loan.retail.model.ProductHint;
import ir.rahgozin.loan.retail.model.dto.ActionButton;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.retail.model.enumuration.AlertLevelEnum;
import ir.rahgozin.loan.retail.model.enumuration.LoanLayoutType;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import solutions.saman.base.URI;
import solutions.saman.bluebank.*;
import solutions.saman.presentation.ActionButtonSize;
import solutions.saman.presentation.ActionButtonStyle;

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

    @Mapping(target = "principalAmount", source = "getLoanApplicationDto.loanPrincipalAmount")
    @Mapping(target = "id", source = "getLoanApplicationDto.loanApplicationReference")
    @Mapping(target = "product", expression = "java(toLoanProduct(getLoanApplicationDto, loanLayoutType, null,cardPath))")
    public abstract LoanApplication toLoanApplication(GetLoanApplicationDto getLoanApplicationDto, LoanLayoutType loanLayoutType, String cardPath);

    @Mapping(target = "accountId", source = "loanSummaryDto.loanAccountNumber", qualifiedByName = "mapAccountNumber")
    @Mapping(target = "amounts", expression = "java(mapLoanAmounts(loanSummaryDto))")
    @Mapping(target = "dates", expression = "java(mapLoanDates(loanSummaryDto, loanApplicationDto.getLoanApplicationDate().toLocalDate()))")
    @Mapping(target = "product", expression = "java(toLoanProduct(loanApplicationDto, layoutType, loanSummaryDto.getPenaltyRate(),cardPath))")
    @Mapping(target = "downloadableContract", source = "downloadableContract")
    public abstract Loan mapLoan(GetLoanApplicationDto loanApplicationDto, LoanSummaryDto loanSummaryDto, LoanLayoutType layoutType, String cardPath, boolean downloadableContract);


    @Named("toLoanProduct")
    @Mapping(target = "id", source = "loanApplicationDto.creditProductCode")
    @Mapping(target = "name", source = "loanApplicationDto.creditProductName")
    @Mapping(target = "type", source = "loanLayoutType")
    @Mapping(target = "image", expression = "java(imageAssetFactory.createImagePath(cardPath.concat(loanApplicationDto.getCreditProductCode()), loanApplicationDto.getCreditProductCode()))")
    @Mapping(target = "icon", expression = "java(imageAssetFactory.createImagePath(cardPath.concat(loanApplicationDto.getCreditProductCode()), loanApplicationDto.getCreditProductCode()))")
    public abstract LoanProduct toLoanProduct(GetLoanApplicationDto loanApplicationDto, LoanLayoutType loanLayoutType, BigDecimal penaltyRate, String cardPath);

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

    @SuppressWarnings({"UnusedDeclaration"})
    @Mapping(source = "button.title", target = "title")
    @Mapping(source = "button.disabled", target = "disabled")
    @Mapping(expression = "java(toActionButtonSize(button.getSize()))", target = "size")
    @Mapping(expression = "java(toActionButtonStyle(button.getStyle()))", target = "style")
    @Mapping(target = "actionUri", expression = "java(toURI(button.getAbsoluteAddress()))")
    public abstract solutions.saman.presentation.ActionButton toLoanActionButton(ActionButton button);

    @SuppressWarnings({"UnusedDeclaration"})
    public URI toURI(String absoluteAddress) {
        return URI.newBuilder().setAbsoluteString(absoluteAddress).build();
    }

    @SuppressWarnings({"UnusedDeclaration"})
    @ValueMapping(target = "ACTION_BUTTON_STYLE_TEXT", source = "TEXT")
    @ValueMapping(target = "ACTION_BUTTON_STYLE_PRIMARY", source = "PRIMARY")
    @ValueMapping(target = "ACTION_BUTTON_STYLE_SECONDARY", source = "SECONDARY")
    @ValueMapping(target = "ACTION_BUTTON_STYLE_TERTIARY", source = "TERTIARY")
    @ValueMapping(target = "ACTION_BUTTON_STYLE_DESTRUCTIVE", source = "DESTRUCTIVE")
    @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "ACTION_BUTTON_STYLE_UNSPECIFIED")
    public abstract ActionButtonStyle toActionButtonStyle(ActionButton.LoanActionButtonStyle loanActionButtonStyle);

    @SuppressWarnings({"UnusedDeclaration"})
    @ValueMapping(target = "ACTION_BUTTON_SIZE_UNSPECIFIED", source = MappingConstants.ANY_UNMAPPED)
    @ValueMapping(target = "ACTION_BUTTON_SIZE_SMALL", source = "SMALL")
    @ValueMapping(target = "ACTION_BUTTON_SIZE_MEDIUM", source = "MEDIUM")
    public abstract ActionButtonSize toActionButtonSize(ActionButton.LoanActionButtonSize loanActionButtonSize);

    @Named("mapLoanAlertLevel")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_UNSPECIFIED", source = "UNSPECIFIED")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_SUCCESS", source = "SUCCESS")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_INFO", source = "INFO")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_WARNING", source = "WARNING")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_DANGER", source = "DANGER")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_HIGH_EMPHASIS", source = "HIGH_EMPHASIS")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_TRIVIAL", source = "TRIVIAL")
    public abstract LoanAlertLevel mapLoanAlertLevel(AlertLevelEnum levelEnum);
}
