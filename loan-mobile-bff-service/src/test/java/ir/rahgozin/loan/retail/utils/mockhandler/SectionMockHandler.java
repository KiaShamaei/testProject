package ir.rahgozin.loan.retail.utils.mockhandler;

import ir.rahgozin.loan.retail.model.enumuration.SectionStatus;
import ir.rahgozin.loan.retail.model.enumuration.SectionType;
import ir.rahgozin.loan.retail.repository.section.entity.Section;
import org.springframework.context.annotation.Profile;

import java.util.ArrayList;
import java.util.List;

@Profile("test")
public class SectionMockHandler {
    public static List<Section> mockActiveSectionList() {
        List<Section> sectionList = new ArrayList<>();
        Section section1 = new Section();
        section1.setId(1L);
        section1.setTitle("section1");
        section1.setType(SectionType.PRIMARY);
        section1.setPriority(1);
        section1.setStatus(SectionStatus.ACTIVE);

        Section section2 = new Section();
        section2.setId(2L);
        section2.setTitle("section2");
        section2.setType(SectionType.SECONDARY);
        section2.setPriority(2);
        section2.setStatus(SectionStatus.ACTIVE);

        sectionList.add(section1);
        sectionList.add(section2);
        return sectionList;
    }
}
