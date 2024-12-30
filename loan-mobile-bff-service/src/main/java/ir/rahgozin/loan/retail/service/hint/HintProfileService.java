package ir.rahgozin.loan.retail.service.hint;

import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.model.enumuration.HintPlaceHoldersEnum;

import java.util.List;

public interface HintProfileService {

    List<HintPlaceHoldersEnum> getHintParameters(Hint hint);

    List<Hint> getHints(Long id);

    List<Hint> getHintsByPages(Long id, List<Hint.Page> pages);

    List<Hint> getHintsByPages(List<Hint.Page> pages);
}
