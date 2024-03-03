package ir.rahgozin.loan.mobilebff.repository.section;

import ir.rahgozin.loan.mobilebff.model.enumuration.SectionStatus;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionType;
import ir.rahgozin.loan.mobilebff.repository.section.entity.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SectionRepository extends JpaRepository<Section, Long> {

    List<Section> findAllByStatusAndTypeOrderByPriority(SectionStatus status, SectionType type);

    List<Section> findAllByStatusOrderByPriorityAsc(SectionStatus status);
}
