package ir.rahgozin.loan.retail.adapter.creditstate.mapper;

import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditStateScoreDto;
import ir.rahgozin.loan.retail.client.creditengine.model.LoanProductCreditStateDto;
import ir.rahgozin.loan.retail.model.enumuration.AlertLevelEnum;
import ir.rahgozin.loan.retail.model.enumuration.CreditEngineReason;
import ir.rahgozin.loan.retail.model.enumuration.HintTypeEnum;
import org.mapstruct.*;
import solutions.saman.bluebank.*;

import java.util.List;
import java.util.Objects;

import static solutions.saman.bluebank.LoanProductCreditStateBadgeStatus.*;

@Mapper(componentModel = "spring")
public interface ProductCreditStateMapper {
    @SuppressWarnings({"UnusedDeclaration"})
    default LoanProductCreditStateAchievement.Builder toLoanProductCreditStateAchievement(LoanProductCreditStateAchievement.Builder loanProductCreditStateAchievementBuilder,
                                                                                          CreditEngineResponseDto creditEngineResponseDto) {
        if (Objects.isNull(creditEngineResponseDto.getCheckList())) {
            return loanProductCreditStateAchievementBuilder;
        }
        List<LoanProductCreditStateStep> loanProductCreditStateStepList = toLoanConditionCreditStateList(creditEngineResponseDto.getCheckList());
        return loanProductCreditStateAchievementBuilder.addAllCreditStateSteps(loanProductCreditStateStepList);
    }

    @SuppressWarnings({"UnusedDeclaration"})
    @Mapping(source = "key", target = "title")
    @Mapping(source = "value", target = "subtitle")
    @Mapping(expression = "java(toCreditStateStep(loanProductCreditStateDto.getStatus()))", target = "status")
    List<LoanProductCreditStateStep> toLoanConditionCreditStateList(List<LoanProductCreditStateDto> loanProductCreditStateDtoList);

    @SuppressWarnings({"UnusedDeclaration"})
    @Mapping(source = "loanProductCreditStateDto.key", target = "title")
    @Mapping(source = "loanProductCreditStateDto.value", target = "subtitle")
    @Mapping(expression = "java(toCreditStateStep(loanProductCreditStateDto.getStatus()))", target = "status")
    LoanProductCreditStateStep toLoanConditionCreditState(LoanProductCreditStateDto loanProductCreditStateDto);

    @SuppressWarnings({"UnusedDeclaration"})
    @ValueMapping(target = "CREDIT_STATE_STEP_STATUS_PENDING", source = "PENDING")
    @ValueMapping(target = "CREDIT_STATE_STEP_STATUS_IN_PROGRESS", source = "INPROGRESS")
    @ValueMapping(target = "CREDIT_STATE_STEP_STATUS_FAILED", source = "FAILED")
    @ValueMapping(target = "CREDIT_STATE_STEP_STATUS_PASSED", source = "PASSED")
    @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "CREDIT_STATE_STEP_STATUS_UNSPECIFIED")
    CreditStateStepStatus toCreditStateStep(LoanProductCreditStateDto.Status status);

    @Named("mapLoanAlertLevel")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_UNSPECIFIED", source = "UNSPECIFIED")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_SUCCESS", source = "SUCCESS")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_INFO", source = "INFO")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_WARNING", source = "WARNING")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_DANGER", source = "DANGER")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_HIGH_EMPHASIS", source = "HIGH_EMPHASIS")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_TRIVIAL", source = "TRIVIAL")
    LoanAlertLevel mapLoanAlertLevel(AlertLevelEnum levelEnum);

    default HintTypeEnum mapToHintType(String reason) {
        switch (reason) {
            case "step_pass":
            case "pending_whitelist":
                return HintTypeEnum.CREDIT_STATE_COMPLETED;
            case "2_step_passed_current_step_pass":
            case "1_step_passed_current_step_pass":
            case "0_step_passed_current_step_pass":
                return HintTypeEnum.CREDIT_STATE_CURRENT_STATE_PASS;
            case "2_step_passed_current_step_not_pass":
            case "1_step_passed_current_step_not_pass":
            case "0_step_passed_current_step_not_pass":
                return HintTypeEnum.CREDIT_STATE_CURRENT_STATE_NOT_PASS;
        }
        throw new IllegalStateException("wrong reason.");
    }

    @Named("mapLoanProductCreditStateBadgeStatus")
    default LoanProductCreditStateBadgeStatus mapLoanProductCreditStateBadgeStatus(CreditStateScoreDto state, boolean isWhiteList) {
        CreditEngineReason creditEngineReason = CreditEngineReason.of(state.getReason());
        return switch (state.getStatus()) {
            case INPROGRESS, WAITING:
                yield LOAN_PRODUCT_CREDIT_STATE_BADGE_STATUS_INACTIVE;
            case BLOCK:
                if (creditEngineReason.equals(CreditEngineReason.BAD_USER) || creditEngineReason.equals(CreditEngineReason.BLACK_LIST)) {
                    yield LOAN_PRODUCT_CREDIT_STATE_BADGE_STATUS_UNSPECIFIED;
                } else {
                    yield LOAN_PRODUCT_CREDIT_STATE_BADGE_STATUS_INACTIVE;
                }
            case COMPLETED:
                if (creditEngineReason.equals(CreditEngineReason.PENDING_WHITELIST) && !isWhiteList) {
                    yield LOAN_PRODUCT_CREDIT_STATE_BADGE_STATUS_IN_PROGRESS;
                } else {
                    yield LOAN_PRODUCT_CREDIT_STATE_BADGE_STATUS_COMPLETED;
                }
        };
    }
}
