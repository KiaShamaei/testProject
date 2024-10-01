package ir.rahgozin.loan.retail.repository.hint;

import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.repository.hint.entity.HintProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HintProfileRepository extends JpaRepository<HintProfile, Long> {
    List<HintProfile> findDistinctByIdAndHints_PageIn(Long id, List<Hint.Page> pages);
}
