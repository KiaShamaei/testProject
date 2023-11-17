package ir.rahgozin.loan.mobilebff.repository.condition;

import ir.rahgozin.loan.mobilebff.entity.condition.ConditionSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConditionSectionRepository extends JpaRepository<ConditionSection, Long> {
}