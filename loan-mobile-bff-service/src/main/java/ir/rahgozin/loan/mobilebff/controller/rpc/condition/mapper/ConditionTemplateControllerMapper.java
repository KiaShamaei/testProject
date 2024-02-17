package ir.rahgozin.loan.mobilebff.controller.rpc.condition.mapper;

import ir.rahgozin.loan.mobilebff.service.condition.dto.GetConditionTemplateCommand;
import org.mapstruct.Mapper;
import solutions.saman.bluebank.services.LoanGetConditionTemplateRequest;

@Mapper(componentModel = "spring")
public abstract class ConditionTemplateControllerMapper {
    public GetConditionTemplateCommand toGetConditionTemplateCommand(String requestId, LoanGetConditionTemplateRequest loanGetConditionTemplateRequest) {
        String productCode = loanGetConditionTemplateRequest.getLoanConditionTemplateQuery().getProductId();
        return GetConditionTemplateCommand.builder()
            .productCode(productCode.contains("/") ?
                productCode.split("/")[1] :
                productCode
            )
            .loanApplicationReference(loanGetConditionTemplateRequest.getLoanConditionTemplateQuery().getLoanApplicationId())
            .conditionSectionChildId(loanGetConditionTemplateRequest.getLoanConditionTemplateQuery().getConditionSectionId())
            .requestId(requestId)
            .build();
    }
}
