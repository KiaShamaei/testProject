package ir.rahgozin.loan.retail.service.productplan.mapper;

import ir.rahgozin.loan.retail.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.retail.repository.calculator.entity.ProductPlan;
import ir.rahgozin.loan.retail.service.productplan.dto.ProductPlanDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ValueMapping;

import java.util.List;

@Mapper(config = MapstructConfig.class)
public interface ProductPlanServiceMapper {
    @Mapping(source = "product.code", target = "productCode")
    @Mapping(source = "amountsCalculationType", target = "amountsCalculationType", qualifiedByName = "mapAmountsCalculationType")
    ProductPlanDto toCalculatorParamDto(ProductPlan param);

    List<ProductPlanDto> toCalculatorParamDtoList(List<ProductPlan> params);

    @Named("mapAmountsCalculationType")
    @ValueMapping(target = "FIXED_INTERVAL", source = "FIXED_INTERVAL")
    @ValueMapping(target = "DIVIDER", source = "DIVIDER")
    ProductPlanDto.AmountsCalculationType mapAmountsCalculationType(ProductPlan.AmountsCalculationType amountsCalculationType);
}
