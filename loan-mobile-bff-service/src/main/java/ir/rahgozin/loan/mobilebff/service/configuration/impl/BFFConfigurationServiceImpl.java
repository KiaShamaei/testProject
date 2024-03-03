package ir.rahgozin.loan.mobilebff.service.configuration.impl;

import com.google.common.collect.Lists;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.mobilebff.repository.bffconfiguration.entity.BFFConfiguration;
import ir.rahgozin.loan.mobilebff.model.dto.BFFConfigurationDto;
import ir.rahgozin.loan.mobilebff.model.dto.HierarchicalConfigDto;
import ir.rahgozin.loan.mobilebff.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.ConfigGroupType;
import ir.rahgozin.loan.mobilebff.repository.bffconfiguration.BFFConfigurationRepository;
import ir.rahgozin.loan.mobilebff.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.mobilebff.service.configuration.mapper.BFFConfigurationMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Log4j2
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BFFConfigurationServiceImpl implements BFFConfigurationService {

    final BFFConfigurationRepository repository;
    final BFFConfigurationMapper configurationMapper;

    @Override
    public BFFConfiguration getGeneralConfig(BFFConfigurationEnum configurationEnum) {
        return repository.getByGroupTypeAndGroupKeyAndKey(ConfigGroupType.GENERAL, null, configurationEnum);
    }

    @Override
    public BFFConfiguration getProductConfig(String creditProductCode, BFFConfigurationEnum configurationEnum) {
        return repository.getByGroupTypeAndGroupKeyAndKey(ConfigGroupType.PRODUCT, creditProductCode, configurationEnum);
    }

    @Override
    public List<BFFConfiguration> getConfigsByValue(ConfigGroupType groupType, BFFConfigurationEnum configurationEnum, String value) {
        return repository.findByGroupTypeAndKeyAndValue(groupType, configurationEnum, value);
    }

    @Override
    public List<BFFConfiguration> getAll() {
        return Lists.newArrayList(repository.findAll());
    }

    @Override
    public BFFConfigurationDto get(Long appConfigurationId) {
        BFFConfiguration BFFConfiguration = repository.findById(appConfigurationId).orElseThrow(() ->
            new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_CONFIG_NOT_FOUND));
        return configurationMapper.toBFFConfigurationDto(BFFConfiguration);
    }

    @Override
    public BFFConfiguration get(BFFConfigurationEnum config) {
        return getGeneralConfig(config);
    }


    @Override
    public BFFConfiguration getHierarchicalConfigGlobally(HierarchicalConfigDto dto, BFFConfigurationEnum configKey) {
        if (!StringUtils.isBlank(dto.getProductCode())) {
            BFFConfiguration whiteListGroupConfig = getProductConfig(dto.getProductCode(), configKey);
            if (whiteListGroupConfig != null) {
                return whiteListGroupConfig;
            }
        }
        return getGeneralConfig(configKey);
    }

    @Override
    public BFFConfiguration getHierarchicalConfig(HierarchicalConfigDto dto, BFFConfigurationEnum configKey) {
        return Optional.ofNullable(getHierarchicalConfigGlobally(dto, configKey))
            .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_CONFIG_NOT_FOUND));
    }

    @Override
    public Page<BFFConfiguration> filter(Specification<BFFConfiguration> specification, Pageable pageable) {
        return repository.findAll(specification, pageable);
    }

    @Override
    public List<BFFConfiguration> getProductConfigurations(String productCode) {
        List<BFFConfiguration> BFFConfigurations = new ArrayList<>();
        BFFConfigurations.addAll(repository.findAllByGroupTypeAndGroupKey(ConfigGroupType.PRODUCT, productCode));
        BFFConfigurations.addAll(repository.findAllByGroupTypeAndKeyNotIn(ConfigGroupType.GENERAL, BFFConfigurations.stream()
            .map(BFFConfiguration::getKey).collect(Collectors.toList())));
        return BFFConfigurations;
    }
}
