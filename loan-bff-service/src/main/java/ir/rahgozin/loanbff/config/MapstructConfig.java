package ir.rahgozin.loanbff.config;


import ir.rahgozin.loanbff.utils.mapping.ByteStringUtil;
import ir.rahgozin.loanbff.utils.mapping.DateTimeUtil;
import ir.rahgozin.loanbff.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loanbff.utils.mapping.WrappersUtils;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.MapperConfig;
import org.mapstruct.NullValueCheckStrategy;


@MapperConfig(componentModel = "spring",
        uses = {ByteStringUtil.class, DateTimeUtil.class, WrappersUtils.class, ProtoMapperUtil.class},
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface MapstructConfig {

}