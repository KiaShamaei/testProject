package ir.rahgozin.loan.mobilebff.repository.condition.entity;

import ir.rahgozin.loan.mobilebff.infrastructure.constants.TableConstant;
import ir.rahgozin.loan.mobilebff.repository.product.entity.Product;
import ir.rahgozin.loan.mobilebff.repository.BaseFullAuditable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

import static ir.rahgozin.loan.mobilebff.infrastructure.constants.TableConstant.BFF_CONDITION_TEMPLATE_PRODUCT;

@Getter
@Setter
@Entity
@Table(name = TableConstant.BFF_CONDITION_TEMPLATE)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConditionTemplate extends BaseFullAuditable {
    static final long serialVersionUID = 1418273228798736535L;

    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "BFF_CONDITION_TEMPLATE_SEQUENCE", allocationSize = 1)
    @Column(updatable = false, nullable = false)
    @Id
    Long id;

    @Column(name = "CODE", nullable = false)
    String code;

    @Column(name = "TITLE", nullable = false)
    String title;

    @Column(name = "DESCRIPTION")
    String description;

    @Column(name = "TYPE")
    @Enumerated(EnumType.STRING)
    Type type;

    @Column(name = "STATE")
    @Enumerated(EnumType.STRING)
    State state;


    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = BFF_CONDITION_TEMPLATE_PRODUCT,
        joinColumns = {@JoinColumn(name = "CONDITION_TEMPLATE_ID")},
        inverseJoinColumns = @JoinColumn(name = "PRODUCT_ID")
    )
    Set<Product> products;

    public enum Type {
        MAIN,
        BOTTOM_SHEET
    }

    public enum State {
        // Product State
        GRAY_LIST,
        WHITE_LIST,
        /*Loan Application State*/
        WAITING_FOR_INQUIRY,
        WAITING_FOR_SIGN,
        INQUIRY_EXPIRED,
        INQUIRY_REJECTED,
        WAITING_FOR_ESTABLISH
    }

    private static final EnumSet<State> ALL_STATES = EnumSet.allOf(State.class);

    @SuppressWarnings({"UnusedDeclaration"})
    public static boolean isValidState(State state) {
        return ALL_STATES.contains(state);
    }

    public static boolean isValidStateByName(String stateName) {
        return Arrays.stream(State.values())
            .anyMatch(state -> state.name().trim().toUpperCase().equals(stateName));
    }

}