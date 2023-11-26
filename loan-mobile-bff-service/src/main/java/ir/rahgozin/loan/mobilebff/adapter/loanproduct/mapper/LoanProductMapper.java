package ir.rahgozin.loan.mobilebff.adapter.loanproduct.mapper;

import ir.rahgozin.loan.loaninterface.config.model.enumuration.LoanLayoutType;
import ir.rahgozin.loan.loaninterface.onboarding.dto.ProductStatusDto;
import ir.rahgozin.loan.mobilebff.config.MapstructConfig;
import ir.rahgozin.loan.mobilebff.entity.Hint;
import ir.rahgozin.loan.mobilebff.model.enumuration.AlertLevelEnum;
import ir.rahgozin.loan.mobilebff.utils.ImageAssetFactory;
import ir.rahgozin.loan.mobilebff.utils.ProtoMathUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.StringMapperUtil;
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


    @Mapping(target = "id", source = "productStatusDto.code", qualifiedByName = "mapId")
    @Mapping(target = "maximumAmount", source = "maximumAmount")
    @Mapping(target = "maximumInstallments", source = "productStatusDto.maxInstallmentCount")
    public abstract LoanProduct toLoanProduct(ProductStatusDto productStatusDto, BigDecimal maximumAmount);

    @Mapping(target = "image", expression = "java(imageAssetFactory.generateLoanProductImage(cardPath, productCode))")
    @Mapping(target = "icon", expression = "java(imageAssetFactory.generateLoanProductImage(cardPath, productCode))")
    public abstract LoanProduct.Builder updateLoanProductBuilder(@MappingTarget LoanProduct.Builder loanProductBuilder, String cardPath, String productCode);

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
    public abstract LoanAlertLevel mapLoanAlertLevel(AlertLevelEnum levelEnum);
}
