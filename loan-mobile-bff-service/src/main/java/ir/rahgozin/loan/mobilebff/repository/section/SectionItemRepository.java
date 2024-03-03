package ir.rahgozin.loan.mobilebff.repository.section;

import ir.rahgozin.loan.mobilebff.repository.section.entity.SectionItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SectionItemRepository extends JpaRepository<SectionItem, Long> {

}
