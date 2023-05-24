package ir.rahgozin.loan.mobilebff.model.entity;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;

@Getter
@Setter
@Entity
@Table(name = "LN_MOBILE_PRODUCT_CONFIG")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "LN_MOBILE_PRODUCT_CONFIG_SEQUENCE", allocationSize = 1)
    @Column(updatable = false, nullable = false)
    Long id;

    @Column(name = "CODE", nullable = false, unique = true)
    String code;

    @Column(name = "HINT_PROFILE_ID", nullable = false)
    Long hintProfileId;

    @Column(name = "VISIBLE_IN_LOAN_LIST", nullable = false)
    String visibleInLoanList;

    @Column(name = "VISIBLE_BANNER", nullable = false)
    String visibleBanner;

    @Column(name = "INSTALLMENT_LAYOUT_TYPE", nullable = false)
    String installmentLayoutType;

    @Column(name = "CANCELABLE", nullable = false)
    String cancelable;
}
