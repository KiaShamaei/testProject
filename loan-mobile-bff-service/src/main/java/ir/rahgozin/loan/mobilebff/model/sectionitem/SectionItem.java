package ir.rahgozin.loan.mobilebff.model.sectionitem;

import ir.rahgozin.loan.mobilebff.constants.TableConstant;
import ir.rahgozin.loan.mobilebff.model.section.Section;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;

@Getter
@Setter
@Entity
@Table(name = TableConstant.BFF_SECTION_ITEM)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SectionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "BFF_SECTION_ITEM_SEQUENCE", allocationSize = 1)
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
