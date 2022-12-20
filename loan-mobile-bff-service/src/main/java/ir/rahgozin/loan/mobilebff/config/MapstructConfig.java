package ir.rahgozin.loan.mobilebff.config;


import ir.rahgozin.loan.mobilebff.utils.mapping.ByteStringUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.DateTimeUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.WrappersUtils;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.MapperConfig;
import org.mapstruct.NullValueCheckStrategy;


@MapperConfig(componentModel = "spring",
        uses = {ByteStringUtil.class, DateTimeUtil.class, WrappersUtils.class, ProtoMapperUtil.class},
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface MapstructConfig {

}