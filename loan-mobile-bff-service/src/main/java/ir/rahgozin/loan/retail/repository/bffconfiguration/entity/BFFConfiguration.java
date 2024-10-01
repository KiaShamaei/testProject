package ir.rahgozin.loan.retail.repository.bffconfiguration.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.enumuration.ConfigGroupType;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Log4j2
@Entity
@Table(name = "LR_CONFIGURATION")
//@Cacheable
//@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@Getter
@Setter
public class BFFConfiguration implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "LR_CONFIGURATION_SEQUENCE", allocationSize = 1)
    @Column(updatable = false, nullable = false)
    private Long id;
    @Enumerated(EnumType.STRING)
    @Column(name = "GROUP_TYPE")
    private ConfigGroupType groupType;
    @Column(name = "GROUP_KEY")
    private String groupKey;

    @Enumerated(EnumType.STRING)
    private BFFConfigurationEnum key;

    private String value;

    private String description;

    public String getStringValue() {
        return this.value;
    }

    @JsonIgnore
    public Integer getIntegerValue() {
        if (StringUtils.isBlank(this.value)) {
            log.error("value of config is blank! id={}, groupType={}, groupKey={}, key={}", this.getId(), this.getGroupType(), this.getGroupKey(), this.getKey());
        }
        return Integer.valueOf(this.value);
    }

    @JsonIgnore
    public Long getLongValue() {
        if (StringUtils.isBlank(this.value)) {
            log.error("value of config is blank! id={}, groupType={}, groupKey={}, key={}", this.getId(), this.getGroupType(), this.getGroupKey(), this.getKey());
        }
        return Long.valueOf(this.value);
    }

    @JsonIgnore
    public List<String> getListValue() {
        if (StringUtils.isBlank(value)) {
            log.error("value of config is blank! id={}, groupType={}, groupKey={}, key={}", this.getId(), this.getGroupType(), this.getGroupKey(), this.getKey());
            return Collections.emptyList();
        }
        return Arrays.stream(value.split(",")).map(String::trim).collect(Collectors.toList());
    }

    @JsonIgnore
    public List<Long> getLongListValue() {
        if (StringUtils.isBlank(value)) {
            log.error("value of config is blank! id={}, groupType={}, groupKey={}, key={}", this.getId(), this.getGroupType(), this.getGroupKey(), this.getKey());
            return Collections.emptyList();
        }
        return Arrays.stream(value.split(",")).map(String::trim)
                .map(Long::valueOf)
                .toList();
    }


    @JsonIgnore
    public BigDecimal getBigDecimalValue() {
        if (StringUtils.isBlank(this.value)) {
            log.error("value of config is blank! id={}, groupType={}, groupKey={}, key={}", this.getId(), this.getGroupType(), this.getGroupKey(), this.getKey());
        }
        return new BigDecimal(this.value);
    }

    @JsonIgnore
    public Boolean getBooleanValue() {
        if (StringUtils.isBlank(this.value)) {
            log.error("value of config is blank! id={}, groupType={}, groupKey={}, key={}", this.getId(), this.getGroupType(), this.getGroupKey(), this.getKey());
        }
        return Boolean.valueOf(this.value);
    }
}
