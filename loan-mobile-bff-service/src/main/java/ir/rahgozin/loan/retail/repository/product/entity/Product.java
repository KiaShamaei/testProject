package ir.rahgozin.loan.retail.repository.product.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import ir.rahgozin.loan.retail.infrastructure.constants.TableConstant;
import ir.rahgozin.loan.retail.model.enumuration.LoanLayoutType;
import ir.rahgozin.loan.retail.repository.productproperty.entity.ProductProperty;
import ir.rahgozin.loan.retail.repository.section.entity.SectionItem;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.model.enumuration.GrayListCheckingType;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.NotAudited;

import javax.persistence.*;
import java.io.Serializable;
import java.util.List;
import java.util.Set;

import static ir.rahgozin.loan.retail.infrastructure.constants.TableConstant.LR_CONDITION_TEMPLATE_PRODUCT;

@Getter
@Setter
@Entity
@Table(name = TableConstant.LR_PRODUCT)
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Product implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "PRODUCT_SEQUENCE", allocationSize = 1)
    @Column(updatable = false, nullable = false)
    Long id;

    @Column(name = "CODE", nullable = false, unique = true)
    String code;

    @Column(name = "HINT_PROFILE_ID", nullable = false)
    Long hintProfileId;

    //TODO: rename visibleInLoanList
    @Column(name = "VISIBLE_IN_LOAN_LIST", nullable = false)
    Boolean visibleInLoanList;

    //TODO: rename visibleBanner
    @Column(name = "VISIBLE_BANNER", nullable = false)
    Boolean visibleBanner;

    @Column(name = "INSTALLMENT_LAYOUT_TYPE", nullable = false)
    @Enumerated(EnumType.STRING)
    LoanLayoutType installmentLayoutType;

    @Column(name = "CANCELABLE", nullable = false)
    Boolean cancelable;

    @OneToOne
    @JoinColumn(name = "SECTION_ITEM_ID", referencedColumnName = "id")
    SectionItem sectionItem;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "LR_PRODUCT_PROPERTY",
            joinColumns = @JoinColumn(name = "PRODUCT_ID", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "PROPERTY_ID", referencedColumnName = "id")
    )
    @NotAudited
    List<ProductProperty> properties;

    @Column(name = "MIN_SUPPORTED_VERSION")
    String minSupportedVersion;
    @JsonBackReference
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = LR_CONDITION_TEMPLATE_PRODUCT,
        joinColumns = {@JoinColumn(name = "PRODUCT_ID")},
        inverseJoinColumns = @JoinColumn(name = "CONDITION_TEMPLATE_ID")
    )
    Set<ConditionTemplate> conditionTemplates;

    @Column(name = "GRAY_LIST_CHECKING_TYPE", nullable = false)
    @Enumerated(EnumType.STRING)
    GrayListCheckingType grayListCheckingType = GrayListCheckingType.NONE;

    @Column(name = "ACTION_URI")
    String actionUri;

    @Column(name = "HAS_PRE_INITIATE", nullable = false)
    boolean hasPreInitiate;

    @Column(name = "IS_CREDIT_ENGINE_INQUIRY_REQUIRED", nullable = false)
    boolean isCreditEngineInquiryRequired;

    public boolean isVisibleBanner() {
        return visibleBanner;
    }
    public boolean isVisibleInLoanList() {
        return visibleInLoanList;
    }
}
