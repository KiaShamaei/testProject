package ir.rahgozin.loan.retail.repository.condition;

import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConditionTemplateRepository extends JpaRepository<ConditionTemplate, Long> {

}