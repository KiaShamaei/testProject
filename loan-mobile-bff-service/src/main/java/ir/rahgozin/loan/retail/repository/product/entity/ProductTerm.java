package ir.rahgozin.loan.retail.repository.product.entity;

import ir.rahgozin.loan.retail.infrastructure.constants.TableConstant;
import lombok.*;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.io.Serializable;

@Getter
@Setter
@Entity
@Table(name = TableConstant.LR_PRODUCT_TERM)
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ProductTerm implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "PRODUCT_TERM_SEQUENCE", allocationSize = 1)
    @Column(updatable = false, nullable = false)
    Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "PRODUCT_ID")
    Product product;

    @Column(name = "LINK_TITLE", nullable = false)
    String linkTitle;

    @Column(name = "TITLE")
    String title;

    @Column(name = "LINK_ADDRESS", nullable = false)
    String linkAddress;

    @Column(name = "ERROR_MESSAGE", nullable = false)
    String errorMessage;
}