package ir.rahgozin.loan.mobilebff.repository.condition;

import ir.rahgozin.loan.mobilebff.entity.condition.ConditionTemplateSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConditionTemplateSectionRepository extends JpaRepository<ConditionTemplateSection, Long> {
}