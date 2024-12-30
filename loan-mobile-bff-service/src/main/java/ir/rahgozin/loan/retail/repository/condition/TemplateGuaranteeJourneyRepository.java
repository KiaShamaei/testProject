package ir.rahgozin.loan.retail.repository.condition;

import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplateGuaranteeJourney;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.annotation.Nullable;
import java.util.List;

@Repository
public interface TemplateGuaranteeJourneyRepository extends JpaRepository<ConditionTemplateGuaranteeJourney, Long> {
    List<ConditionTemplateGuaranteeJourney> findByJourneyId(@Nullable Long journeyId);
}