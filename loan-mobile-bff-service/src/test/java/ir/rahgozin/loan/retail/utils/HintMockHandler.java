package ir.rahgozin.loan.retail.utils;

import ir.rahgozin.loan.retail.model.enumuration.AlertLevelEnum;
import ir.rahgozin.loan.retail.model.enumuration.HintKey;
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
        hint.setKey(HintKey.HOME_PAGE);
        hint.setPage(Hint.Page.HOME_PAGE);
        hint.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint.setType(HintTypeEnum.HOME_PAGE);
        hint.setMessage("test");
        hint.setAlertLevel(AlertLevelEnum.INFO);
        hint.setPosition(HintPositionEnum.GENERAL);
        hint.setPlaceHolders("test");
        hintList.add(hint);

        Hint hint2 = new Hint();
        hint2.setId(1L);
        hint2.setKey(HintKey.CREDIT_STATE_CURRENT_STATE_PASS);
        hint2.setPage(Hint.Page.CREDIT_STATE);
        hint2.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint2.setType(HintTypeEnum.CREDIT_STATE_CURRENT_STATE_PASS);
        hint2.setMessage("test");
        hint2.setAlertLevel(AlertLevelEnum.INFO);
        hint2.setPosition(HintPositionEnum.GENERAL);
        hint2.setPlaceHolders("test");
        hintList.add(hint2);

        Hint hint3 = new Hint();
        hint3.setId(1L);
        hint3.setKey(HintKey.CREDIT_STATE_COMPLETED);
        hint3.setPage(Hint.Page.CREDIT_STATE);
        hint3.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint3.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint3.setMessage("test");
        hint3.setAlertLevel(AlertLevelEnum.INFO);
        hint3.setPosition(HintPositionEnum.GENERAL);
        hint3.setPlaceHolders("test");
        hintList.add(hint3);

        Hint hint4 = new Hint();
        hint4.setId(1L);
        hint4.setKey(HintKey.CREDIT_STATE_CURRENT_STATE_NOT_PASS);
        hint4.setPage(Hint.Page.CREDIT_STATE);
        hint4.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint4.setType(HintTypeEnum.CREDIT_STATE_CURRENT_STATE_NOT_PASS);
        hint4.setMessage("test");
        hint4.setAlertLevel(AlertLevelEnum.INFO);
        hint4.setPosition(HintPositionEnum.GENERAL);
        hint4.setPlaceHolders("test");
        hintList.add(hint4);

        Hint hint5 = new Hint();
        hint5.setId(1L);
        hint5.setKey(HintKey.WAITING_FOR_ESTABLISH);
        hint5.setPage(Hint.Page.CONDITION_PAGE);
        hint5.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint5.setType(HintTypeEnum.WAITING_FOR_ESTABLISH);
        hint5.setMessage("test");
        hint5.setAlertLevel(AlertLevelEnum.INFO);
        hint5.setPosition(HintPositionEnum.GENERAL);
        hint5.setPlaceHolders("test");
        hintList.add(hint5);

        Hint hint6 = new Hint();
        hint6.setId(6L);
        hint6.setKey(HintKey.PRODUCT_DESC_V1);
        hint6.setPage(Hint.Page.CALCULATOR_PAGE);
        hint6.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint6.setType(HintTypeEnum.PRODUCT_DESC_V1);
        hint6.setMessage("gray list hint test v1");
        hint6.setAlertLevel(AlertLevelEnum.INFO);
        hint6.setPosition(HintPositionEnum.GENERAL);
        hint6.setState(Hint.State.GRAY_LIST);
        hintList.add(hint6);

        Hint hint7 = new Hint();
        hint7.setId(6L);
        hint7.setKey(HintKey.PRODUCT_DESC_V2);
        hint7.setPage(Hint.Page.CALCULATOR_PAGE);
        hint7.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint7.setType(HintTypeEnum.PRODUCT_DESC_V2);
        hint7.setMessage("white list hint test v2");
        hint7.setAlertLevel(AlertLevelEnum.INFO);
        hint7.setPosition(HintPositionEnum.GENERAL);
        hint7.setState(Hint.State.WHITE_LIST);
        hintList.add(hint7);

        Hint hint8 = new Hint();
        hint8.setId(6L);
        hint8.setKey(HintKey.PRODUCT_DESC_V2);
        hint8.setPage(Hint.Page.CALCULATOR_PAGE);
        hint8.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint8.setType(HintTypeEnum.PRODUCT_DESC_V2);
        hint8.setMessage("gray list hint test v2");
        hint8.setAlertLevel(AlertLevelEnum.INFO);
        hint8.setPosition(HintPositionEnum.GENERAL);
        hint8.setState(Hint.State.GRAY_LIST);
        hintList.add(hint8);

        Hint hint9 = new Hint();
        hint9.setId(6L);
        hint9.setKey(HintKey.PRODUCT_DESC_V1);
        hint9.setPage(Hint.Page.CALCULATOR_PAGE);
        hint9.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint9.setType(HintTypeEnum.PRODUCT_DESC_V1);
        hint9.setMessage("white list hint test v1");
        hint9.setAlertLevel(AlertLevelEnum.INFO);
        hint9.setPosition(HintPositionEnum.GENERAL);
        hint9.setState(Hint.State.WHITE_LIST);
        hintList.add(hint9);
        return hintList;
    }
}
