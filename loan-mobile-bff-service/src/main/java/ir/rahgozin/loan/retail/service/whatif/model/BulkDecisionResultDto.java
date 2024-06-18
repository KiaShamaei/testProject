package ir.rahgozin.loan.retail.service.whatif.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import ir.rahgozin.loan.retail.client.loanproduct.model.DecisionResultDto;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkDecisionResultDto {
    String productCode;
    Map<BigDecimal, List<DecisionResultDto>> decisions;
}
