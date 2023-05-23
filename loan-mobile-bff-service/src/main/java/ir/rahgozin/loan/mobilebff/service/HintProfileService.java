package ir.rahgozin.loan.mobilebff.service;

import ir.rahgozin.loan.mobilebff.model.entity.Hint;
import ir.rahgozin.loan.mobilebff.model.enumuration.HintPlaceHoldersEnum;

import java.util.List;
import java.util.Set;

public interface HintProfileService {

    List<HintPlaceHoldersEnum> getHintParameters(Hint hint);

    Set<Hint> getHints(Long id);
}
