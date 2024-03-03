package ir.rahgozin.loan.mobilebff.repository.hint.entity;

import ir.rahgozin.loan.mobilebff.infrastructure.constants.TableConstant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.util.List;


@Entity
@Table(name = TableConstant.BFF_HINT_PROFILE)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
public class HintProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "HINT_PROFILE_SEQUENCE", allocationSize = 1)
    Long id;

    @Column(name = "NAME")
    String name;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = TableConstant.BFF_HINT_PROFILE_HINTS,
            joinColumns = @JoinColumn(name = "HINT_PROFILE_ID", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "HINT_ID", referencedColumnName = "id")
    )
    @OrderBy(value = "id ASC")
    List<Hint> hints;
}
