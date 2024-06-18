package ir.rahgozin.loan.retail.service.productplan;

import ir.rahgozin.loan.retail.client.loanproduct.model.DecisionParam;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.service.productplan.dto.ProductPlanDto;

import java.math.BigDecimal;
import java.util.List;

public interface ProductPlanService {
    List<ProductPlanDto> getByProductCodeAndAmountBetween(String code, BigDecimal fromAmount, BigDecimal toAmount);
    List<DecisionParam> generateDecisionParams(ProductStatusDto productStatusDto);
}
