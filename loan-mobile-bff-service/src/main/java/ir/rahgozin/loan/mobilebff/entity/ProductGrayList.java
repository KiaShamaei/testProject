package ir.rahgozin.loan.mobilebff.entity;

import ir.rahgozin.loan.mobilebff.constants.TableConstant;
import ir.rahgozin.loan.mobilebff.utils.converters.AutomaticProductCodeListProductGrayListConverter;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = TableConstant.BFF_PRODUCT_GRAY_LIST)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductGrayList {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "BFF_PRODUCT_GRAY_LIST_SEQUENCE", allocationSize = 1)
    @Column(updatable = false, nullable = false)
    Long id;

    @Column(name = "CIF", nullable = false)
    String cif;

    @Column(name = "PRODUCT_GRAY_LIST")
    @Convert(converter = AutomaticProductCodeListProductGrayListConverter.class)
    List<String> productGrayList;
}
