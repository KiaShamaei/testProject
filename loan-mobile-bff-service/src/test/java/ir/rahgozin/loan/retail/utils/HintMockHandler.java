package ir.rahgozin.loan.retail.utils;

import ir.rahgozin.loan.retail.model.enumuration.*;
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
        hint.setStatus(Hint.HintStatus.ACTIVE);
        hint.setKey(HintKey.HOME_PAGE);
        hint.setPage(Hint.Page.HOME_PAGE);
        hint.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint.setType(HintTypeEnum.HOME_PAGE);
        hint.setMessage("test");
        hint.setAlertLevel(AlertLevelEnum.INFO);
        hint.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint.setPosition(HintPositionEnum.GENERAL);
        hint.setPlaceHolders("test");
        hintList.add(hint);

        Hint hint2 = new Hint();
        hint2.setId(1L);
        hint2.setStatus(Hint.HintStatus.ACTIVE);
        hint2.setKey(HintKey.CREDIT_STATE_CURRENT_STATE_PASS);
        hint2.setPage(Hint.Page.CREDIT_STATE);
        hint2.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint2.setType(HintTypeEnum.CREDIT_STATE_CURRENT_STATE_PASS);
        hint2.setMessage("test");
        hint2.setAlertLevel(AlertLevelEnum.INFO);
        hint2.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint2.setPosition(HintPositionEnum.GENERAL);
        hint2.setPlaceHolders("test");
        hintList.add(hint2);

        Hint hint3 = new Hint();
        hint3.setId(1L);
        hint3.setStatus(Hint.HintStatus.ACTIVE);
        hint3.setKey(HintKey.CREDIT_STATE_COMPLETED);
        hint3.setPage(Hint.Page.CREDIT_STATE);
        hint3.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint3.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint3.setMessage("test");
        hint3.setAlertLevel(AlertLevelEnum.INFO);
        hint3.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint3.setPosition(HintPositionEnum.GENERAL);
        hint3.setPlaceHolders("test");
        hintList.add(hint3);

        Hint hint4 = new Hint();
        hint4.setId(1L);
        hint4.setStatus(Hint.HintStatus.ACTIVE);
        hint4.setKey(HintKey.CREDIT_STATE_CURRENT_STATE_NOT_PASS);
        hint4.setPage(Hint.Page.CREDIT_STATE);
        hint4.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint4.setType(HintTypeEnum.CREDIT_STATE_CURRENT_STATE_NOT_PASS);
        hint4.setMessage("test");
        hint4.setAlertLevel(AlertLevelEnum.INFO);
        hint4.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint4.setPosition(HintPositionEnum.GENERAL);
        hint4.setPlaceHolders("test");
        hintList.add(hint4);

        Hint hint5 = new Hint();
        hint5.setId(1L);
        hint5.setStatus(Hint.HintStatus.ACTIVE);
        hint5.setKey(HintKey.WAITING_FOR_ESTABLISH);
        hint5.setPage(Hint.Page.CONDITION_PAGE);
        hint5.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint5.setType(HintTypeEnum.WAITING_FOR_ESTABLISH);
        hint5.setMessage("test");
        hint5.setAlertLevel(AlertLevelEnum.INFO);
        hint5.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint5.setPosition(HintPositionEnum.GENERAL);
        hint5.setPlaceHolders("test");
        hintList.add(hint5);

        Hint hint6 = new Hint();
        hint6.setId(6L);
        hint6.setStatus(Hint.HintStatus.ACTIVE);
        hint6.setKey(HintKey.PRODUCT_DESC_V1);
        hint6.setPage(Hint.Page.CALCULATOR_PAGE);
        hint6.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint6.setType(HintTypeEnum.PRODUCT_DESC_V1);
        hint6.setMessage("gray list hint test v1");
        hint6.setAlertLevel(AlertLevelEnum.INFO);
        hint6.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint6.setPosition(HintPositionEnum.GENERAL);
        hint6.setState(Hint.State.GRAY_LIST);
        hintList.add(hint6);

        Hint hint7 = new Hint();
        hint7.setId(6L);
        hint7.setStatus(Hint.HintStatus.ACTIVE);
        hint7.setKey(HintKey.PRODUCT_DESC_V2);
        hint7.setPage(Hint.Page.CALCULATOR_PAGE);
        hint7.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint7.setType(HintTypeEnum.PRODUCT_DESC_V2);
        hint7.setMessage("white list hint test v2");
        hint7.setAlertLevel(AlertLevelEnum.INFO);
        hint7.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint7.setPosition(HintPositionEnum.GENERAL);
        hint7.setState(Hint.State.WHITE_LIST);
        hintList.add(hint7);

        Hint hint8 = new Hint();
        hint8.setId(6L);
        hint8.setStatus(Hint.HintStatus.ACTIVE);
        hint8.setKey(HintKey.PRODUCT_DESC_V2);
        hint8.setPage(Hint.Page.CALCULATOR_PAGE);
        hint8.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint8.setType(HintTypeEnum.PRODUCT_DESC_V2);
        hint8.setMessage("gray list hint test v2");
        hint8.setAlertLevel(AlertLevelEnum.INFO);
        hint8.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint8.setPosition(HintPositionEnum.GENERAL);
        hint8.setState(Hint.State.GRAY_LIST);
        hintList.add(hint8);

        Hint hint9 = new Hint();
        hint9.setId(6L);
        hint9.setStatus(Hint.HintStatus.ACTIVE);
        hint9.setKey(HintKey.PRODUCT_DESC_V1);
        hint9.setPage(Hint.Page.CALCULATOR_PAGE);
        hint9.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint9.setType(HintTypeEnum.PRODUCT_DESC_V1);
        hint9.setMessage("white list hint test v1");
        hint9.setAlertLevel(AlertLevelEnum.INFO);
        hint9.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint9.setPosition(HintPositionEnum.GENERAL);
        hint9.setState(Hint.State.WHITE_LIST);
        hintList.add(hint9);

        Hint hint10 = new Hint();
        hint10.setId(6L);
        hint10.setStatus(Hint.HintStatus.ACTIVE);
        hint10.setKey(HintKey.BLOCK_BLACK_LIST);
        hint10.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint10.setMessage("white list hint test v1");
        hint10.setAlertLevel(AlertLevelEnum.WARNING);
        hint10.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint10.setPosition(HintPositionEnum.GENERAL);
        hint10.setPositionNumber(1);
        hint10.setPage(Hint.Page.CONDITION_PAGE);
        hint10.setState(Hint.State.GENERAL);
        hintList.add(hint10);

        Hint hint11 = new Hint();
        hint11.setId(6L);
        hint11.setStatus(Hint.HintStatus.ACTIVE);
        hint11.setKey(HintKey.BLOCK_BAD_USER);
        hint11.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint11.setMessage("bad user blocked hint test");
        hint11.setAlertLevel(AlertLevelEnum.WARNING);
        hint11.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint11.setPosition(HintPositionEnum.GENERAL);
        hint11.setPositionNumber(1);
        hint11.setPage(Hint.Page.CONDITION_PAGE);
        hint11.setState(Hint.State.GENERAL);
        hintList.add(hint11);

        Hint hint12 = new Hint();
        hint12.setId(6L);
        hint12.setStatus(Hint.HintStatus.ACTIVE);
        hint12.setKey(HintKey.BLOCK_IN_PROGRESS_LOAN);
        hint12.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint12.setMessage("in progress blocked hint test");
        hint12.setAlertLevel(AlertLevelEnum.WARNING);
        hint12.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint12.setPosition(HintPositionEnum.GENERAL);
        hint12.setPositionNumber(1);
        hint12.setPage(Hint.Page.CONDITION_PAGE);
        hint12.setState(Hint.State.GENERAL);
        hintList.add(hint12);

        Hint hint13 = new Hint();
        hint13.setId(6L);
        hint13.setStatus(Hint.HintStatus.ACTIVE);
        hint13.setKey(HintKey.BLOCK_OPEN_LOAN);
        hint13.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint13.setMessage("open loan blocked hint test");
        hint13.setAlertLevel(AlertLevelEnum.WARNING);
        hint13.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint13.setPosition(HintPositionEnum.GENERAL);
        hint13.setPositionNumber(1);
        hint13.setPage(Hint.Page.CONDITION_PAGE);
        hint13.setState(Hint.State.GENERAL);
        hintList.add(hint13);

        Hint hint14 = new Hint();
        hint14.setId(6L);
        hint14.setStatus(Hint.HintStatus.ACTIVE);
        hint14.setKey(HintKey.BLOCK_WHITE_LIST_LOAN);
        hint14.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint14.setMessage("open loan blocked hint test");
        hint14.setAlertLevel(AlertLevelEnum.WARNING);
        hint14.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint14.setPosition(HintPositionEnum.GENERAL);
        hint14.setPositionNumber(1);
        hint14.setPage(Hint.Page.CONDITION_PAGE);
        hint14.setState(Hint.State.GENERAL);
        hintList.add(hint14);

        Hint hint15 = new Hint();
        hint15.setId(6L);
        hint15.setStatus(Hint.HintStatus.ACTIVE);
        hint15.setKey(HintKey.COMPLETED_PENDING_WHITE_LIST);
        hint15.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint15.setMessage("pending whitelist completed hint test");
        hint15.setAlertLevel(AlertLevelEnum.INFO);
        hint15.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint15.setPosition(HintPositionEnum.GENERAL);
        hint15.setPositionNumber(1);
        hint15.setPage(Hint.Page.CONDITION_PAGE);
        hint15.setState(Hint.State.WHITE_LIST);
        hintList.add(hint15);

        Hint hint16 = new Hint();
        hint16.setId(6L);
        hint16.setStatus(Hint.HintStatus.ACTIVE);
        hint16.setKey(HintKey.COMPLETED_STEP_PASS);
        hint16.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint16.setMessage("step pass completed hint test");
        hint16.setAlertLevel(AlertLevelEnum.INFO);
        hint16.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint16.setPosition(HintPositionEnum.GENERAL);
        hint16.setPositionNumber(1);
        hint16.setPage(Hint.Page.CONDITION_PAGE);
        hint16.setState(Hint.State.WHITE_LIST);
        hintList.add(hint16);

        Hint hint17 = new Hint();
        hint17.setId(6L);
        hint17.setStatus(Hint.HintStatus.ACTIVE);
        hint17.setKey(HintKey.COMPLETED_SETTLEMENT_LOAN_BY_GOOD_CUSTOMER);
        hint17.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint17.setMessage("good customer completed hint test");
        hint17.setAlertLevel(AlertLevelEnum.INFO);
        hint17.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint17.setPosition(HintPositionEnum.GENERAL);
        hint17.setPositionNumber(1);
        hint17.setPage(Hint.Page.CONDITION_PAGE);
        hint17.setState(Hint.State.WHITE_LIST);
        hintList.add(hint17);

        Hint hint19 = new Hint();
        hint19.setId(6L);
        hint19.setStatus(Hint.HintStatus.ACTIVE);
        hint19.setKey(HintKey.COMPLETED_VIP);
        hint19.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint19.setMessage("vip completed hint test");
        hint19.setAlertLevel(AlertLevelEnum.INFO);
        hint19.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint19.setPosition(HintPositionEnum.GENERAL);
        hint19.setPositionNumber(1);
        hint19.setPage(Hint.Page.CONDITION_PAGE);
        hint19.setState(Hint.State.WHITE_LIST);
        hintList.add(hint19);

        Hint hint20 = new Hint();
        hint20.setId(6L);
        hint20.setStatus(Hint.HintStatus.ACTIVE);
        hint20.setKey(HintKey.IN_PROGRESS_0_STEP_PASSED_CURRENT_STEP_NOT_PASS);
        hint20.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint20.setMessage("# میانگین ماه جاری: %s\n" +
                "برای دریافت وام، باید میانگین گردش حساب ماهانه شما در ۳ ماه متوالی، حداقل ۳۰ میلیون ریال باشد. تا پایان این ماه فرصت دارید که میانگین خود را به حد نصاب برسانید.");
        hint20.setAlertLevel(AlertLevelEnum.WARNING);
        hint20.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint20.setPosition(HintPositionEnum.GENERAL);
        hint20.setPositionNumber(1);
        hint20.setPage(Hint.Page.CONDITION_PAGE);
        hint20.setState(Hint.State.GRAY_LIST);
        hint20.setPlaceHolders("CREDIT_STATE_CURRENT_STEP_AMOUNT");
        hintList.add(hint20);

        Hint hint21 = new Hint();
        hint21.setId(6L);
        hint21.setStatus(Hint.HintStatus.ACTIVE);
        hint21.setKey(HintKey.IN_PROGRESS_0_STEP_PASSED_CURRENT_STEP_PASS);
        hint21.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint21.setMessage("# میانگین ماه جاری: %s\n" +
                "اگر می\u200Cخواهید حداکثر مبلغ وام را دریافت کنید، می\u200Cتوانید میانگین گردش حساب ماهانه خود را تا پایان ماه سوم، بیشتر کنید.");
        hint21.setAlertLevel(AlertLevelEnum.INFO);
        hint21.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint21.setPosition(HintPositionEnum.GENERAL);
        hint21.setPositionNumber(1);
        hint21.setPage(Hint.Page.CONDITION_PAGE);
        hint21.setState(Hint.State.GRAY_LIST);
        hint21.setPlaceHolders("CREDIT_STATE_CURRENT_STEP_AMOUNT");
        hintList.add(hint21);

        Hint hint22 = new Hint();
        hint22.setId(6L);
        hint22.setStatus(Hint.HintStatus.ACTIVE);
        hint22.setKey(HintKey.IN_PROGRESS_1_STEP_PASSED_CURRENT_STEP_NOT_PASS);
        hint22.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint22.setMessage("# میانگین ماه جاری: %s\n" +
                "میانگین گردش حساب ماهانه شما در ۳ ماه متوالی باید حداقل ۳۰ میلیون ریال باشد. اگر تا پایان این ماه میانگین به حد نصاب نرسد، فرایند از ابتدای ماه بعد دوباره شروع می\u200Cشود.");
        hint22.setAlertLevel(AlertLevelEnum.WARNING);
        hint22.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint22.setPosition(HintPositionEnum.GENERAL);
        hint22.setPositionNumber(1);
        hint22.setPage(Hint.Page.CONDITION_PAGE);
        hint22.setState(Hint.State.GRAY_LIST);
        hint22.setPlaceHolders("CREDIT_STATE_CURRENT_STEP_AMOUNT");
        hintList.add(hint22);

        Hint hint23 = new Hint();
        hint23.setId(6L);
        hint23.setStatus(Hint.HintStatus.ACTIVE);
        hint23.setKey(HintKey.IN_PROGRESS_1_STEP_PASSED_CURRENT_STEP_PASS);
        hint23.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint23.setMessage("# میانگین ماه جاری: %s\n" +
                "اگر می\u200Cخواهید حداکثر مبلغ وام را دریافت کنید، می\u200Cتوانید میانگین گردش حساب ماهانه خود را تا پایان ماه سوم، بیشتر کنید.");
        hint23.setAlertLevel(AlertLevelEnum.INFO);
        hint23.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint23.setPosition(HintPositionEnum.GENERAL);
        hint23.setPositionNumber(1);
        hint23.setPage(Hint.Page.CONDITION_PAGE);
        hint23.setState(Hint.State.GRAY_LIST);
        hint23.setPlaceHolders("CREDIT_STATE_CURRENT_STEP_AMOUNT");
        hintList.add(hint23);

        Hint hint24 = new Hint();
        hint24.setId(6L);
        hint24.setStatus(Hint.HintStatus.ACTIVE);
        hint24.setKey(HintKey.IN_PROGRESS_2_STEP_PASSED_CURRENT_STEP_NOT_PASS);
        hint24.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint24.setMessage("# میانگین ماه جاری: %s\n" +
                "میانگین گردش حساب ماهانه شما در ۳ ماه متوالی باید حداقل ۳۰ میلیون ریال باشد. اگر تا پایان این ماه میانگین به حد نصاب نرسد، فرایند از ابتدای ماه بعد دوباره شروع می\u200Cشود.");
        hint24.setAlertLevel(AlertLevelEnum.DANGER);
        hint24.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint24.setPosition(HintPositionEnum.GENERAL);
        hint24.setPositionNumber(1);
        hint24.setPage(Hint.Page.CONDITION_PAGE);
        hint24.setState(Hint.State.GRAY_LIST);
        hint24.setPlaceHolders("CREDIT_STATE_CURRENT_STEP_AMOUNT");
        hintList.add(hint24);

        Hint hint25 = new Hint();
        hint25.setId(6L);
        hint25.setStatus(Hint.HintStatus.ACTIVE);
        hint25.setKey(HintKey.IN_PROGRESS_2_STEP_PASSED_CURRENT_STEP_PASS);
        hint25.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint25.setMessage("# میانگین ماه جاری: %s\n" +
                "اگر می\u200Cخواهید حداکثر مبلغ وام را دریافت کنید، می\u200Cتوانید میانگین گردش حساب ماهانه خود را تا پایان ماه سوم، بیشتر کنید.");
        hint25.setAlertLevel(AlertLevelEnum.INFO);
        hint25.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint25.setPosition(HintPositionEnum.GENERAL);
        hint25.setPositionNumber(1);
        hint25.setPage(Hint.Page.CONDITION_PAGE);
        hint25.setState(Hint.State.GRAY_LIST);
        hint25.setPlaceHolders("CREDIT_STATE_CURRENT_STEP_AMOUNT");
        hintList.add(hint25);

        Hint hint26 = new Hint();
        hint26.setId(6L);
        hint26.setStatus(Hint.HintStatus.ACTIVE);
        hint26.setKey(HintKey.WAITING_PENDING_WHITE_LIST);
        hint26.setType(HintTypeEnum.CREDIT_STATE_COMPLETED);
        hint26.setMessage("pending whitelist waiting hint test");
        hint26.setAlertLevel(AlertLevelEnum.INFO);
        hint26.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint26.setPosition(HintPositionEnum.GENERAL);
        hint26.setPositionNumber(1);
        hint26.setPage(Hint.Page.CONDITION_PAGE);
        hint26.setState(Hint.State.GRAY_LIST);
        hintList.add(hint26);

        Hint hint27 = new Hint();
        hint27.setId(6L);
        hint27.setStatus(Hint.HintStatus.ACTIVE);
        hint27.setKey(HintKey.CREDIT_STATE_VIP_TITLE);
        hint27.setType(HintTypeEnum.UNSPECIFIED);
        hint27.setMessage("Vip credit state title");
        hint27.setAlertLevel(AlertLevelEnum.INFO);
        hint27.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint27.setPosition(HintPositionEnum.GENERAL);
        hint27.setPositionNumber(1);
        hint27.setPage(Hint.Page.CONDITION_PAGE);
        hint27.setState(Hint.State.WHITE_LIST);
        hintList.add(hint27);

        Hint hint28 = new Hint();
        hint28.setId(6L);
        hint28.setStatus(Hint.HintStatus.ACTIVE);
        hint28.setKey(HintKey.PRE_INITIATE_DESC);
        hint28.setType(HintTypeEnum.UNSPECIFIED);
        hint28.setMessage("Pre-initiate guide");
        hint28.setAlertLevel(AlertLevelEnum.UNSPECIFIED);
        hint28.setMessageAlignment(Hint.MessageAlignment.LEADING);
        hint28.setPosition(HintPositionEnum.UNSPECIFIED);
        hint28.setPositionNumber(1);
        hint28.setPage(Hint.Page.PRE_INITIATE_PAGE);
        hint28.setState(Hint.State.WHITE_LIST);
        hintList.add(hint28);
        return hintList;
    }
}
