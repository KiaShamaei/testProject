package ir.rahgozin.loan.retail.repository.bffconfiguration;


import ir.rahgozin.loan.retail.infrastructure.config.cacheconfig.BFFConfigurationCacheConfig;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.enumuration.ConfigGroupType;
import ir.rahgozin.loan.retail.repository.bffconfiguration.entity.BFFConfiguration;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface BFFConfigurationRepository extends CrudRepository<BFFConfiguration, Long>, JpaSpecificationExecutor<BFFConfiguration> {

    @Cacheable(value = BFFConfigurationCacheConfig.BFF_CONFIGURATION_CACHE, key = "{#group, #groupKey, #code}")
    BFFConfiguration getByGroupTypeAndGroupKeyAndKey(ConfigGroupType group, String groupKey, BFFConfigurationEnum code);

    List<BFFConfiguration> findByGroupTypeAndKeyAndValue(ConfigGroupType group, BFFConfigurationEnum code, String value);

    List<BFFConfiguration> findAllByGroupTypeAndGroupKey(ConfigGroupType groupType, String groupKey);

    List<BFFConfiguration> findAllByGroupTypeAndKeyNotIn(ConfigGroupType groupType, List<BFFConfigurationEnum> keys);

}
