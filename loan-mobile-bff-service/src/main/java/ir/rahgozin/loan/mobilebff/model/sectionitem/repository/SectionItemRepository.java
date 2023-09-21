package ir.rahgozin.loan.mobilebff.model.sectionitem.repository;

import ir.rahgozin.loan.mobilebff.model.sectionitem.SectionItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SectionItemRepository extends JpaRepository<SectionItem, Long> {

}
