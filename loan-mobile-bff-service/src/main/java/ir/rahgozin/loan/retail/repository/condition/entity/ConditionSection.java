package ir.rahgozin.loan.retail.repository.condition.entity;

import ir.rahgozin.loan.retail.infrastructure.constants.TableConstant;
import ir.rahgozin.loan.retail.repository.BaseFullAuditable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;

@Getter
@Setter
@Entity
@Table(name = TableConstant.LR_CONDITION_SECTION)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConditionSection extends BaseFullAuditable {

    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "LR_CONDITION_SECTION_SEQUENCE", allocationSize = 1)
    @Column(updatable = false, nullable = false)
    @Id
    Long id;

    @Lob
    @Column(name = "CONTENT")
    String content;

    @Column(name = "TYPE")
    @Enumerated(EnumType.STRING)
    Type type;

    @Column(name = "CODE", nullable = false)
    @Enumerated(EnumType.STRING)
    Code code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CHILD_ID", referencedColumnName = "ID")
    ConditionSection conditionSectionChild;

    @Column(name = "HAS_PLACEHOLDER")
    Boolean hasPlaceHolder = false;

    @Column(name = "VISIBLE", nullable = false)
    Boolean visible = true;

    public enum Code {
        /*General*/
        GENERAL,
        /*Installment calculator action component */
        INSTALLMENT_CALCULATOR,
    }
}