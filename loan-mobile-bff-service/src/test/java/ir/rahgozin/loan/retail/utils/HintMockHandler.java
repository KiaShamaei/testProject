package ir.rahgozin.loan.retail.utils;

import ir.rahgozin.loan.retail.model.enumuration.AlertLevelEnum;
import ir.rahgozin.loan.retail.model.enumuration.HintPositionEnum;
import ir.rahgozin.loan.retail.model.enumuration.HintTypeEnum;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import org.springframework.context.annotation.Profile;

import java.util.ArrayList;
import java.util.List;

@Profile("test")
public class HintMockHandler {
    public List<Hint> mockHintList() {
        List<Hint> hintList = new ArrayList<>();
        Hint hint = new Hint();
        hint.setId(1L);
        hint.setType(HintTypeEnum.HOME_PAGE);
        hint.setMessage("test");
        hint.setAlertLevel(AlertLevelEnum.INFO);
        hint.setPosition(HintPositionEnum.GENERAL);
        hint.setPlaceHolders("test");
        hintList.add(hint);

        Hint hint2 = new Hint();
        hint2.setId(1L);
        hint2.setType(HintTypeEnum.CREDIT_STATE_CURRENT_STATE_PASS);
        hint2.setMessage("test");
        hint2.setAlertLevel(AlertLevelEnum.INFO);
        hint2.setPosition(HintPositionEnum.GENERAL);
        hint2.setPlaceHolders("test");
        hintList.add(hint2);

        Hint hint3 = new Hint();
        hint3.setId(1L);
        hint3.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint3.setMessage("test");
        hint3.setAlertLevel(AlertLevelEnum.INFO);
        hint3.setPosition(HintPositionEnum.GENERAL);
        hint3.setPlaceHolders("test");
        hintList.add(hint3);

        Hint hint4 = new Hint();
        hint4.setId(1L);
        hint4.setType(HintTypeEnum.CREDIT_STATE_CURRENT_STATE_NOT_PASS);
        hint4.setMessage("test");
        hint4.setAlertLevel(AlertLevelEnum.INFO);
        hint4.setPosition(HintPositionEnum.GENERAL);
        hint4.setPlaceHolders("test");
        hintList.add(hint4);

        Hint hint5 = new Hint();
        hint5.setId(1L);
        hint5.setType(HintTypeEnum.WAITING_FOR_ESTABLISH);
        hint5.setMessage("test");
        hint5.setAlertLevel(AlertLevelEnum.INFO);
        hint5.setPosition(HintPositionEnum.GENERAL);
        hint5.setPlaceHolders("test");
        hintList.add(hint5);
        return hintList;
    }
}
