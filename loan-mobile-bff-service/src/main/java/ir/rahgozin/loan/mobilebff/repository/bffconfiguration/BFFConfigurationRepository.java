package ir.rahgozin.loan.mobilebff.repository.bffconfiguration;


import ir.rahgozin.loan.mobilebff.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.ConfigGroupType;
import ir.rahgozin.loan.mobilebff.repository.bffconfiguration.entity.BFFConfiguration;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface BFFConfigurationRepository extends CrudRepository<BFFConfiguration, Long>, JpaSpecificationExecutor<BFFConfiguration> {

    BFFConfiguration getByGroupTypeAndGroupKeyAndKey(ConfigGroupType group, String groupKey, BFFConfigurationEnum code);

    List<BFFConfiguration> findByGroupTypeAndKeyAndValue(ConfigGroupType group, BFFConfigurationEnum code, String value);

    List<BFFConfiguration> findAllByGroupTypeAndGroupKey(ConfigGroupType groupType, String groupKey);

    List<BFFConfiguration> findAllByGroupTypeAndKeyNotIn(ConfigGroupType groupType, List<BFFConfigurationEnum> keys);

}
