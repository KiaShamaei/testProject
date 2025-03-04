package ir.rahgozin.loan.retail.repository.condition.entity;

import ir.rahgozin.loan.retail.infrastructure.constants.TableConstant;
import ir.rahgozin.loan.retail.repository.BaseFullAuditable;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static ir.rahgozin.loan.retail.infrastructure.constants.TableConstant.LR_CONDITION_TEMPLATE_PRODUCT;

@Getter
@Setter
@Entity
@Table(name = TableConstant.LR_CONDITION_TEMPLATE)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConditionTemplate extends BaseFullAuditable {
    static final long serialVersionUID = 1418273228798736535L;

    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "LR_CONDITION_TEMPLATE_SEQUENCE", allocationSize = 1)
    @Column(updatable = false, nullable = false)
    @Id
    Long id;

    @Column(name = "CODE", nullable = false)
    String code;

    @Column(name = "TITLE")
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
        name = LR_CONDITION_TEMPLATE_PRODUCT,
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
        GRAY_LIST_FIRST_STEP(1),
        GRAY_LIST_NEXT_STEP(1),
        WHITE_LIST_FIRST_STEP(1),
        WHITE_LIST_NEXT_STEP(1),
        BLOCK_USER(1),
        BLOCK_LOAN(1),
        /*Loan Application State*/
        WAITING_FOR_INQUIRY(1),
        WAITING_FOR_SIGN(1),
        INQUIRY_EXPIRED(1),
        INQUIRY_REJECTED(1),
        WAITING_FOR_ESTABLISH(1),
        EXTERNAL_INQUIRY_FAILED(1),
        // Guarantor Based State
        WAITING_FOR_ADD_GUARANTOR(1),
        NOT_APPROVED_AND_ROLLED_BACK_TO_WAITING_FOR_ADD_GUARANTOR(1),
        WAITING_FOR_GUARANTOR_APPROVE(1),

        //****Guarantee side states****
        GUARANTEE_WAITING_FOR_APPROVE(2),
        GUARANTEE_WAITING_FOR_OTHER_APPROVE(2),
        GUARANTEE_WAITING_FOR_INQUIRY(2);

        final int value;

        State(int i) {
            this.value = i;
        }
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

    public List<State> getSupportedStatesInGuaranteePage() {
        return Arrays.stream(State.values()).filter(state1 -> state1.value == 2).toList();
    }

    public List<State> getSupportedStatesInConditionPage() {
        return Arrays.stream(State.values()).filter(state1 -> state1.value == 1).toList();
    }
}