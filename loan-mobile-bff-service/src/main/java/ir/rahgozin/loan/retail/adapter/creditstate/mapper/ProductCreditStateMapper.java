package ir.rahgozin.loan.retail.adapter.creditstate.mapper;

import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.client.creditengine.model.LoanProductCreditStateDto;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.model.enumuration.AlertLevelEnum;
import ir.rahgozin.loan.retail.model.enumuration.HintTypeEnum;
import org.mapstruct.*;
import solutions.saman.bluebank.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductCreditStateMapper {
    @SuppressWarnings({"UnusedDeclaration"})
    default LoanProductCreditStateAchievement.Builder toLoanProductCreditStateAchievement(LoanProductCreditStateAchievement.Builder loanProductCreditStateAchievementBuilder,
                                                                                          CreditEngineResponseDto creditEngineResponseDto) {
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

    @Mapping(target = "message", source = "message")
    @Mapping(target = "level", source = "alertLevel", qualifiedByName = "mapLoanAlertLevel")
    LoanHint mapLoanHint(Hint productHint);


    @Named("mapLoanAlertLevel")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_UNSPECIFIED", source = "UNSPECIFIED")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_SUCCESS", source = "SUCCESS")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_INFO", source = "INFO")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_WARNING", source = "WARNING")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_DANGER", source = "DANGER")
    @ValueMapping(target = MappingConstants.THROW_EXCEPTION, source = MappingConstants.ANY_UNMAPPED) //Todo map new types when protobuf upgraded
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
}
