package ir.rahgozin.loan.mobilebff.model.banner;


import ir.rahgozin.loan.mobilebff.constants.TableConstant;
import ir.rahgozin.loan.mobilebff.model.sectionitem.SectionItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = TableConstant.BFF_BANNER)
@Entity
public class Banner {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "BFF_BANNER_SEQUENCE", allocationSize = 1)
    Long id;

    @Column(name = "TITLE")
    String title;

    @Column(name = "DEEP_LINK")
    String deepLink;

    @Column(name = "IMAGE_PATH")
    String imagPath;

    @Column(name = "ICON_PATH")
    String iconPath;

    @OneToOne
    @JoinColumn(name = "SECTION_ITEM_ID", referencedColumnName = "id")
    SectionItem sectionItem;
}
