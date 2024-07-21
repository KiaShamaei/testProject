package ir.rahgozin.loan.retail.service.productplan;

import ir.rahgozin.loan.retail.client.loanproduct.model.DecisionParam;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.service.productplan.dto.ProductPlanDto;

import java.util.List;

public interface ProductPlanService {
    List<ProductPlanDto> getByProductCode(String code);
    List<DecisionParam> generateDecisionParams(ProductStatusDto productStatusDto);
}
