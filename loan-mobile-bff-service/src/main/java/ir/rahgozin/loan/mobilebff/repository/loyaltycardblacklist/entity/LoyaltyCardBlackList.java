package ir.rahgozin.loan.mobilebff.repository.loyaltycardblacklist.entity;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;

import javax.persistence.*;

@Log4j2
@Entity
@Table(name = "BFF_LOYALTY_CARD_BLACK_LIST")
//@Cacheable
//@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoyaltyCardBlackList {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "BFF_LOYALTY_CARD_BLACK_LIST_SEQUENCE", allocationSize = 1)
    Long id;

    @Column(name = "CIF", nullable = false)
    String cif;

    @Column(name = "IS_ACTIVE")
    boolean isActive;
}
