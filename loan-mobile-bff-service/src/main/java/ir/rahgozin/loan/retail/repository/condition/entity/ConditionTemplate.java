package ir.rahgozin.loan.retail.repository.condition.entity;

import ir.rahgozin.loan.retail.infrastructure.constants.TableConstant;
import ir.rahgozin.loan.retail.repository.BaseFullAuditable;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.io.Serial;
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
    @Serial
    private static final long serialVersionUID = 1418273228798736535L;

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
    private Set<Product> products;

    public enum Type {
        MAIN,
        BOTTOM_SHEET
    }

    public enum State {
        // Product State
        GRAY_LIST_FIRST_STEP,
        GRAY_LIST_NEXT_STEP,
        WHITE_LIST_FIRST_STEP,
        WHITE_LIST_NEXT_STEP,
        BLOCK_USER,
        BLOCK_LOAN,
        /*Loan Application State*/
        WAITING_FOR_INQUIRY,
        WAITING_FOR_SIGN,
        INQUIRY_EXPIRED, //also used in Guarantor Based State
        INQUIRY_REJECTED, //also used in Guarantor Based State
        WAITING_FOR_ESTABLISH,
        EXTERNAL_INQUIRY_FAILED,
        // Guarantor Based State
        WAITING_FOR_ADD_GUARANTOR,
        NOT_APPROVED_AND_ROLLED_BACK_TO_WAITING_FOR_ADD_GUARANTOR,
        WAITING_FOR_GUARANTOR_APPROVE,

        INQUIRY_REJECTED_CUSTOMER_AND_GUARANTORS,
        INQUIRY_REJECTED_GUARANTORS,

        WAITING_FOR_SIGN_GUARANTORS,
        //****Guarantee side states****
        GUARANTEE_WAITING_FOR_APPROVE,
        GUARANTEE_WAITING_FOR_OTHER_APPROVE,

        GUARANTEE_WAITING_FOR_INQUIRY,

        GUARANTEE_INQUIRY_REJECTED_GUARANTOR,
        GUARANTEE_INQUIRY_REJECTED_GUARANTOR_WITH_PLACEHOLDER,
        GUARANTEE_INQUIRY_REJECTED_GUARANTOR_AND_CUSTOMER_WITH_PLACEHOLDER,
        GUARANTEE_INQUIRY_REJECTED_GUARANTOR_BLACK_LIST,

        GUARANTEE_INQUIRY_REJECTED_CUSTOMER,
        GUARANTEE_INQUIRY_REJECTED_OTHER_GUARANTOR,
        GUARANTEE_INQUIRY_REJECTED_OTHER_GUARANTOR_AND_CUSTOMER,

        GUARANTEE_INQUIRY_REJECTED_GUARANTOR_AND_CUSTOMER,
        GUARANTEE_INQUIRY_REJECTED_GUARANTOR_BLACK_LIST_AND_CUSTOMER,

        GUARANTEE_WAITING_FOR_SIGN_GUARANTOR_AND_CUSTOMER,
        GUARANTEE_WAITING_FOR_SIGN_GUARANTOR,

        GUARANTEE_INQUIRY_EXPIRED,

        GUARANTEE_WAITING_FOR_ESTABLISH,

        GUARANTEE_ROLLED_BACK_BECAUSE_GUARANTOR_CHANGED_AFTER_INQUIRY
        ;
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
        return List.of(State.GRAY_LIST_FIRST_STEP,
            State.GUARANTEE_WAITING_FOR_APPROVE,
            State.GUARANTEE_WAITING_FOR_OTHER_APPROVE,
            State.GUARANTEE_WAITING_FOR_INQUIRY,
            State.GUARANTEE_INQUIRY_REJECTED_GUARANTOR,
            State.GUARANTEE_INQUIRY_REJECTED_GUARANTOR_BLACK_LIST,
            State.GUARANTEE_INQUIRY_REJECTED_CUSTOMER,
            State.GUARANTEE_INQUIRY_REJECTED_OTHER_GUARANTOR,
            State.GUARANTEE_INQUIRY_REJECTED_OTHER_GUARANTOR_AND_CUSTOMER,
            State.GUARANTEE_INQUIRY_REJECTED_GUARANTOR_AND_CUSTOMER,
            State.GUARANTEE_INQUIRY_REJECTED_GUARANTOR_BLACK_LIST_AND_CUSTOMER,
            State.GUARANTEE_INQUIRY_EXPIRED,
            State.GUARANTEE_WAITING_FOR_SIGN_GUARANTOR_AND_CUSTOMER,
            State.GUARANTEE_INQUIRY_REJECTED_GUARANTOR_AND_CUSTOMER_WITH_PLACEHOLDER,
            State.GUARANTEE_INQUIRY_REJECTED_GUARANTOR_WITH_PLACEHOLDER,
            State.GUARANTEE_WAITING_FOR_SIGN_GUARANTOR,
            State.GUARANTEE_WAITING_FOR_ESTABLISH,
            State.GUARANTEE_ROLLED_BACK_BECAUSE_GUARANTOR_CHANGED_AFTER_INQUIRY
            );
    }

    public List<State> getSupportedStatesInConditionPage() {
        return List.of(State.GRAY_LIST_FIRST_STEP,
            State.GRAY_LIST_NEXT_STEP,
            State.WHITE_LIST_FIRST_STEP,
            State.WHITE_LIST_NEXT_STEP,
            State.BLOCK_USER,
            State.BLOCK_LOAN,
            State.WAITING_FOR_INQUIRY,
            State.WAITING_FOR_SIGN,
            State.INQUIRY_EXPIRED,
            State.INQUIRY_REJECTED,
            State.WAITING_FOR_ESTABLISH,
            State.EXTERNAL_INQUIRY_FAILED,
            State.WAITING_FOR_ADD_GUARANTOR,
            State.NOT_APPROVED_AND_ROLLED_BACK_TO_WAITING_FOR_ADD_GUARANTOR,
            State.WAITING_FOR_GUARANTOR_APPROVE,
            State.INQUIRY_REJECTED_CUSTOMER_AND_GUARANTORS,
            State.INQUIRY_REJECTED_GUARANTORS,
            State.WAITING_FOR_SIGN_GUARANTORS
        );
    }
}