package ir.rahgozin.loan.mobilebff.service;

import ir.rahgozin.loan.mobilebff.model.entity.Hint;
import ir.rahgozin.loan.mobilebff.model.enumuration.HintParamEnum;

import java.util.List;
import java.util.Set;

public interface HintProfileService {

    List<HintParamEnum> getHintParameters(Hint hint);

    Set<Hint> getHints(Long id);
}
