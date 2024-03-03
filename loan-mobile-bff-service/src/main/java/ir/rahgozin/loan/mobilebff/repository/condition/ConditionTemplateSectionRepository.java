package ir.rahgozin.loan.mobilebff.repository.condition;

import ir.rahgozin.loan.mobilebff.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.mobilebff.repository.condition.entity.ConditionTemplateSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConditionTemplateSectionRepository extends JpaRepository<ConditionTemplateSection, Long> {

    List<ConditionTemplateSection> findByConditionTemplate(@Param("conditionTemplate") ConditionTemplate conditionTemplate);
}