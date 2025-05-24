package ir.rahgozin.loan.retail.repository.condition.entity;

import ir.rahgozin.loan.retail.infrastructure.constants.TableConstant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.io.Serializable;

@Getter
@Setter
@Entity
@Table(name = TableConstant.LR_CONDITION_TEMPLATE_SECTION)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConditionTemplateSection implements Serializable {

    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "LR_CONDITION_TEMPLATE_SECTION_SEQUENCE", allocationSize = 1)
    @Column(updatable = false, nullable = false)
    @Id
    Long id;

    @ManyToOne
    @JoinColumn(name = "CONDITION_TEMPLATE_ID", referencedColumnName = "ID", nullable = false)
    ConditionTemplate conditionTemplate;

    @ManyToOne
    @JoinColumn(name = "CONDITION_SECTION_ID", referencedColumnName = "ID", nullable = false)
    ConditionSection conditionSection;

    @Column(name = "PRIORITY", nullable = false)
    Long priority;

    @Column(name = "VISIBLE", nullable = false)
    Boolean visible;

    @Column(name = "VISIBLE_IN_FRONT_END", nullable = false)
    Boolean visibleInFrontEnd = true;
}
