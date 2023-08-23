package ir.rahgozin.loan.mobilebff.repository;

import ir.rahgozin.loan.mobilebff.model.entity.SectionItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SectionItemRepository extends JpaRepository<SectionItem, Long> {

}
