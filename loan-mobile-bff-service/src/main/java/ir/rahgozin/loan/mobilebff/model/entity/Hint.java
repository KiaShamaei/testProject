package ir.rahgozin.loan.mobilebff.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import ir.rahgozin.loan.common.constants.TableConstant;
import ir.rahgozin.loan.mobilebff.model.enumuration.HintPositionEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.HintTypeEnum;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Log4j2
@Entity
@Table(name = TableConstant.LN_HINT)
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Hint {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "LN_HINT_SEQUENCE", allocationSize = 1)
    Long id;

    @Column(name = "MESSAGE")
    String message;

//    @Column(name = "PLACEHOLDER")
//    String placeHolder;

    @Column(name = "PLACEHOLDERS")
    String placeHolders;

    @Enumerated(EnumType.STRING)
    @Column(name = "TYPE")
    HintTypeEnum type;

    @Enumerated(EnumType.STRING)
    @Column(name = "POSITION")
    HintPositionEnum position;

    @JsonIgnore
    public List<String> getListParameter() {
        if (StringUtils.isBlank(placeHolders)) {
            log.error("parameters of hint is blank! id={}", this.getId());
            return Collections.emptyList();
        }
        return Arrays.stream(placeHolders.split(",")).map(String::trim).collect(Collectors.toList());
    }

}
