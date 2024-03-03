package ir.rahgozin.loan.mobilebff.service.configuration.mapper;

import ir.rahgozin.loan.mobilebff.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.mobilebff.repository.bffconfiguration.entity.BFFConfiguration;
import ir.rahgozin.loan.mobilebff.model.dto.BFFConfigurationDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapstructConfig.class)
public interface BFFConfigurationMapper {
    @Mapping(target = "id", source = "id")
    @Mapping(target = "groupType", source = "groupType")
    @Mapping(target = "groupKey", source = "groupKey")
    @Mapping(target = "key", source = "key")
    @Mapping(target = "value", source = "value")
    @Mapping(target = "description", source = "description")
    BFFConfigurationDto toBFFConfigurationDto(BFFConfiguration bffConfiguration);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "groupType", source = "groupType")
    @Mapping(target = "groupKey", source = "groupKey")
    @Mapping(target = "key", source = "key")
    @Mapping(target = "value", source = "value")
    @Mapping(target = "description", source = "description")
    BFFConfiguration toBFFConfigurationDto(BFFConfigurationDto bffConfiguration);

}
