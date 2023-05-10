package ir.rahgozin.loan.mobilebff.model.dto;


import ir.rahgozin.loan.mobilebff.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.ConfigGroupType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BFFConfigurationDto {
    private Long id;
    private ConfigGroupType groupType;
    private String groupKey;
    private BFFConfigurationEnum key;
    private String value;
    private String description;
}

