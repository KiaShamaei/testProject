package ir.rahgozin.loan.retail.repository.hint.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import ir.rahgozin.loan.retail.infrastructure.constants.TableConstant;
import ir.rahgozin.loan.retail.model.enumuration.AlertLevelEnum;
import ir.rahgozin.loan.retail.model.enumuration.HintPositionEnum;
import ir.rahgozin.loan.retail.model.enumuration.HintTypeEnum;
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
@Table(name = TableConstant.LR_HINT)
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Hint implements Comparable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "HINT_SEQUENCE", allocationSize = 1)
    Long id;

    @Column(name = "MESSAGE")
    String message;

    @Column(name = "PLACEHOLDERS")
    String placeHolders;

    @Enumerated(EnumType.STRING)
    @Column(name = "TYPE")
    HintTypeEnum type;

    @Enumerated(EnumType.STRING)
    @Column(name = "POSITION")
    HintPositionEnum position;

    @Enumerated(EnumType.STRING)
    @Column(name = "ALERT_LEVEL")
    AlertLevelEnum alertLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATE")
    State state;

    @JsonIgnore
    public List<String> getListPlaceHolders() {
        if (StringUtils.isBlank(placeHolders)) {
            log.info("parameters of hint is blank! id={}", this.getId());
            return Collections.emptyList();
        }
        return Arrays.stream(placeHolders.split(",")).map(String::trim).collect(Collectors.toList());
    }

    @Override
    public int compareTo(Object o) {
        if (o instanceof Hint hint) {
            return this.id.compareTo(hint.id);
        }
        throw new IllegalStateException("Input object is not comparable with Hint");
    }

    public enum State {
        // Product State
        GRAY_LIST,
        WHITE_LIST,
    }
}
