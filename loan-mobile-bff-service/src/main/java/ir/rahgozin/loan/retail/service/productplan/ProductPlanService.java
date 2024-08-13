package ir.rahgozin.loan.retail.service.productplan;

import ir.rahgozin.loan.retail.client.loanproduct.model.DecisionParam;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.service.productplan.dto.ProductPlanDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductPlanService {
    List<ProductPlanDto> getByProductCode(String code);

    List<DecisionParam> generateDecisionParams(ProductStatusDto productStatusDto, Optional<BigDecimal> minAmount, Optional<BigDecimal> maxAmount);
}
