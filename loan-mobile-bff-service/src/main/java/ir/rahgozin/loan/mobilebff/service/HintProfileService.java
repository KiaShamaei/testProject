package ir.rahgozin.loan.mobilebff.service;

import ir.rahgozin.loan.mobilebff.model.entity.Hint;
import ir.rahgozin.loan.mobilebff.model.enumuration.HintPlaceHoldersEnum;

import java.util.List;

public interface HintProfileService {

    List<HintPlaceHoldersEnum> getHintParameters(Hint hint);

    List<Hint> getHints(Long id);
}
