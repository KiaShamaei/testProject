package ir.rahgozin.loan.mobilebff.infrastructure.config;


import ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping.*;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.MapperConfig;
import org.mapstruct.NullValueCheckStrategy;


@MapperConfig(componentModel = "spring",
        uses = {ByteStringUtil.class, DateTimeUtil.class, WrappersUtils.class, ProtoMapperUtil.class , StringMapperUtil.class},
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface MapstructConfig {

}