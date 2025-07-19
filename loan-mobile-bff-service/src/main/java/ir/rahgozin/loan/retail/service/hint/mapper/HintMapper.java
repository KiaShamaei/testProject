package ir.rahgozin.loan.retail.service.hint.mapper;

import com.blubank.commons.types.types.BDecimalValue;
import com.blubank.commons.types.util.NumberUtil;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditStateScoreDto;
import ir.rahgozin.loan.retail.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.*;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.service.condition.dto.CustomerProductDetailDTO;
import ir.rahgozin.loan.retail.service.hint.dto.HintDto;
import ir.rahgozin.loan.retail.service.hint.dto.HintProductFilterDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.MappingConstants;
import org.mapstruct.ValueMapping;
import org.springframework.context.i18n.LocaleContextHolder;
import solutions.saman.bluebank.LoanAlertLevel;
import solutions.saman.bluebank.LoanHint;
import solutions.saman.presentation.TextAlignment;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

@Mapper(config = MapstructConfig.class)
public interface HintMapper {
    List<Hint.Page> toHintPages(List<HintPage> hintPages);

    Hint.Page toHintPage(HintPage hintPage);

    @Mapping(target = "productCode", source = "productCode")
    @Mapping(target = "isWhiteList", source = "whiteList")
    @Mapping(target = "isGrayList", source = "grayList")
    HintProductFilterDto toHintProductFilterDto(CustomerProductDetailDTO customerProductDetailDTO);

    @Mapping(target = "message", source = "message")
    @Mapping(target = "level", source = "level", qualifiedByName = "mapLoanAlertLevel")
    @Mapping(target = "positionNumber", source = "positionNumber")
    @Mapping(target = "hasIcon", source = "hasIcon")
    @Mapping(target = "messageAlignment", source = "messageAlignment", qualifiedByName = "mapTextAlignment")
    @Mapping(target = "id", source = "key")
    LoanHint mapLoanHint(HintDto hint);

    @Named("mapLoanAlertLevel")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_UNSPECIFIED", source = "UNSPECIFIED")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_SUCCESS", source = "SUCCESS")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_INFO", source = "INFO")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_WARNING", source = "WARNING")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_DANGER", source = "DANGER")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_HIGH_EMPHASIS", source = "HIGH_EMPHASIS")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_TRIVIAL", source = "TRIVIAL")
    LoanAlertLevel mapLoanAlertLevel(AlertLevelEnum levelEnum);

    @Named("mapTextAlignment")
    @ValueMapping(target = "TEXT_ALIGNMENT_UNSPECIFIED", source = "UNSPECIFIED")
    @ValueMapping(target = "TEXT_ALIGNMENT_CENTER", source = "CENTER")
    @ValueMapping(target = "TEXT_ALIGNMENT_LEADING", source = "LEADING")
    @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "TEXT_ALIGNMENT_UNSPECIFIED")
    TextAlignment mapTextAlignment(Hint.MessageAlignment alignment);

    List<LoanHint> mapLoanHintList(List<HintDto> hints);

    default HintDto mapToHintDtoAndSetPlaceHolders(Hint hint, Optional<ProductStatusDto> productStatusDto, Optional<CreditEngineResponseDto> creditState,
                                                   List<HintPlaceHoldersEnum> hintPlaceHolders) {
        List<String> placeHolderValues = new LinkedList<>();
        hintPlaceHolders.forEach(placeHolder -> {
            switch (placeHolder) {
                case PRODUCT_NAME ->
                        productStatusDto.ifPresent(statusDto -> placeHolderValues.add(statusDto.getName()));
                case PRODUCT_MAX_AMOUNT ->
                        productStatusDto.ifPresent(statusDto -> placeHolderValues.add(NumberUtil.convertNumberToText(statusDto.getMaxAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE))));
                case PRODUCT_MAX_INSTALLMENT ->
                        productStatusDto.ifPresent(statusDto -> placeHolderValues.add(new BDecimalValue(statusDto.getMaxInstallmentCount().toString(), LocaleContextHolder.getLocale()).getLocalizedDescription()));
                case CREDIT_STATE_CURRENT_STEP_AMOUNT ->
                        creditState.ifPresent(state -> placeHolderValues.add(NumberUtil.convertNumberToText(state.getCurrentStepAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE))));
                default -> throw new IllegalArgumentException("Unexpected enum constant: " + placeHolder);
            }
        });

        HintDto hintDto = mapToHintDto(hint);
        hintDto.setMessage(hint.getMessage(), placeHolderValues);
        return hintDto;
    }

    @Mapping(source = "messageAlignment", target = "messageAlignment")
    @Mapping(source = "alertLevel", target = "level")
    @Mapping(target = "message", ignore = true)
    @Mapping(source = "key", target = "key")
    HintDto mapToHintDto(Hint hint);

    @Mapping(target = "message", source = "message")
    @Mapping(target = "positionNumber", source = "positionNumber")
    @Mapping(target = "hasIcon", source = "hasIcon")
    @Mapping(target = "id", source = "key")
    @Mapping(target = "messageAlignment", source = "messageAlignment", qualifiedByName = "mapTextAlignment")
    @Mapping(target = "level", source = "alertLevel", qualifiedByName = "mapLoanAlertLevel")
    LoanHint mapLoanHint(Hint hint);

    default HintKey mapToHintType(CreditStateScoreDto reason) {
        CreditEngineReason creditEngineReason = CreditEngineReason.of(reason.getReason());
        return switch (creditEngineReason) {
            case BAD_USER:
                yield HintKey.BLOCK_BAD_USER;
            case IN_PROGRESS_LOAN:
                yield HintKey.BLOCK_IN_PROGRESS_LOAN;
            case WHITELIST_LOAN:
                yield HintKey.BLOCK_WHITE_LIST_LOAN;
            case OPEN_LOAN:
                yield HintKey.BLOCK_OPEN_LOAN;
            case BLACK_LIST:
                yield HintKey.BLOCK_BLACK_LIST;
            case PENDING_WHITELIST:
                if (reason.getStatus().equals(CreditEngineResponseDto.CreditStateScoreStatus.WAITING)) {
                    yield HintKey.WAITING_PENDING_WHITE_LIST;
                } else if (reason.getStatus().equals(CreditEngineResponseDto.CreditStateScoreStatus.COMPLETED)) {
                    yield HintKey.COMPLETED_PENDING_WHITE_LIST;
                } else {
                    throw new IllegalStateException("wrong reason.");
                }
            case VIP:
                yield HintKey.COMPLETED_VIP;
            case SETTLEMENT_LOAN_BY_GOOD_CUSTOMER:
                yield HintKey.COMPLETED_SETTLEMENT_LOAN_BY_GOOD_CUSTOMER;
            case STEP_PASS:
                yield HintKey.COMPLETED_STEP_PASS;
            case TWO_STEP_PASSED_CURRENT_STEP_PASS:
                yield HintKey.IN_PROGRESS_2_STEP_PASSED_CURRENT_STEP_PASS;
            case TWO_STEP_PASSED_CURRENT_STEP_NOT_PASS:
                yield HintKey.IN_PROGRESS_2_STEP_PASSED_CURRENT_STEP_NOT_PASS;
            case ONE_STEP_PASSED_CURRENT_STEP_PASS:
                yield HintKey.IN_PROGRESS_1_STEP_PASSED_CURRENT_STEP_PASS;
            case ONE_STEP_PASSED_CURRENT_STEP_NOT_PASS:
                yield HintKey.IN_PROGRESS_1_STEP_PASSED_CURRENT_STEP_NOT_PASS;
            case ZERO_STEP_PASSED_CURRENT_STEP_NOT_PASS:
                yield HintKey.IN_PROGRESS_0_STEP_PASSED_CURRENT_STEP_PASS;
            case ZERO_STEP_PASSED_CURRENT_STEP_PASS:
                yield HintKey.IN_PROGRESS_0_STEP_PASSED_CURRENT_STEP_NOT_PASS;
        };
    }
}
