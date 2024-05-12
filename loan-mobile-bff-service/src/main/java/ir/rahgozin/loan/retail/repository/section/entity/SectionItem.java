package ir.rahgozin.loan.retail.repository.section.entity;

import ir.rahgozin.loan.retail.infrastructure.constants.TableConstant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;

@Getter
@Setter
@Entity
@Table(name = TableConstant.LR_SECTION_ITEM)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SectionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "LR_SECTION_ITEM_SEQUENCE", allocationSize = 1)
    @Column(updatable = false, nullable = false)
    Long id;

    @Column(name = "PRIORITY")
    Integer priority;

    @Column(name = "VISIBLE")
    Boolean visible;

    @ManyToOne
    @JoinColumn(name = "SECTION_ID", referencedColumnName = "id")
    Section section;

}
