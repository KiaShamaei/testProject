package ir.rahgozin.loan.mobilebff.service.configuration;

import ir.rahgozin.loan.mobilebff.repository.bffconfiguration.entity.BFFConfiguration;
import ir.rahgozin.loan.mobilebff.model.dto.BFFConfigurationDto;
import ir.rahgozin.loan.mobilebff.model.dto.HierarchicalConfigDto;
import ir.rahgozin.loan.mobilebff.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.ConfigGroupType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public interface BFFConfigurationService {

    BFFConfiguration getProductConfig(String creditProductCode, BFFConfigurationEnum configurationEnum);

    BFFConfiguration getGeneralConfig(BFFConfigurationEnum configurationEnum);

    BFFConfiguration getHierarchicalConfig(HierarchicalConfigDto dto, BFFConfigurationEnum configKey);

    BFFConfiguration getHierarchicalConfigGlobally(HierarchicalConfigDto dto, BFFConfigurationEnum configKey);

    Page<BFFConfiguration> filter(Specification<BFFConfiguration> specification, Pageable pageable);

    List<BFFConfiguration> getProductConfigurations(String productCode);

    BFFConfigurationDto get(Long appConfigurationId);

    BFFConfiguration get(BFFConfigurationEnum config);

    List<BFFConfiguration> getAll();

    List<BFFConfiguration> getConfigsByValue(ConfigGroupType groupType, BFFConfigurationEnum configurationEnum, String value);
}
