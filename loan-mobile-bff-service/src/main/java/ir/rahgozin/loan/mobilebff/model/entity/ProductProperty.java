package ir.rahgozin.loan.mobilebff.model.entity;

import ir.rahgozin.loan.mobilebff.constants.TableConstant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;

@Getter
@Setter
@Entity
@Table(name = TableConstant.BFF_PRODUCT_PROPERTY)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductProperty {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "BFF_PRODUCT_PROPERTY_SEQUENCE", allocationSize = 1)
    @Column(updatable = false, nullable = false)
    Long id;

    @Column(name = "NAME", nullable = false, unique = true)
    String name;

    @Column(name = "STYLE_TYPE", nullable = false)
    @Enumerated(EnumType.STRING)
    StyleType styleType;

    @Column(name = "VALUE_TYPE", nullable = false)
    @Enumerated(EnumType.STRING)
    ValueType valueType;

    @Column(name = "VALUE", nullable = false)
    String value;

    @RequiredArgsConstructor
    public enum ValueType {
        INTEREST,
        FIXED;
    }

    public enum StyleType {
        PROMINENT,
        PLAIN
    }
}
