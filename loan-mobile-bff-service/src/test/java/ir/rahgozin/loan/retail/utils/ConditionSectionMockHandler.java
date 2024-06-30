package ir.rahgozin.loan.retail.utils;

import ir.rahgozin.loan.retail.service.condition.dto.OverviewDTO.StepState;
import ir.rahgozin.loan.retail.service.condition.dto.OverviewDTO.StepStatus;

import ir.rahgozin.loan.retail.service.condition.dto.*;
import ir.rahgozin.loan.retail.service.condition.dto.MarkdownDTO.MarkDownStyle;

import ir.rahgozin.loan.retail.model.dto.ActionButton.LoanActionButtonSize;
import ir.rahgozin.loan.retail.model.dto.ActionButton.LoanActionButtonStyle;

import ir.rahgozin.loan.retail.model.dto.ActionButton;

import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection.Type;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection;

import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplateSection;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.annotation.Profile;

import java.util.ArrayList;
import java.util.List;

@Profile("test")
public class ConditionSectionMockHandler {
    public List<ConditionTemplateSection> getSectionsForWaitingForSign() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection section1 = new ConditionTemplateSection();
        section1.setId(81L);
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setId(81L);
        conditionSection1.setContent("{\"explanation\": \"پس از تایید قرار داد توسط شما، واریز وام صورت می\u200Cگیرد.\", \"sectionImage\" : \"Waiting_For_Confirmation\", \"image\" : \"Waiting_For_Confirmation_Big\"  , \"buttonAction\": {\"title\":\"مشاهده قرارداد\", \"size\":\"MEDIUM\",\"style\":\"PRIMARY\",\"absoluteAddress\":\"action://loan/application/sign?application_id={{loanApplication.loanApplicationReference}}\",\"disabled\":\"false\"}}");
        conditionSection1.setType(Type.LOAN_APPLICATION_PROCESS);
        conditionSection1.setConditionSectionChild(null);
        conditionSection1.setHasPlaceHolder(true);
        section1.setConditionSection(conditionSection1);
        section1.setPriority(1L);
        section1.setVisible(true);

        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(83L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setId(83L);
        conditionSection2.setContent("""
                {"actionButtons" : [{"title":"لغو درخواست", "size":"MEDIUM","style":"DESTRUCTIVE","absoluteAddress":"action://loan/application/cancel","disabled":"false"}]
                }""");
        conditionSection2.setType(Type.FOOTER_ACTION_BUTTON);
        conditionSection2.setConditionSectionChild(null);
        conditionSection2.setHasPlaceHolder(true);
        section2.setConditionSection(conditionSection2);
        section2.setPriority(3L);
        section2.setVisible(true);

        ConditionTemplateSection section3 = new ConditionTemplateSection();
        section3.setId(24L);
        ConditionSection conditionSection3 = getStepsConditionSection();

        section3.setConditionSection(conditionSection3);
        section3.setPriority(2L);
        section3.setVisible(true);

        sections.add(section1);
        sections.add(section2);
        sections.add(section3);
        return sections;
    }

    public List<ConditionTemplateSection> getSectionsForWaitingForInquiry() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection section1 = new ConditionTemplateSection();
        section1.setId(47L);
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setId(47L);
        conditionSection1.setContent("{\"explanation\": \"در این مرحله استعلام\u200Cهای قانونی، از سامانه\u200Cهای بانک مرکزی بررسی می\u200Cشود.\", \"sectionImage\" : \"Investigating_User_Waiting\", \"image\" : \"Investigating_User_Waiting_Big\"  , \"buttonAction\": {\"title\":\"مشاهده جزییات\", \"size\":\"MEDIUM\",\"style\":\"TERTIARY\",\"absoluteAddress\":\"blubank://app/navigate?page=loan/condition/sections/loan-application-process&product_id={{product.code}}&application_id={{loanApplication.loanApplicationReference}}\",\"disabled\":\"false\"}}");
        conditionSection1.setType(Type.LOAN_APPLICATION_PROCESS);
        conditionSection1.setConditionSectionChild(null);
        conditionSection1.setHasPlaceHolder(true);
        section1.setConditionSection(conditionSection1);
        section1.setPriority(1L);
        section1.setVisible(true);

        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(61L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setId(61L);
        conditionSection2.setContent("{\"actionButtons\" : [{\"title\":\"متوجه شدم\", \"size\":\"MEDIUM\",\"style\":\"PRIMARY\",\"absoluteAddress\":\"action://modal/dismiss\",\"disabled\":\"false\"}, {\"title\":\"لغو درخواست\", \"size\":\"MEDIUM\",\"style\":\"DESTRUCTIVE\",\"absoluteAddress\":\"action://loan/application/cancel\",\"disabled\":\"false\"}]\n" +
                "}");
        conditionSection2.setType(Type.FOOTER_ACTION_BUTTON);
        conditionSection2.setConditionSectionChild(null);
        conditionSection2.setHasPlaceHolder(true);
        section2.setConditionSection(conditionSection2);
        section2.setPriority(3L);
        section2.setVisible(true);

        ConditionTemplateSection section3 = new ConditionTemplateSection();
        section3.setId(24L);
        section3.setConditionSection(getStepsConditionSection());
        section3.setPriority(2L);
        section3.setVisible(true);

        sections.add(section1);
        sections.add(section2);
        sections.add(section3);
        return sections;
    }

    public List<ConditionTemplateSection> getSectionsForWaitingForEstablished() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection section1 = new ConditionTemplateSection();
        section1.setId(82L);
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setId(82L);
        conditionSection1.setContent("{\"explanation\": \"وام شما به زودی واریز می\u200Cشود\", \"sectionImage\" : \"Loan_Waiting\", \"image\" : \"Loan_Waiting_Big\"  , \"buttonAction\": null}");
        conditionSection1.setType(Type.LOAN_APPLICATION_PROCESS);
        conditionSection1.setConditionSectionChild(null);
        conditionSection1.setHasPlaceHolder(true);
        section1.setConditionSection(conditionSection1);
        section1.setPriority(1L);
        section1.setVisible(true);

        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(84L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setId(84L);
        conditionSection2.setContent("""
                {"actionButtons" : [{"title":"متوجه شدم", "size":"MEDIUM","style":"PRIMARY","absoluteAddress":"action://modal/dismiss","disabled":"false"},
                  {"title":"دریافت قرارداد", "size":"MEDIUM","style":"SECONDARY","absoluteAddress":"action://loan/application/contract/download","disabled":"false"}]
                }""");
        conditionSection2.setType(Type.FOOTER_ACTION_BUTTON);
        conditionSection2.setConditionSectionChild(null);
        conditionSection2.setHasPlaceHolder(true);
        section2.setConditionSection(conditionSection2);
        section2.setPriority(3L);
        section2.setVisible(true);

        ConditionTemplateSection section3 = new ConditionTemplateSection();
        section3.setId(24L);
        section3.setConditionSection(getStepsConditionSection());
        section3.setPriority(2L);
        section3.setVisible(true);

        sections.add(section1);
        sections.add(section2);
        sections.add(section3);
        return sections;
    }

    public List<ConditionTemplateSection> getSectionsForGrayListButtonSheet() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection section1 = new ConditionTemplateSection();
        section1.setId(5L);
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setId(5L);
        conditionSection1.setContent("{\"actionButtons\" : [{\"title\":\"متوجه شدم\", \"size\":\"MEDIUM\",\"style\":\"PRIMARY\",\"absoluteAddress\":\"action://modal/dismiss\",\"disabled\":\"false\"}]\n" +
                "}");
        conditionSection1.setType(Type.FOOTER_ACTION_BUTTON);
        conditionSection1.setConditionSectionChild(null);
        conditionSection1.setHasPlaceHolder(true);
        section1.setConditionSection(conditionSection1);
        section1.setPriority(2L);
        section1.setVisible(true);

        ConditionTemplateSection section3 = new ConditionTemplateSection();
        section3.setId(24L);
        section3.setConditionSection(getStepsConditionSection());
        section3.setPriority(1L);
        section3.setVisible(true);

        sections.add(section1);
        sections.add(section3);
        return sections;
    }

    public List<ConditionTemplateSection> getSectionsForInquiryExpired() {
        List<ConditionTemplateSection> sections = new ArrayList<>();

        ConditionTemplateSection section1 = new ConditionTemplateSection();
        section1.setId(47L);
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setId(47L);
        conditionSection1.setContent("{\"explanation\": \"در این مرحله استعلام\u200Cهای قانونی، از سامانه\u200Cهای بانک مرکزی بررسی می\u200Cشود.\", \"sectionImage\" : \"Investigating_User_Waiting\", \"image\" : \"Investigating_User_Waiting_Big\"  , \"buttonAction\": {\"title\":\"مشاهده جزییات\", \"size\":\"MEDIUM\",\"style\":\"TERTIARY\",\"absoluteAddress\":\"blubank://app/navigate?page=loan/condition/sections/loan-application-process&product_id={{product.code}}&application_id={{loanApplication.loanApplicationReference}}\",\"disabled\":\"false\"}}");
        conditionSection1.setType(Type.LOAN_APPLICATION_PROCESS);
        conditionSection1.setConditionSectionChild(null);
        conditionSection1.setHasPlaceHolder(true);
        section1.setConditionSection(conditionSection1);
        section1.setPriority(1L);
        section1.setVisible(true);

        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(86L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setId(86L);
        conditionSection2.setContent("""
                {
                  "actionButtons": [
                    {
                      "title": "استعلام دوباره",
                      "size": "MEDIUM",
                      "style": "PRIMARY",
                      "absoluteAddress": "action://loan/application/re-inquiry",
                      "disabled": "false",
                      "disabledByExternalDecision": "true"
                    },
                    {
                      "title": "لغو درخواست",
                      "size": "MEDIUM",
                      "style": "DESTRUCTIVE",
                      "absoluteAddress": "action://loan/application/cancel",
                      "disabled": "false"
                    }
                  ]
                }""");
        conditionSection2.setType(Type.FOOTER_ACTION_BUTTON);
        conditionSection2.setHasPlaceHolder(true);
        section2.setConditionSection(conditionSection2);
        section2.setPriority(3L);
        section2.setVisible(true);

        ConditionTemplateSection section3 = new ConditionTemplateSection();
        section3.setId(24L);
        section3.setConditionSection(getStepsConditionSection());
        section3.setPriority(1L);
        section3.setVisible(true);

        sections.add(section1);
        sections.add(section2);
        sections.add(section3);
        return sections;
    }

    public List<ConditionTemplateSection> getSectionsForGrayListMain() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection section1 = new ConditionTemplateSection();
        section1.setId(1L);
        ConditionSection conditionSection1 = getMarkDownCondition();
        section1.setConditionSection(conditionSection1);
        section1.setPriority(1L);
        section1.setVisible(true);

        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(2L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setId(2L);
        conditionSection2.setContent("""
                {
                  "title": "وضعیت اعتبار",
                  "description": "در مرحله اول براساس میانگین ماهانه موجودی، و بعد از آن درصورت بازپرداخت منظم و براساس رفتار مالی، اعتبار شما تعیین می\u200Cشود.",
                  "icon": "User_Credit",
                  "buttonAction": {"title":"مشاهده وضعیت", "size":"MEDIUM","style":"PRIMARY","absoluteAddress":"blubank://app/navigate?page=loan/condition/sections/credit-state&product_id={{product.code}}","disabled":"false"}}""");
        conditionSection2.setType(Type.COMPONENT);
        conditionSection2.setConditionSectionChild(null);
        conditionSection2.setHasPlaceHolder(true);
        section2.setConditionSection(conditionSection2);
        section2.setPriority(2L);
        section2.setVisible(true);


        ConditionTemplateSection section3 = new ConditionTemplateSection();
        section3.setId(3L);
        ConditionSection conditionSection3 = new ConditionSection();
        conditionSection3.setId(3L);
        conditionSection3.setContent("""
                {
                  "title": "تا ۴۰۰ میلیون ریال",
                  "description": "وام مرحله اول تا سقف ۱۰ میلیون تومان، و در\u200Cصورت بازپرداخت منظم، وام\u200Cهای بعدی تا ۴۰ میلیون اعطا می\u200Cشود.",
                  "icon": "Loan",
                  "buttonAction": {"title":"محاسبه گر وام", "size":"SMALL","style":"TERTIARY","absoluteAddress":"blubank://app/navigate?page=loan/condition/sections/loan-calculator&product_id={{product.code}}","disabled":"false"}
                  }""");
        conditionSection3.setType(Type.COMPONENT);
        conditionSection3.setConditionSectionChild(null);
        conditionSection3.setHasPlaceHolder(true);
        section3.setConditionSection(conditionSection3);
        section3.setPriority(3L);
        section3.setVisible(true);


        ConditionTemplateSection section4 = new ConditionTemplateSection();
        section4.setId(4L);
        ConditionSection conditionSection4 = new ConditionSection();
        conditionSection4.setId(4L);
        conditionSection4.setContent("""
                {
                  "title": "مراحل دریافت",
                  "description": "بعد از تعیین اعتبار، در کم\u200Cتر از ۵ دقیقه و به\u200Cصورت کاملا آنلاین، وام به حساب شما واریز میشود.",
                  "icon": "Loan_Steps",
                  "buttonAction": {"title":"مشاهده مراحل", "size":"SMALL","style":"TERTIARY","absoluteAddress":"blubank://app/navigate?page=loan/condition/sections&product_id={{product.code}}&child_id={{conditionSection.conditionSectionChild.id}}","disabled":"false"}
                  }""");
        conditionSection4.setType(Type.COMPONENT);
        conditionSection4.setConditionSectionChild(getStepsConditionSection());
        conditionSection4.setHasPlaceHolder(true);
        section4.setConditionSection(conditionSection4);
        section4.setPriority(4L);
        section4.setVisible(true);

        sections.add(section1);
        sections.add(section2);
        sections.add(section4);
        sections.add(section3);
        return sections;
    }

    public List<ConditionTemplateSection> getSectionsForWhiteList() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection section1 = new ConditionTemplateSection();
        section1.setId(1L);
        ConditionSection conditionSection1 = getMarkDownCondition();
        section1.setConditionSection(conditionSection1);
        section1.setPriority(1L);
        section1.setVisible(true);

        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(41L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setId(41L);
        conditionSection2.setContent("""
                {
                  "title": "",
                  "description": "هم اکنون می\u200Cتوانید برای دریافت وام اقدام کنید.",
                  "icon": "Loan",
                  "amountTitle" : "{{product.maxAmount}}",
                  "prefixTitle" : "تا ",
                  "buttonAction": {
                    "title": "درخواست وام",
                    "size": "MEDIUM",
                    "style": "PRIMARY",
                    "absoluteAddress": "blubank://app/navigate?page=loan/application/initiate&product_id={{product.code}}",
                    "disabled": "false"
                  }
                }\s""");
        conditionSection2.setType(Type.COMPONENT);
        conditionSection2.setConditionSectionChild(null);
        conditionSection2.setHasPlaceHolder(true);
        section2.setConditionSection(conditionSection2);
        section2.setPriority(2L);
        section2.setVisible(true);


        ConditionTemplateSection section3 = new ConditionTemplateSection();
        section3.setId(23L);
        ConditionSection conditionSection3 = new ConditionSection();
        conditionSection3.setId(23L);
        conditionSection3.setContent("""
                {
                  "title": "وضعیت اعتبار",
                  "description": "در مرحله اول براساس میانگین ماهانه موجودی، و بعد از آن درصورت بازپرداخت منظم و براساس رفتار مالی، اعتبار شما تعیین می\u200Cشود.",
                  "icon": "User_Credit",
                  "buttonAction": {"title":"مشاهده وضعیت", "size":"SMALL","style":"TERTIARY","absoluteAddress":"blubank://app/navigate?page=loan/condition/sections/credit-state&product_id={{product.id}}","disabled":"false"}
                  }""");
        conditionSection3.setType(Type.COMPONENT);
        conditionSection3.setConditionSectionChild(null);
        conditionSection3.setHasPlaceHolder(true);
        section3.setConditionSection(conditionSection3);
        section3.setPriority(3L);
        section3.setVisible(true);


        ConditionTemplateSection section4 = new ConditionTemplateSection();
        section4.setId(43L);
        ConditionSection conditionSection4 = new ConditionSection();
        conditionSection4.setId(43L);
        conditionSection4.setContent("""
                {
                  "title": "تا ۵۰۰ میلیون ریال",
                  "description": "وام مرحله اول تا سقف ۱۰ میلیون تومان، و در\u200Cصورت بازپرداخت منظم، وام\u200Cهای بعدی تا ۴۰ میلیون اعطا می\u200Cشود.",
                  "icon": "Loan",
                  "buttonAction": {"title":"محاسبه گر وام", "size":"SMALL","style":"TERTIARY","absoluteAddress":"blubank://app/navigate?page=loan/condition/sections/loan-calculator&product_id={{product.code}}","disabled":"false"}
                  }""");
        conditionSection4.setType(Type.COMPONENT);
        conditionSection4.setConditionSectionChild(getStepsConditionSection());
        conditionSection4.setHasPlaceHolder(true);
        section4.setConditionSection(conditionSection4);
        section4.setPriority(4L);
        section4.setVisible(true);


        ConditionTemplateSection section5 = new ConditionTemplateSection();
        section5.setId(24L);
        section5.setConditionSection(getStepsConditionSection());
        section5.setPriority(5L);
        section5.setVisible(true);

        sections.add(section1);
        sections.add(section2);
        sections.add(section4);
        sections.add(section3);
        sections.add(section5);
        return sections;
    }


    private static @NotNull ConditionSection getMarkDownCondition() {
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setId(1L);
        conditionSection1.setContent("{\"text\":\"وام نقدی بلو، **بدون ضامن** و **وثیقه**، **براساس رفتار مالی** به حساب شما واریز می\u200Cشود.\\u0020\\u0020\\u000a[اطلاعات بیشتر…](https://blubank.sb24.ir/)\",\"style\":\"1\"}'\n");
        conditionSection1.setType(Type.MARKDOWN);
        conditionSection1.setConditionSectionChild(null);
        conditionSection1.setHasPlaceHolder(true);
        return conditionSection1;
    }

    private ConditionSection getStepsConditionSection() {
        ConditionSection conditionSection3 = new ConditionSection();
        conditionSection3.setId(24L);
        conditionSection3.setContent("""
                {
                  "loanConditionSteps": [
                    {
                      "title": "فعال شدن وام",
                      "description": "بلو براساس رفتار مالی شما، سقف مبلغ قابل دریافت را تعیین می\u200Cکند.",
                      "status": "DONE",
                      "name": "GRAY_LIST"
                    },
                    {
                      "title": "درخواست وام",
                      "description": "بعد از فعال شدن وام، می\u200Cتوانید برای دریافت وام درخواست بدهید.",
                      "status": "IN_PROGRESS",
                      "name" : "WHITE_LIST"
                    },
                    {
                      "title": "استعلام امتیاز اعتباری",
                      "description": "وضعیت چک برگشتی، اقساط معوق و امتیاز اعتباری شما از سامانه\u200Cهای بانک مرکزی استعلام می\u200Cشود.",
                      "status": "NOT_INITIATED",
                      "name": "WAITING_FOR_INQUIRY"
                    },
                    {
                      "title": "تایید قرارداد",
                      "description": "پس از تایید سامانه\u200Cهای بانک مرکزی، لازم است شرایط و ضوابط وام بلو را تایید کنید.",
                      "status": "NOT_INITIATED",
                      "name": "WAITING_FOR_SIGN"
                    },
                    {
                      "title": "واریز وام",
                      "description": "وام درخواستی اعطا می\u200Cشود.",
                      "status": "NOT_INITIATED",
                      "name": "WAITING_FOR_ESTABLISH"
                    }
                  ]
                }\s""");
        conditionSection3.setType(Type.OVERVIEW);
        conditionSection3.setHasPlaceHolder(true);
        return conditionSection3;
    }

    public List<ConditionTemplateSection> getSectionsForRejectedState() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection section1 = new ConditionTemplateSection();
        section1.setId(24L);
        ConditionSection conditionSection1 = getStepsConditionSection();

        section1.setConditionSection(conditionSection1);
        section1.setPriority(2L);
        section1.setVisible(true);

        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(86L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setId(86L);
        conditionSection2.setContent("""
                {
                  "actionButtons": [
                    {
                      "title": "استعلام دوباره",
                      "size": "MEDIUM",
                      "style": "PRIMARY",
                      "absoluteAddress": "action://loan/application/re-inquiry",
                      "disabled": "false",
                      "disabledByExternalDecision": "true"
                    },
                    {
                      "title": "لغو درخواست",
                      "size": "MEDIUM",
                      "style": "DESTRUCTIVE",
                      "absoluteAddress": "action://loan/application/cancel",
                      "disabled": "false"
                    }
                  ]
                }""");
        conditionSection2.setType(Type.FOOTER_ACTION_BUTTON);
        conditionSection2.setHasPlaceHolder(true);
        section2.setConditionSection(conditionSection2);
        section2.setPriority(3L);
        section2.setVisible(true);

        ConditionTemplateSection section3 = new ConditionTemplateSection();
        section3.setId(22L);
        ConditionSection conditionSection3 = new ConditionSection();
        conditionSection3.setId(22L);
        conditionSection3.setContent("{\"explanation\": \"متاسفانه استعلام سوابق بانکی شما تایید نشد.\", \"sectionImage\" : \"Investigating_User_Failed\", \"image\" : \"Investigating_User_Failed_Big\"  , \"buttonAction\": {\"title\":\"مشاهده جزییات\", \"size\":\"MEDIUM\",\"style\":\"SECONDARY\",\"absoluteAddress\":\"blubank://app/navigate?page=loan/condition/sections/loan-application-process&product_id={{product.code}}&application_id={{loanApplication.loanApplicationReference}}\",\"disabled\":\"false\"}}");
        conditionSection3.setType(Type.LOAN_APPLICATION_PROCESS);
        conditionSection3.setHasPlaceHolder(true);
        section3.setConditionSection(conditionSection3);
        section3.setPriority(3L);
        section3.setVisible(true);


        sections.add(section3);
        sections.add(section2);
        sections.add(section1);
        return sections;
    }

    public ActionComponentDTO mockActionComponentDTO() {
        var actionComponentDTO = new ActionComponentDTO();
        actionComponentDTO.setTitle("وضعیت اعتبار");
        actionComponentDTO.setDescription("در مرحله اول براساس میانگین ماهانه موجودی، و بعد از آن درصورت بازپرداخت منظم و براساس رفتار مالی، اعتبار شما تعیین می\u200Cشود.");
        actionComponentDTO.setIconPath("User_Credit");
        var buttonAction = new ActionButton();
        buttonAction.setTitle("مشاهده وضعیت");
        buttonAction.setSize(ActionButton.LoanActionButtonSize.SMALL);
        buttonAction.setDisabledByExternalDecision(true);
        buttonAction.setDisabled(false);
        buttonAction.setStyle(ActionButton.LoanActionButtonStyle.TERTIARY);
        buttonAction.setAbsoluteAddress("blubank://app/navigate?page=loan/condition/sections/credit-state&product_id={{product.id}}");
        actionComponentDTO.setButtonAction(buttonAction);

        return actionComponentDTO;
    }

    public ApplicationProcessDTO mockApplicationProcessDto() {
        var applicationProcessDTO = new ApplicationProcessDTO();
        applicationProcessDTO.setExplanation("پس از تایید قرار داد توسط شما، واریز وام صورت می\u200Cگیرد.");
        applicationProcessDTO.setImage("test_image");
        applicationProcessDTO.setSectionImage("section_test_image");
        var buttonAction = new ActionButton();
        buttonAction.setTitle("مشاهده وضعیت");
        buttonAction.setSize(ActionButton.LoanActionButtonSize.MEDIUM);
        buttonAction.setDisabledByExternalDecision(true);
        buttonAction.setDisabled(false);
        buttonAction.setStyle(ActionButton.LoanActionButtonStyle.PRIMARY);
        buttonAction.setAbsoluteAddress("action://loan/application/sign?application_id={{loanApplication.loanApplicationReference}}");
        applicationProcessDTO.setButtonAction(buttonAction);
        return applicationProcessDTO;
    }

    public FooterActionButtonDTO mockFooterActionButton() {
        var footerActionButton = new FooterActionButtonDTO();
        ArrayList<ActionButton> actionButtons = new ArrayList<>();
        ActionButton actionButton1 = new ActionButton();
        actionButton1.setTitle("متوجه شدم");
        actionButton1.setSize(LoanActionButtonSize.MEDIUM);
        actionButton1.setStyle(LoanActionButtonStyle.PRIMARY);
        actionButton1.setAbsoluteAddress("action://modal/dismiss");
        actionButton1.setDisabled(false);
        actionButtons.add(actionButton1);

        ActionButton actionButton2 = new ActionButton();
        actionButton2.setTitle("دریافت قرارداد");
        actionButton2.setSize(LoanActionButtonSize.MEDIUM);
        actionButton2.setStyle(LoanActionButtonStyle.SECONDARY);
        actionButton2.setAbsoluteAddress("action://loan/application/contract/download");
        actionButton2.setDisabled(false);
        actionButtons.add(actionButton2);

        footerActionButton.setActionButtons(actionButtons);

        return footerActionButton;
    }

    public MarkdownDTO mockMarkdownDto() {
        MarkdownDTO markdownDTO = new MarkdownDTO();
        markdownDTO.setText("Test Markdown Text");
        markdownDTO.setStyle(MarkDownStyle.BORDERED);

        return markdownDTO;
    }

    public OverviewDTO mockOverviewDTO() {
        OverviewDTO overviewDTO = new OverviewDTO();
        ArrayList<OverviewDTO.LoanConditionStep> loanConditionSteps = new ArrayList<>();
        OverviewDTO.LoanConditionStep step1 = new OverviewDTO.LoanConditionStep();
        step1.setTitle("فعال شدن وام");
        step1.setDescription("بلو براساس رفتار مالی شما، سقف مبلغ قابل دریافت را تعیین می\u200Cکند.");
        step1.setStatus(StepStatus.DONE);
        step1.setName(StepState.GRAY_LIST);
        loanConditionSteps.add(step1);

        OverviewDTO.LoanConditionStep step2 = new OverviewDTO.LoanConditionStep();
        step2.setTitle("درخواست وام");
        step2.setDescription("بعد از فعال شدن وام، می\u200Cتوانید برای دریافت وام درخواست بدهید.");
        step2.setStatus(StepStatus.IN_PROGRESS);
        step2.setName(StepState.WHITE_LIST);
        loanConditionSteps.add(step2);

        OverviewDTO.LoanConditionStep step3 = new OverviewDTO.LoanConditionStep();
        step3.setTitle("استعلام امتیاز اعتباری");
        step3.setDescription("وضعیت چک برگشتی، اقساط معوق و امتیاز اعتباری شما از سامانه\u200Cهای بانک مرکزی استعلام می\u200Cشود.");
        step3.setStatus(StepStatus.NOT_INITIATED);
        step3.setName(StepState.WAITING_FOR_INQUIRY);
        loanConditionSteps.add(step3);

        OverviewDTO.LoanConditionStep step4 = new OverviewDTO.LoanConditionStep();
        step4.setTitle("تایید قرارداد");
        step4.setDescription("پس از تایید سامانه\u200Cهای بانک مرکزی، لازم است شرایط و ضوابط وام بلو را تایید کنید.");
        step4.setStatus(StepStatus.NOT_INITIATED);
        step4.setName(StepState.WAITING_FOR_SIGN);
        loanConditionSteps.add(step4);

        OverviewDTO.LoanConditionStep step5 = new OverviewDTO.LoanConditionStep();
        step5.setTitle("واریز وام");
        step5.setDescription("وام درخواستی اعطا می\u200Cشود.");
        step5.setStatus(StepStatus.NOT_INITIATED);
        step5.setName(StepState.WAITING_FOR_ESTABLISH);
        loanConditionSteps.add(step5);

        overviewDTO.setLoanConditionSteps(loanConditionSteps);
        return overviewDTO;
    }
}
