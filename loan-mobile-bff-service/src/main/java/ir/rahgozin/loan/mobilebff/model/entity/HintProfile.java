package ir.rahgozin.loan.mobilebff.model.entity;

import ir.rahgozin.loan.common.constants.TableConstant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.util.Set;


@Entity
@Table(name = TableConstant.LN_HINT_PROFILE)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
public class HintProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "LN_HINT_PROFILE_SEQUENCE", allocationSize = 1)
    Long id;

    @Column(name = "NAME")
    String name;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "LN_HINT_PROFILE_HINTS",
            joinColumns = @JoinColumn(name = "HINT_PROFILE_ID", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "HINT_ID" ,referencedColumnName = "id")
    )
    Set<Hint> hints;
}
