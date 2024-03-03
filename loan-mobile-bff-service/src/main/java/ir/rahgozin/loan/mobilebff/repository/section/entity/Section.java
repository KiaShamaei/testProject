package ir.rahgozin.loan.mobilebff.repository.section.entity;

import ir.rahgozin.loan.mobilebff.infrastructure.constants.TableConstant;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionStatus;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.io.Serializable;

@Getter
@Setter
@Entity
@Table(name = TableConstant.BFF_SECTION)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Section implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "BFF_SECTION_SEQUENCE", allocationSize = 1)
    @Column(updatable = false, nullable = false)
    Long id;

    @Column(name = "TITLE")
    String title;

    @Column(name = "TYPE")
    @Enumerated(EnumType.STRING)
    SectionType type;

    @Column(name = "PRIORITY")
    Integer priority;

    @Column(name = "STATUS")
    @Enumerated(EnumType.STRING)
    SectionStatus status;
}
