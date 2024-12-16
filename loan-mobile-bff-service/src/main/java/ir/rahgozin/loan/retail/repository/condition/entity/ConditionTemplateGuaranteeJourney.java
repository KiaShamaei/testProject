package ir.rahgozin.loan.retail.repository.condition.entity;

import ir.rahgozin.loan.retail.infrastructure.constants.TableConstant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;

@Getter
@Setter
@Entity
@Table(name = TableConstant.LR_CONDITION_TEMPLATE_GUARANTEE_JOURNEY)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConditionTemplateGuaranteeJourney {
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "LR_CONDITION_TEMPLATE_GUARANTEE_JOURNEY_SEQUENCE", allocationSize = 1)
    @Column(updatable = false, nullable = false)
    @Id
    Long id;

    @Column(name = "JOURNEY_ID", nullable = false)
    Long journeyId;

    @JoinColumn(name = "CONDITION_TEMPLATE_ID")
    @ManyToOne
    ConditionTemplate template;
}
