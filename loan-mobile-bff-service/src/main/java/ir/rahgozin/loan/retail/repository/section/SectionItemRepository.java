package ir.rahgozin.loan.retail.repository.section;

import ir.rahgozin.loan.retail.repository.section.entity.SectionItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SectionItemRepository extends JpaRepository<SectionItem, Long> {

}
