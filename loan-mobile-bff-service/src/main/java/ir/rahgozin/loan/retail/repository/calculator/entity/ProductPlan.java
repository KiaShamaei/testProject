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
    @JoinColumn(name = "PRODUCT_ID")
    Product product;

    @Column(name = "FROM_AMOUNT", nullable = false)
    BigDecimal fromAmount;

    @Column(name = "TO_AMOUNT", nullable = false)
    BigDecimal toAmount;

    @Column(name = "AMOUNTS_VALUE", nullable = false)
    BigDecimal amountsValue;

    @Column(name = "FROM_INSTALLMENT", nullable = false)
    Integer fromInstallment;

    @Column(name = "TO_INSTALLMENT", nullable = false)
    Integer toInstallment;

    // for FIXED type it contains a set of numbers e.g., 1,2,10,18 that it shows loan terms
    // for DIVIDER type contains a single number e.g., 4 that it shows from installment and to installment should break to 4 loan term
    @Column(name = "INSTALLMENTS_VALUE", nullable = false)
    String installmentsValue;

    @Column(name = "ENABLED", nullable = false)
    boolean enabled;

    @Enumerated(EnumType.STRING)
    @Column(name = "INSTALLMENTS_CALCULATION_TYPE", nullable = false)
    InstallmentsCalculationType installmentsCalculationType;


    @Enumerated(EnumType.STRING)
    @Column(name = "AMOUNTS_CALCULATION_TYPE", nullable = false)
    AmountsCalculationType amountsCalculationType;

    public enum InstallmentsCalculationType {
        // Installments Calculation Type
        FIXED,
        DIVIDER,
    }

    public enum AmountsCalculationType {
        // Amount Calculation Type
        FIXED_INTERVAL,
        DIVIDER,
    }
}
