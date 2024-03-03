package ir.rahgozin.loan.mobilebff.service.hint;

import ir.rahgozin.loan.mobilebff.repository.hint.entity.Hint;
import ir.rahgozin.loan.mobilebff.model.enumuration.HintPlaceHoldersEnum;

import java.util.List;

public interface HintProfileService {

    List<HintPlaceHoldersEnum> getHintParameters(Hint hint);

    List<Hint> getHints(Long id);
}
