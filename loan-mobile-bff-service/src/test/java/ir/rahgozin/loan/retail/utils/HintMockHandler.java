package ir.rahgozin.loan.retail.utils;

import ir.rahgozin.loan.retail.model.enumuration.AlertLevelEnum;
import ir.rahgozin.loan.retail.model.enumuration.HintPositionEnum;
import ir.rahgozin.loan.retail.model.enumuration.HintTypeEnum;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import org.springframework.context.annotation.Profile;

import java.util.List;

@Profile("test")
public class HintMockHandler {
    public List<Hint> mockHintList() {
        Hint hint = new Hint();
        hint.setId(1L);
        hint.setType(HintTypeEnum.HOME_PAGE);
        hint.setMessage("test");
        hint.setAlertLevel(AlertLevelEnum.INFO);
        hint.setPosition(HintPositionEnum.GENERAL);
        hint.setPlaceHolders("test");
        return List.of(hint);
    }
}
