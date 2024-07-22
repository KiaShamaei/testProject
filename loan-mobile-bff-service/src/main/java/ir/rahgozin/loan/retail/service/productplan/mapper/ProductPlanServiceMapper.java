package ir.rahgozin.loan.retail.service.productplan.mapper;

import ir.rahgozin.loan.retail.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.retail.repository.calculator.entity.ProductPlan;
import ir.rahgozin.loan.retail.service.productplan.dto.ProductPlanDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = MapstructConfig.class)
public interface ProductPlanServiceMapper {
    @Mapping(source = "product.code", target = "productCode")
    ProductPlanDto toCalculatorParamDto(ProductPlan param);
    List<ProductPlanDto> toCalculatorParamDtoList(List<ProductPlan> params);
}
