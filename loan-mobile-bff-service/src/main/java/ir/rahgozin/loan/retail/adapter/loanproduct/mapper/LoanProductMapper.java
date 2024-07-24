package ir.rahgozin.loan.retail.adapter.loanproduct.mapper;

import ir.rahgozin.loan.retail.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.LoanLayoutType;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.model.enumuration.AlertLevelEnum;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.ProtoMathUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtil;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import solutions.saman.bluebank.*;

import java.math.BigDecimal;

@Mapper(config = MapstructConfig.class)
public abstract class LoanProductMapper {
    @Autowired
    protected ProtoMapperUtil protoMapperUtil;
    @Autowired
    ProtoMathUtil protoMathUtil;
    @Autowired
    protected ImageAssetFactory imageAssetFactory;
    @Autowired
    protected StringMapperUtil stringMapperUtil;


    @Mapping(target = "id", source = "productStatusDto.code")
    @Mapping(target = "maximumAmount", source = "maximumAmount")
    @Mapping(target = "maximumInstallments", source = "productStatusDto.maxInstallmentCount")
    public abstract LoanProduct toLoanProduct(ProductStatusDto productStatusDto, BigDecimal maximumAmount);

    @ValueMapping(target = "LOAN_PRODUCT_TYPE_REGULAR", source = "REGULAR")
    @ValueMapping(target = "LOAN_PRODUCT_TYPE_DELEGATED", source = "DELEGATED")
    @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "LOAN_PRODUCT_TYPE_UNSPECIFIED")
    public abstract LoanProductType mapLoanProductType(LoanLayoutType layoutType);

    @Mapping(target = "message", source = "message")
    @Mapping(target = "level", source = "alertLevel", qualifiedByName = "mapLoanAlertLevel")
    public abstract LoanHint mapLoanHint(Hint productHint);


    @Named("mapLoanAlertLevel")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_UNSPECIFIED", source = "UNSPECIFIED")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_SUCCESS", source = "SUCCESS")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_INFO", source = "INFO")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_WARNING", source = "WARNING")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_DANGER", source = "DANGER")
    @ValueMapping(target = MappingConstants.THROW_EXCEPTION, source = MappingConstants.ANY_UNMAPPED) //Todo map new types when protobuf upgraded
    public abstract LoanAlertLevel mapLoanAlertLevel(AlertLevelEnum levelEnum);
}
