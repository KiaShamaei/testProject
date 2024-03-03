package ir.rahgozin.loan.mobilebff.repository.bffconfiguration.banner.entity;


import ir.rahgozin.loan.mobilebff.infrastructure.constants.TableConstant;
import ir.rahgozin.loan.mobilebff.repository.section.entity.SectionItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.io.Serializable;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = TableConstant.BFF_BANNER)
@Entity
public class Banner implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "BFF_BANNER_SEQUENCE", allocationSize = 1)
    Long id;

    @Column(name = "TITLE")
    String title;

    @Column(name = "DEEP_LINK")
    String deepLink;

    @Column(name = "BACKGROUND_TYPE")
    @Enumerated(EnumType.STRING)
    BackgroundType backgroundType;

    @Column(name = "BACKGROUND_VALUE")
    String backgroundValue;

    @Column(name = "ICON_PATH")
    String iconPath;

    @OneToOne
    @JoinColumn(name = "SECTION_ITEM_ID", referencedColumnName = "id")
    SectionItem sectionItem;

    public enum BackgroundType {
        GRADIENT,
        IMAGE
    }
}
