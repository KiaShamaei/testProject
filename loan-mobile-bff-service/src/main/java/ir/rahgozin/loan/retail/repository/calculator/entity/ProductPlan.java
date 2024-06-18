package ir.rahgozin.loan.retail.repository.calculator.entity;

import ir.rahgozin.loan.retail.infrastructure.constants.TableConstant;
import ir.rahgozin.loan.retail.repository.BaseFullAuditable;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = TableConstant.LR_PRODUCT_PLAN)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductPlan extends BaseFullAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "LR_PRODUCT_PLAN_SEQUENCE", allocationSize = 1)
    Long id;

    @ManyToOne
    @JoinColumn(name = "PRODUCT_ID", nullable = false)
    Product product;

    @Column(name = "FROM_AMOUNT", nullable = false)
    BigDecimal fromAmount;

    @Column(name = "TO_AMOUNT", nullable = false)
    BigDecimal toAmount;

    @Column(name = "AMOUNT_DIVIDER", nullable = false)
    Integer amountDivider;

    @Column(name = "FROM_INSTALLMENT", nullable = false)
    Integer fromInstallment;

    @Column(name = "TO_INSTALLMENT", nullable = false)
    Integer toInstallment;

    @Column(name = "INSTALLMENT_DIVIDER", nullable = false)
    Integer installmentDivider;

    @Column(name = "ENABLED", nullable = false)
    boolean enabled;
}
