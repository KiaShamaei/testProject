package ir.rahgozin.loan.retail.utils.mockhandler;

import ir.rahgozin.loan.retail.model.dto.ActionButton;
import ir.rahgozin.loan.retail.model.dto.ActionButton.LoanActionButtonSize;
import ir.rahgozin.loan.retail.model.dto.ActionButton.LoanActionButtonStyle;
import ir.rahgozin.loan.retail.model.enumuration.HintKey;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection.Code;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplateSection;
import ir.rahgozin.loan.retail.repository.condition.entity.Type;
import ir.rahgozin.loan.retail.service.condition.dto.*;
import ir.rahgozin.loan.retail.service.condition.dto.MarkdownDTO.MarkDownStyle;
import ir.rahgozin.loan.retail.service.condition.dto.OverviewDTO.StepState;
import ir.rahgozin.loan.retail.service.condition.dto.OverviewDTO.StepStatus;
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
        conditionSection1.setCode(Code.GENERAL);
        conditionSection1.setId(81L);
        conditionSection1.setContent("{\"explanation\": \"Test Explanation\", \"sectionImage\" : \"Waiting_For_Confirmation\", \"image\" : \"Waiting_For_Confirmation_Big\"  , \"buttonAction\": {\"title\":\"Test Title\", \"size\":\"MEDIUM\",\"style\":\"PRIMARY\",\"absoluteAddress\":\"Test Absolute Address\",\"disabled\":\"false\"}}");
        conditionSection1.setType(Type.LOAN_APPLICATION_PROCESS);
        conditionSection1.setConditionSectionChild(null);
        conditionSection1.setHasPlaceHolder(true);
        section1.setConditionSection(conditionSection1);
        section1.setPriority(1L);
        section1.setVisible(true);

        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(83L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setCode(Code.GENERAL);
        conditionSection2.setId(83L);
        conditionSection2.setContent("""
                {"actionButtons" : [{"title":"Test Title", "size":"MEDIUM","style":"DESTRUCTIVE","absoluteAddress":"Test Absolute Address","disabled":"false"}]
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
        conditionSection3.setCode(Code.GENERAL);

        section3.setConditionSection(conditionSection3);
        section3.setPriority(2L);
        section3.setVisible(true);

        sections.add(section1);
        sections.add(section2);
        sections.add(section3);
        return sections;
    }

    public static List<ConditionTemplateSection> getSectionsForWaitingForInquiry() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection section1 = new ConditionTemplateSection();
        section1.setId(47L);
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setCode(Code.GENERAL);
        conditionSection1.setId(47L);
        conditionSection1.setContent("{\"explanation\": \"Test Explanation\", \"sectionImage\" : \"Investigating_User_Waiting\", \"image\" : \"Investigating_User_Waiting_Big\"  , \"buttonAction\": {\"title\":\"Test Title\", \"size\":\"MEDIUM\",\"style\":\"TERTIARY\",\"absoluteAddress\":\"Test Absolute Address\",\"disabled\":\"false\"}}");
        conditionSection1.setType(Type.LOAN_APPLICATION_PROCESS);
        conditionSection1.setConditionSectionChild(null);
        conditionSection1.setHasPlaceHolder(true);
        section1.setConditionSection(conditionSection1);
        section1.setPriority(1L);
        section1.setVisible(true);

        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(61L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setCode(Code.GENERAL);
        conditionSection2.setId(61L);
        conditionSection2.setContent("{\"actionButtons\" : [{\"title\":\"Test Title\", \"size\":\"MEDIUM\",\"style\":\"PRIMARY\",\"absoluteAddress\":\"Test Absolute Address\",\"disabled\":\"false\"}, {\"title\":\"Test Title\", \"size\":\"MEDIUM\",\"style\":\"DESTRUCTIVE\",\"absoluteAddress\":\"Test Absolute Address\",\"disabled\":\"{{customerProductDetails.cancelLoanDisabled}}\"}]\n" + "}");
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
        conditionSection1.setCode(Code.GENERAL);
        conditionSection1.setId(82L);
        conditionSection1.setContent("{\"explanation\": \"Test Explanation\", \"sectionImage\" : \"Loan_Waiting\", \"image\" : \"Loan_Waiting_Big\"  , \"buttonAction\": null}");
        conditionSection1.setType(Type.LOAN_APPLICATION_PROCESS);
        conditionSection1.setConditionSectionChild(null);
        conditionSection1.setHasPlaceHolder(true);
        section1.setConditionSection(conditionSection1);
        section1.setPriority(1L);
        section1.setVisible(true);

        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(84L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setCode(Code.GENERAL);
        conditionSection2.setId(84L);
        conditionSection2.setContent("""
                {"actionButtons" : [{"title":"Test Title", "size":"MEDIUM","style":"PRIMARY","absoluteAddress":"Test Absolute Address","disabled":"false"},
                  {"title":"Test Title", "size":"MEDIUM","style":"SECONDARY","absoluteAddress":"Test Absolute Address","disabled":"false"}]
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
        conditionSection1.setCode(Code.GENERAL);
        conditionSection1.setId(5L);
        conditionSection1.setContent("{\"actionButtons\" : [{\"title\":\"Test Title\", \"size\":\"MEDIUM\",\"style\":\"PRIMARY\",\"absoluteAddress\":\"Test Absolute Address\",\"disabled\":\"false\"}]\n" + "}");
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
        conditionSection1.setCode(Code.GENERAL);
        conditionSection1.setId(47L);
        conditionSection1.setContent("{\"explanation\": \"Test Explanation\", \"sectionImage\" : \"Investigating_User_Waiting\", \"image\" : \"Investigating_User_Waiting_Big\"  , \"buttonAction\": {\"title\":\"Test Title\", \"size\":\"MEDIUM\",\"style\":\"TERTIARY\",\"absoluteAddress\":\"Test Absolute Address\",\"disabled\":\"false\"}}");
        conditionSection1.setType(Type.LOAN_APPLICATION_PROCESS);
        conditionSection1.setConditionSectionChild(null);
        conditionSection1.setHasPlaceHolder(true);
        section1.setConditionSection(conditionSection1);
        section1.setPriority(1L);
        section1.setVisible(true);

        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(86L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setCode(Code.GENERAL);
        conditionSection2.setId(86L);
        conditionSection2.setContent("""
                {
                  "actionButtons": [
                    {
                      "title": "Test Title 1",
                      "size": "MEDIUM",
                      "style": "PRIMARY",
                      "absoluteAddress": "Test Absolute Address 1",
                      "disabled": "false",
                      "disabledByExternalDecision": "true"
                    },
                    {
                      "title": "Test Title 2",
                      "size": "MEDIUM",
                      "style": "DESTRUCTIVE",
                      "absoluteAddress": "Test Absolute Address 2",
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
        conditionSection1.setCode(Code.GENERAL);
        section1.setConditionSection(conditionSection1);
        section1.setPriority(1L);
        section1.setVisible(true);

        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(2L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setCode(Code.GENERAL);
        conditionSection2.setId(2L);
        conditionSection2.setContent("""
                {
                  "title": "Test Title",
                  "description": "Test Description",
                  "icon": "User_Credit",
                  "buttonAction": {"title":"Button Action Title", "size":"MEDIUM","style":"PRIMARY","absoluteAddress":"Test Absolute Address","disabled":"false"}}""");
        conditionSection2.setType(Type.COMPONENT);
        conditionSection2.setConditionSectionChild(null);
        conditionSection2.setHasPlaceHolder(true);
        section2.setConditionSection(conditionSection2);
        section2.setPriority(2L);
        section2.setVisible(true);


        ConditionTemplateSection section3 = new ConditionTemplateSection();
        section3.setId(3L);
        ConditionSection conditionSection3 = new ConditionSection();
        conditionSection3.setCode(Code.GENERAL);
        conditionSection3.setId(3L);
        conditionSection3.setContent("""
                {
                  "title": "Test Title",
                  "description": "Test Description",
                  "icon": "Loan",
                  "buttonAction": {"title":"Test Title", "size":"SMALL","style":"TERTIARY","absoluteAddress":"Test Absolute Address","disabled":"false"}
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
        conditionSection4.setCode(Code.GENERAL);
        conditionSection4.setId(4L);
        conditionSection4.setContent("""
                {
                  "title": "Test Title",
                  "description": "Test Description",
                  "icon": "Loan_Steps",
                  "buttonAction": {"title":"Test Title", "size":"SMALL","style":"TERTIARY","absoluteAddress": "Test Absolute Address","disabled":"false"}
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
        conditionSection1.setCode(Code.GENERAL);
        section1.setConditionSection(conditionSection1);
        section1.setPriority(1L);
        section1.setVisible(true);

        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(41L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setCode(Code.GENERAL);
        conditionSection2.setId(41L);
        conditionSection2.setContent("""
                {
                  "title": "",
                  "description": "Test Description",
                  "icon": "Loan",
                  "amountTitle" : "{{product.maxAmount}}",
                  "prefixTitle" : "تا ",
                  "buttonAction": {
                    "title": "Test Title",
                    "size": "MEDIUM",
                    "style": "PRIMARY",
                    "absoluteAddress": "Test Absolute Address",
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
        conditionSection3.setCode(Code.GENERAL);
        conditionSection3.setId(23L);
        conditionSection3.setContent("""
                {
                  "title": "Test Title",
                  "description": "Test Description",
                  "icon": "User_Credit",
                  "buttonAction": {"title":"Test Title", "size":"SMALL","style":"TERTIARY","absoluteAddress":"Test Absolute Address","disabled":"false"}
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
        conditionSection4.setCode(Code.GENERAL);
        conditionSection4.setId(43L);
        conditionSection4.setContent("""
                {
                  "title": "Test Title",
                  "description": "Test Description",
                  "icon": "Loan",
                  "buttonAction": {"title":"Test Title", "size":"SMALL","style":"TERTIARY","absoluteAddress":"Test Absolute Address","disabled":"false"}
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
        conditionSection1.setCode(Code.GENERAL);
        conditionSection1.setId(1L);
        conditionSection1.setContent("{\"text\":\"Test Text\",\"style\":\"1\"}'\n");
        conditionSection1.setType(Type.MARKDOWN);
        conditionSection1.setConditionSectionChild(null);
        conditionSection1.setHasPlaceHolder(true);
        return conditionSection1;
    }

    private static ConditionSection getStepsConditionSection() {
        ConditionSection conditionSection3 = new ConditionSection();
        conditionSection3.setCode(Code.GENERAL);
        conditionSection3.setId(24L);
        conditionSection3.setContent("""
                {
                  "loanConditionSteps": [
                    {
                      "title": "Test Title 1",
                      "description": "Test Description 1",
                      "status": "DONE",
                      "name": "GRAY_LIST"
                    },
                    {
                      "title": "Test Title 2",
                      "description": "Test Description 2",
                      "status": "IN_PROGRESS",
                      "name" : "WHITE_LIST"
                    },
                    {
                      "title": "Test Title 3",
                      "description": "Test Description 3",
                      "status": "NOT_INITIATED",
                      "name": "WAITING_FOR_INQUIRY"
                    },
                    {
                      "title": "Test Title 4",
                      "description": "Test Description 4",
                      "status": "NOT_INITIATED",
                      "name": "WAITING_FOR_SIGN"
                    },
                    {
                      "title": "Test Title 5",
                      "description": "Test Description 5",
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
        conditionSection1.setCode(Code.GENERAL);

        section1.setConditionSection(conditionSection1);
        section1.setPriority(2L);
        section1.setVisible(true);

        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(86L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setCode(Code.GENERAL);
        conditionSection2.setId(86L);
        conditionSection2.setContent("""
                {
                  "actionButtons": [
                    {
                      "title": "Test Title 1",
                      "size": "MEDIUM",
                      "style": "PRIMARY",
                      "absoluteAddress": "Test Absolute Address 1",
                      "disabled": "false",
                      "disabledByExternalDecision": "true"
                    },
                    {
                      "title": "Test Title 2",
                      "size": "MEDIUM",
                      "style": "DESTRUCTIVE",
                      "absoluteAddress": "Test Absolute Address 2",
                      "disabled": "{{customerProductDetails.cancelLoanDisabled}}"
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
        conditionSection3.setCode(Code.GENERAL);
        conditionSection3.setId(22L);
        conditionSection3.setContent("{\"explanation\": \"Test Explanation\", \"sectionImage\" : \"Investigating_User_Failed\", \"image\" : \"Investigating_User_Failed_Big\"  , \"buttonAction\": {\"title\":\"Test Title\", \"size\":\"MEDIUM\",\"style\":\"SECONDARY\",\"absoluteAddress\":\"Test Absolute Address\",\"disabled\":\"false\"}}");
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
        actionComponentDTO.setTitle("Test Title");
        actionComponentDTO.setDescription("Test Description");
        actionComponentDTO.setMarkdownDescription("Test Markdown Description");
        actionComponentDTO.setIconPath("User_Credit");
        var buttonAction = new ActionButton();
        buttonAction.setTitle("Test Title");
        buttonAction.setSize(ActionButton.LoanActionButtonSize.SMALL);
        buttonAction.setDisabledByExternalDecision(true);
        buttonAction.setDisabled(false);
        buttonAction.setStyle(ActionButton.LoanActionButtonStyle.TERTIARY);
        buttonAction.setAbsoluteAddress("Test Absolute Address");
        actionComponentDTO.setButtonAction(buttonAction);

        return actionComponentDTO;
    }

    public ApplicationProcessDTO mockApplicationProcessDto() {
        var applicationProcessDTO = new ApplicationProcessDTO();
        applicationProcessDTO.setExplanation("Test Explanation");
        applicationProcessDTO.setImage("test_image");
        applicationProcessDTO.setSectionImage("section_test_image");
        var buttonAction = new ActionButton();
        buttonAction.setTitle("Test Title");
        buttonAction.setSize(ActionButton.LoanActionButtonSize.MEDIUM);
        buttonAction.setDisabledByExternalDecision(true);
        buttonAction.setDisabled(false);
        buttonAction.setStyle(ActionButton.LoanActionButtonStyle.PRIMARY);
        buttonAction.setAbsoluteAddress("Test Absolute Address");
        applicationProcessDTO.setButtonAction(buttonAction);
        return applicationProcessDTO;
    }

    public FooterActionButtonDTO mockFooterActionButton() {
        var footerActionButton = new FooterActionButtonDTO();
        ArrayList<ActionButton> actionButtons = new ArrayList<>();
        ActionButton actionButton1 = new ActionButton();
        actionButton1.setTitle("Test Title 1");
        actionButton1.setSize(LoanActionButtonSize.MEDIUM);
        actionButton1.setStyle(LoanActionButtonStyle.PRIMARY);
        actionButton1.setAbsoluteAddress("Test Absolute Address 1");
        actionButton1.setDisabled(false);
        actionButtons.add(actionButton1);

        ActionButton actionButton2 = new ActionButton();
        actionButton2.setTitle("Test Title 2");
        actionButton2.setSize(LoanActionButtonSize.MEDIUM);
        actionButton2.setStyle(LoanActionButtonStyle.SECONDARY);
        actionButton2.setAbsoluteAddress("Test Absolute Address 2");
        actionButton2.setDisabled(false);
        actionButtons.add(actionButton2);

        footerActionButton.setActionButtons(actionButtons);

        return footerActionButton;
    }

    public MarkdownDTO mockMarkdownDto() {
        MarkdownDTO markdownDTO = new MarkdownDTO();
        markdownDTO.setText("Test Markdown Text");
        markdownDTO.setTitle("Test Markdown Title");
        markdownDTO.setStyle(MarkDownStyle.BORDERED);
        markdownDTO.setTextAlignment(MarkdownDTO.MarkdownTextAlignment.CENTER);

        return markdownDTO;
    }

    public OverviewDTO mockOverviewDTO() {
        OverviewDTO overviewDTO = new OverviewDTO();
        ArrayList<OverviewDTO.LoanConditionStep> loanConditionSteps = new ArrayList<>();
        OverviewDTO.LoanConditionStep step1 = new OverviewDTO.LoanConditionStep();
        step1.setTitle("Test Title 1");
        step1.setDescription("Test Description 1");
        step1.setStatus(StepStatus.DONE);
        step1.setName(StepState.GRAY_LIST);
        loanConditionSteps.add(step1);

        OverviewDTO.LoanConditionStep step2 = new OverviewDTO.LoanConditionStep();
        step2.setTitle("Test Title 1");
        step2.setDescription("Test Description 2");
        step2.setStatus(StepStatus.IN_PROGRESS);
        step2.setName(StepState.WHITE_LIST);
        loanConditionSteps.add(step2);

        OverviewDTO.LoanConditionStep step3 = new OverviewDTO.LoanConditionStep();
        step3.setTitle("Test Title 2");
        step3.setDescription("Test Description 3");
        step3.setStatus(StepStatus.NOT_INITIATED);
        step3.setName(StepState.WAITING_FOR_INQUIRY);
        loanConditionSteps.add(step3);

        OverviewDTO.LoanConditionStep step4 = new OverviewDTO.LoanConditionStep();
        step4.setTitle("Test Title 3");
        step4.setDescription("Test Description 4");
        step4.setStatus(StepStatus.NOT_INITIATED);
        step4.setName(StepState.WAITING_FOR_SIGN);
        loanConditionSteps.add(step4);

        OverviewDTO.LoanConditionStep step5 = new OverviewDTO.LoanConditionStep();
        step5.setTitle("Test Title 4");
        step5.setDescription("Test Description 5");
        step5.setStatus(StepStatus.NOT_INITIATED);
        step5.setName(StepState.WAITING_FOR_ESTABLISH);
        loanConditionSteps.add(step5);

        overviewDTO.setLoanConditionSteps(loanConditionSteps);
        return overviewDTO;
    }

    public CreditStateDTO mockFirstLoanGrayListCreditStateDto() {
        CreditStateDTO creditStateDTO = new CreditStateDTO();
        creditStateDTO.setTitle("وام اول تا سقف %s");
        creditStateDTO.setAvailableAmountDescription("مبلغ محاسبه شده تا امروز");

        ArrayList<ActionButton> actionButtons = new ArrayList<>();
        ActionButton actionButton = new ActionButton();
        actionButton.setTitle("مبلغ بیشتر");
        actionButton.setSize(LoanActionButtonSize.MEDIUM);
        actionButton.setStyle(LoanActionButtonStyle.SECONDARY);
        actionButton.setAbsoluteAddress("Test Absolute Address 2");
        actionButton.setDisabled(false);
        actionButtons.add(actionButton);
        creditStateDTO.setActionButtons(actionButtons);

        return creditStateDTO;
    }

    public CreditStateDTO mockFirstLoanWhiteListCreditStateDto() {
        CreditStateDTO creditStateDTO = new CreditStateDTO();
        creditStateDTO.setTitle("وام اول تا سقف %s");
        creditStateDTO.setAvailableAmountDescription("مبلغ محاسبه شده تا امروز");

        ArrayList<ActionButton> actionButtons = new ArrayList<>();
        ActionButton actionButton1 = new ActionButton();
        actionButton1.setTitle("درخواست");
        actionButton1.setSize(LoanActionButtonSize.MEDIUM);
        actionButton1.setStyle(LoanActionButtonStyle.PRIMARY);
        actionButton1.setAbsoluteAddress("Test Absolute Address 1");
        actionButton1.setDisabled(false);
        actionButtons.add(actionButton1);

        ActionButton actionButton2 = new ActionButton();
        actionButton2.setTitle("مبلغ بیشتر");
        actionButton2.setSize(LoanActionButtonSize.MEDIUM);
        actionButton2.setStyle(LoanActionButtonStyle.SECONDARY);
        actionButton2.setAbsoluteAddress("Test Absolute Address 2");
        actionButton2.setDisabled(false);
        actionButtons.add(actionButton2);
        creditStateDTO.setActionButtons(actionButtons);

        return creditStateDTO;
    }

    public CreditStateDTO mockNextLoanWhiteListCreditStateDto() {
        CreditStateDTO creditStateDTO = new CreditStateDTO();
        creditStateDTO.setTitle("وام تا سقف %s");
        creditStateDTO.setAvailableAmountDescription("مبلغ نهایی وام");

        ArrayList<ActionButton> actionButtons = new ArrayList<>();
        ActionButton actionButton1 = new ActionButton();
        actionButton1.setTitle("درخواست");
        actionButton1.setSize(LoanActionButtonSize.MEDIUM);
        actionButton1.setStyle(LoanActionButtonStyle.PRIMARY);
        actionButton1.setAbsoluteAddress("Test Absolute Address 1");
        actionButton1.setDisabled(false);
        actionButtons.add(actionButton1);

        ActionButton actionButton2 = new ActionButton();
        actionButton2.setTitle("مبلغ بیشتر");
        actionButton2.setSize(LoanActionButtonSize.MEDIUM);
        actionButton2.setStyle(LoanActionButtonStyle.SECONDARY);
        actionButton2.setAbsoluteAddress("Test Absolute Address 2");
        actionButton2.setDisabled(false);
        actionButtons.add(actionButton2);
        creditStateDTO.setActionButtons(actionButtons);

        return creditStateDTO;
    }

    public CreditStateDTO mockBlockCreditStateDto() {
        CreditStateDTO creditStateDTO = new CreditStateDTO();
        creditStateDTO.setTitle("وام تا سقف %s");
        return creditStateDTO;
    }

    public CreditStateDTO mockNextStepLoanGrayListCreditStateDto() {
        CreditStateDTO creditStateDTO = new CreditStateDTO();
        creditStateDTO.setTitle("وام تا سقف %s");
        creditStateDTO.setAvailableAmountDescription("مبلغ نهایی وام");

        ArrayList<ActionButton> actionButtons = new ArrayList<>();
        ActionButton actionButton = new ActionButton();
        actionButton.setTitle("مبلغ بیشتر");
        actionButton.setSize(LoanActionButtonSize.MEDIUM);
        actionButton.setStyle(LoanActionButtonStyle.SECONDARY);
        actionButton.setAbsoluteAddress("Test Absolute Address 2");
        actionButton.setDisabled(false);
        actionButtons.add(actionButton);
        creditStateDTO.setActionButtons(actionButtons);
        return creditStateDTO;
    }

    public List<ConditionTemplateSection> getSectionsForWhiteListFirstStep() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection section1 = new ConditionTemplateSection();
        section1.setId(1L);
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setCode(Code.GENERAL);
        conditionSection1.setType(Type.CREDIT_STATE);
        conditionSection1.setId(1L);
        conditionSection1.setContent("""
                {
                  "title": "وام اول تا سقف %s",
                  "availableAmountDescription": "مبلغ ماسبه شده تا امروز",
                  "actionButtons": [
                    {
                      "title": "درخواست",
                      "size": "MEDIUM",
                      "style": "PRIMARY",
                      "absoluteAddress": "test_absoluteAddress",
                      "disabled": false,
                      "disabledByExternalDecision": false
                    },
                        {
                      "title": "مبالغ بیشتر",
                      "size": "MEDIUM",
                      "style": "SECONDARY",
                      "absoluteAddress": "test_absoluteAddress2",
                      "disabled": false,
                      "disabledByExternalDecision": false
                    }
                  ]
                }""");
        section1.setConditionSection(conditionSection1);
        section1.setPriority(1L);
        section1.setVisible(true);

        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(41L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setCode(Code.GENERAL);
        conditionSection2.setId(41L);
        conditionSection2.setContent("""
                {
                  "title": "",
                  "description": "Test Description",
                  "icon": "Loan",
                  "amountTitle" : "{{product.maxAmount}}",
                  "prefixTitle" : "تا ",
                  "buttonAction": {
                    "title": "Test Title",
                    "size": "MEDIUM",
                    "style": "PRIMARY",
                    "absoluteAddress": "Test Absolute Address",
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
        conditionSection3.setCode(Code.GENERAL);
        conditionSection3.setId(23L);
        conditionSection3.setContent("""
                {
                  "title": "Test Title",
                  "description": "Test Description",
                  "icon": "User_Credit",
                  "buttonAction": {"title":"Test Title", "size":"SMALL","style":"TERTIARY","absoluteAddress":"Test Absolute Address","disabled":"false"}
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
        conditionSection4.setCode(Code.GENERAL);
        conditionSection4.setId(43L);
        conditionSection4.setContent("""
                {
                  "title": "Test Title",
                  "description": "Test Description",
                  "icon": "Loan",
                  "buttonAction": {"title":"Test Title", "size":"SMALL","style":"TERTIARY","absoluteAddress":"Test Absolute Address","disabled":"false"}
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

    public List<ConditionTemplateSection> getSectionsForWhiteListNextStep() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection section1 = new ConditionTemplateSection();
        section1.setId(1L);
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setCode(Code.GENERAL);
        conditionSection1.setType(Type.CREDIT_STATE);
        conditionSection1.setId(1L);
        conditionSection1.setContent("""
                {
                  "title": "وام تا سقف %s",
                  "availableAmountDescription": "مبلغ نهایی وام",
                  "actionButtons": [
                    {
                      "title": "درخواست",
                      "size": "MEDIUM",
                      "style": "PRIMARY",
                      "absoluteAddress": "test_absoluteAddress",
                      "disabled": false,
                      "disabledByExternalDecision": false
                    },
                        {
                      "title": "مبالغ بیشتر",
                      "size": "MEDIUM",
                      "style": "SECONDARY",
                      "absoluteAddress": "test_absoluteAddress2",
                      "disabled": false,
                      "disabledByExternalDecision": false
                    }
                  ]
                }""");
        section1.setConditionSection(conditionSection1);
        section1.setPriority(1L);
        section1.setVisible(true);

        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(41L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setCode(Code.GENERAL);
        conditionSection2.setId(41L);
        conditionSection2.setContent("""
                {
                  "title": "",
                  "description": "Test Description",
                  "icon": "Loan",
                  "amountTitle" : "{{product.maxAmount}}",
                  "prefixTitle" : "تا ",
                  "buttonAction": {
                    "title": "Test Title",
                    "size": "MEDIUM",
                    "style": "PRIMARY",
                    "absoluteAddress": "Test Absolute Address",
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
        conditionSection3.setCode(Code.GENERAL);
        conditionSection3.setId(23L);
        conditionSection3.setContent("""
                {
                  "title": "Test Title",
                  "description": "Test Description",
                  "icon": "User_Credit",
                  "buttonAction": {"title":"Test Title", "size":"SMALL","style":"TERTIARY","absoluteAddress":"Test Absolute Address","disabled":"false"}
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
        conditionSection4.setCode(Code.GENERAL);
        conditionSection4.setId(43L);
        conditionSection4.setContent("""
                {
                  "title": "Test Title",
                  "description": "Test Description",
                  "icon": "Loan",
                  "buttonAction": {"title":"Test Title", "size":"SMALL","style":"TERTIARY","absoluteAddress":"Test Absolute Address","disabled":"false"}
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

    public static List<ConditionTemplateSection> getSectionsForGrayListFirstStep() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection section1 = new ConditionTemplateSection();
        section1.setId(1L);
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setCode(Code.GENERAL);
        conditionSection1.setType(Type.CREDIT_STATE);
        conditionSection1.setId(1L);
        conditionSection1.setContent("""
                {
                  "title": "وام اول تا سقف %s",
                  "availableAmountDescription": "مبلغ ماسبه شده تا امروز",
                  "actionButtons": [
                    {
                      "title": "مبالغ بیشتر",
                      "size": "MEDIUM",
                      "style": "SECONDARY",
                      "absoluteAddress": "test_absoluteAddress2",
                      "disabled": false,
                      "disabledByExternalDecision": false
                    }
                  ]
                }""");
        section1.setConditionSection(conditionSection1);
        section1.setPriority(1L);
        section1.setVisible(true);

        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(41L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setCode(Code.GENERAL);
        conditionSection2.setId(41L);
        conditionSection2.setContent("""
                {
                  "title": "",
                  "description": "Test Description",
                  "icon": "Loan",
                  "amountTitle" : "{{product.maxAmount}}",
                  "prefixTitle" : "تا ",
                  "buttonAction": {
                    "title": "Test Title",
                    "size": "MEDIUM",
                    "style": "PRIMARY",
                    "absoluteAddress": "Test Absolute Address",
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
        conditionSection3.setCode(Code.GENERAL);
        conditionSection3.setId(23L);
        conditionSection3.setContent("""
                {
                  "title": "Test Title",
                  "description": "Test Description",
                  "icon": "User_Credit",
                  "buttonAction": {"title":"Test Title", "size":"SMALL","style":"TERTIARY","absoluteAddress":"Test Absolute Address","disabled":"false"}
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
        conditionSection4.setCode(Code.GENERAL);
        conditionSection4.setId(43L);
        conditionSection4.setContent("""
                {
                  "title": "Test Title",
                  "description": "Test Description",
                  "icon": "Loan",
                  "buttonAction": {"title":"Test Title", "size":"SMALL","style":"TERTIARY","absoluteAddress":"Test Absolute Address","disabled":"false"}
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

    public List<ConditionTemplateSection> getSectionsForBlock() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection section1 = new ConditionTemplateSection();
        section1.setId(1L);
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setCode(Code.GENERAL);
        conditionSection1.setType(Type.CREDIT_STATE);
        conditionSection1.setId(1L);
        conditionSection1.setContent("""
                {
                  "title": "وام تا سقف %s"
                }""");
        section1.setConditionSection(conditionSection1);
        section1.setPriority(1L);
        section1.setVisible(true);
        sections.add(section1);
        return sections;
    }

    public ConditionSection mockConditionSection(Code code) {
        ConditionSection conditionSection = new ConditionSection();
        conditionSection.setId(0L);
        conditionSection.setContent("""
                {
                  "title": "Test title,
                  "description": "Test Description",
                  "icon": "Loan",
                  "buttonAction": {"title":"محاسبه گر وام", "size":"SMALL","style":"TERTIARY","absoluteAddress":"blubank://app/navigate?page=loan/condition/sections/loan-calculator&product_id={{product.code}}&minimum_amount={a}&maximum_amount={b}&currency_code=IRR","disabled":"false"}
                  }""");
        conditionSection.setType(Type.COMPONENT);
        conditionSection.setCode(code);
        conditionSection.setHasPlaceHolder(false);
        return conditionSection;
    }

    public ActionComponentDTO mockCalculatorActionComponentDTO() {
        var actionComponentDTO = new ActionComponentDTO();
        actionComponentDTO.setTitle("Test Title");
        actionComponentDTO.setDescription("Test Description");
        actionComponentDTO.setMarkdownDescription("Test Markdown Description");
        actionComponentDTO.setIconPath("test-icon");
        var buttonAction = new ActionButton();
        buttonAction.setTitle("Test Title");
        buttonAction.setSize(LoanActionButtonSize.MEDIUM);
        buttonAction.setDisabledByExternalDecision(true);
        buttonAction.setDisabled(false);
        buttonAction.setStyle(ActionButton.LoanActionButtonStyle.TERTIARY);
        buttonAction.setAbsoluteAddress("blubank://app/navigate?page=loan/application/initiate&product_id={{product.code}}&minimum_amount={}&maximum_amount={}&currency_code=IRR");
        actionComponentDTO.setButtonAction(buttonAction);

        return actionComponentDTO;
    }

    public ActionComponentDTO mockActionComponentDTOWithoutButton() {
        var actionComponentDTO = new ActionComponentDTO();
        actionComponentDTO.setTitle("Test Title");
        actionComponentDTO.setDescription("Test Description");
        actionComponentDTO.setMarkdownDescription("Test Markdown Description");
        actionComponentDTO.setIconPath("test-icon");
        return actionComponentDTO;
    }

    public static List<ConditionTemplateSection> mockExternalInquiryFailedTemplateSection() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection section = new ConditionTemplateSection();
        section.setId(1L);
        ConditionSection conditionSection = new ConditionSection();
        conditionSection.setCode(Code.GENERAL);
        conditionSection.setType(Type.FAILURE_STATE);
        conditionSection.setId(1L);
        conditionSection.setContent("""
                {
                  "title": "Failure state",
                  "description": "A test for failure state",
                  "illustrationImage": "test-image",
                  "action": {
                    "title": "Reload",
                    "size": "MEDIUM",
                    "style": "PRIMARY",
                    "absoluteAddress": "test address",
                    "disabled": false,
                    "disabledByExternalDecision": false
                  }
                }
                """);
        section.setConditionSection(conditionSection);
        section.setPriority(1L);
        section.setVisible(true);
        sections.add(section);
        return sections;
    }

    public GuarantorComponentDTO mockGuarantorComponentDTO() {
        var guarantorComponentDTO = new GuarantorComponentDTO();
        guarantorComponentDTO.setTitle("guarantors");
        ArrayList<ActionButton> actionButtons = new ArrayList<>();
        ActionButton actionButton = new ActionButton();
        actionButton.setTitle("register guarantors");
        actionButton.setSize(LoanActionButtonSize.MEDIUM);
        actionButton.setStyle(LoanActionButtonStyle.PRIMARY);
        actionButton.setAbsoluteAddress("action://loan/application/guarantor/register?application_id={{loanApplication.loanApplicationReference}}");
        actionButton.setDisabled(false);
        actionButton.setDisabledByExternalDecision(false);

        actionButtons.add(actionButton);
        guarantorComponentDTO.setActionButtons(actionButtons);

        return guarantorComponentDTO;
    }

    public static List<ConditionTemplateSection> mockWaitingForAddGuarantorSections() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection conditionTemplateSection1 = new ConditionTemplateSection();
        conditionTemplateSection1.setId(1L);
        ConditionSection conditionSection1 = mockHintWrapperSection(HintKey.WAITING_FOR_ADD_GUARANTOR);
        conditionTemplateSection1.setVisible(true);
        conditionTemplateSection1.setConditionSection(conditionSection1);
        conditionTemplateSection1.setPriority(1L);
        sections.add(conditionTemplateSection1);

        ConditionTemplateSection conditionTemplateSection2 = new ConditionTemplateSection();
        conditionTemplateSection2.setId(1L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setCode(Code.GENERAL);
        conditionSection2.setType(Type.GUARANTOR_COMPONENT);
        conditionSection2.setId(1L);
        conditionSection2.setContent("""
                {
                  "title": "guarantors",
                  "actionButtons": [
                    {
                      "title": "register guarantors",
                      "size": "MEDIUM",
                      "style": "PRIMARY",
                      "absoluteAddress": "action://loan/application/guarantor/register?application_id={{loanApplication.loanApplicationReference}}",
                      "disabled": false,
                      "disabledByExternalDecision": false
                    }
                  ]
                }
                """);
        conditionTemplateSection2.setConditionSection(conditionSection2);
        conditionTemplateSection2.setPriority(2L);
        conditionTemplateSection2.setVisible(true);
        sections.add(conditionTemplateSection2);

        ConditionTemplateSection conditionTemplateSection3 = new ConditionTemplateSection();
        conditionTemplateSection3.setId(1L);
        ConditionSection conditionSection3 = mockGuarantorSupportOverview();
        conditionTemplateSection3.setConditionSection(conditionSection3);
        conditionTemplateSection3.setPriority(3L);
        conditionTemplateSection3.setVisible(true);
        sections.add(conditionTemplateSection3);
        return sections;
    }

    private static ConditionSection mockHintWrapperSection(HintKey hintKey) {
        ConditionSection conditionSection = new ConditionSection();
        conditionSection.setId(0L);
        conditionSection.setContent(String.format("""
                {
                  "hintKey": "%s"
                }
                """, hintKey));
        conditionSection.setType(Type.HINT_WRAPPER);
        conditionSection.setCode(Code.GENERAL);
        conditionSection.setHasPlaceHolder(false);
        return conditionSection;
    }

    private static ConditionSection mockGuarantorSupportOverview() {
        ConditionSection conditionSection = new ConditionSection();
        conditionSection.setCode(Code.GENERAL);
        conditionSection.setType(Type.OVERVIEW);
        conditionSection.setId(1L);
        conditionSection.setContent("""
                {
                  "loanConditionSteps": [
                    {
                      "title": "فعال شدن وام",
                      "description": "بلو براساس رفتار مالی شما، سقف مبلغ وام را تعیین می‌کند.",
                      "status": "DONE",
                      "name": "GRAY_LIST"
                    },
                    {
                      "title": "درخواست وام",
                      "description": "پس از فعال شدن وام، می‌توانید مبلغ و تعداد اقساط را تعیین کنید.",
                      "status": "IN_PROGRESS",
                      "name": "WHITE_LIST"
                    },
                    {
                      "title": "معرفی ضامن",
                      "description": "به ضامنی با حساب بلو نیاز دارید. بلو رفتار مالی و سابقه بانکی ضامن را بررسی می‌کند.",
                      "status": "NOT_INITIATED",
                      "name": "WAITING_FOR_ADD_GUARANTOR"
                    },
                    {
                      "title": "تایید ضامن",
                      "description": "ضامن باید درخواست شما را تایید کند. همچنین رفتار مالی ضامن باید مورد تایید بلو باشد.",
                      "status": "NOT_INITIATED",
                      "name": "WAITING_FOR_GUARANTOR_APPROVE"
                    },
                    {
                      "title": "استعلام سوابق بانکی وام‌گیرنده و ضامن",
                      "description": "وضعیت چک برگشتی، اقساط معوق و امتیاز اعتباری شما و ضامن، از بانک مرکزی استعلام می‌شود.",
                      "status": "NOT_INITIATED",
                      "name": "WAITING_FOR_INQUIRY"
                    },
                    {
                      "title": "امضای قرارداد وام‌گیرنده و ضامن‌ها",
                      "description": "پس از تایید سامانه‌های بانک مرکزی، ۲۴ ساعت برای امضای قرارداد فرصت هست. پس از امضای قرارداد توسط شما، ضامن هم باید قرارداد را امضا کند.",
                      "status": "NOT_INITIATED",
                      "name": "WAITING_FOR_SIGN"
                    },
                    {
                      "title": "واریز وام",
                      "description": "وام درخواستی اعطا می‌شود.",
                      "status": "NOT_INITIATED",
                      "name": "WAITING_FOR_ESTABLISH"
                    }
                  ]
                }
                """);
        return conditionSection;
    }

    private static ConditionSection mockGuaranteeSupportOverview() {
        ConditionSection conditionSection = new ConditionSection();
        conditionSection.setCode(Code.GENERAL);
        conditionSection.setType(Type.OVERVIEW);
        conditionSection.setId(1L);
        conditionSection.setContent("""
                {
                  "loanConditionSteps": [
                    {
                      "title": "تایید درخواست",
                      "status": "IN_PROGRESS",
                      "name": "WAITING_FOR_APPROVE"
                    },
                    {
                      "title": "در انتظار استعلام",
                      "status": "NOT_INITIATED",
                      "name": "WAITING_FOR_INQUIRY"
                    },
                    {
                      "title": "تایید قرارداد",
                      "status": "NOT_INITIATED",
                      "name": "WAITING_FOR_SIGN"
                    }
                  ]
                }
                """);
        return conditionSection;
    }

    public static HintWrapperDTO mockHintWrapper(HintKey hintKey) {
        HintWrapperDTO hintWrapperDTO = new HintWrapperDTO();
        hintWrapperDTO.setHintKey(hintKey);
        return hintWrapperDTO;
    }

    public CreditStateDTO mockGrayListCreditState() {
        CreditStateDTO creditStateDTO = new CreditStateDTO();
        creditStateDTO.setTitle("وام نقدی تا سقف %s");
        return creditStateDTO;
    }

    public CreditStateDTO mockWhiteListCreditState() {
        CreditStateDTO creditStateDTO = new CreditStateDTO();
        creditStateDTO.setTitle("وام نقدی تا سقف %s");

        ArrayList<ActionButton> actionButtons = new ArrayList<>();
        ActionButton actionButton1 = new ActionButton();
        actionButton1.setTitle("درخواست");
        actionButton1.setSize(LoanActionButtonSize.MEDIUM);
        actionButton1.setStyle(LoanActionButtonStyle.PRIMARY);
        actionButton1.setAbsoluteAddress("Test Absolute Address 1");
        actionButton1.setDisabled(false);
        actionButtons.add(actionButton1);

        creditStateDTO.setActionButtons(actionButtons);
        return creditStateDTO;
    }

    public static List<ConditionTemplateSection> mockWaitingGuarantorApproveSections() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection conditionTemplateSection1 = new ConditionTemplateSection();
        conditionTemplateSection1.setId(1L);
        ConditionSection conditionSection1 = mockHintWrapperSection(HintKey.WAITING_FOR_GUARANTOR_APPROVE);
        conditionTemplateSection1.setVisible(true);
        conditionTemplateSection1.setConditionSection(conditionSection1);
        conditionTemplateSection1.setPriority(1L);
        sections.add(conditionTemplateSection1);

        ConditionTemplateSection conditionTemplateSection2 = new ConditionTemplateSection();
        conditionTemplateSection2.setId(1L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setCode(Code.GENERAL);
        conditionSection2.setType(Type.GUARANTOR_COMPONENT);
        conditionSection2.setId(1L);
        conditionSection2.setContent("""
                {
                  "title": "guarantors"
                }
                """);
        conditionTemplateSection2.setConditionSection(conditionSection2);
        conditionTemplateSection2.setPriority(2L);
        conditionTemplateSection2.setVisible(true);
        sections.add(conditionTemplateSection2);

        ConditionTemplateSection conditionTemplateSection3 = new ConditionTemplateSection();
        conditionTemplateSection3.setId(1L);
        ConditionSection conditionSection3 = mockGuarantorSupportOverview();
        conditionTemplateSection3.setConditionSection(conditionSection3);
        conditionTemplateSection3.setPriority(3L);
        conditionTemplateSection3.setVisible(true);
        sections.add(conditionTemplateSection3);
        return sections;
    }

    public static List<ConditionTemplateSection> mockNotApprovedWaitingForAddGuarantorSections() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection conditionTemplateSection1 = new ConditionTemplateSection();
        conditionTemplateSection1.setId(1L);
        ConditionSection conditionSection1 = mockHintWrapperSection(HintKey.NOT_APPROVED_AND_ROLLED_BACK_TO_WAITING_FOR_ADD_GUARANTOR);
        conditionTemplateSection1.setVisible(true);
        conditionTemplateSection1.setConditionSection(conditionSection1);
        conditionTemplateSection1.setPriority(1L);
        sections.add(conditionTemplateSection1);

        ConditionTemplateSection conditionTemplateSection2 = new ConditionTemplateSection();
        conditionTemplateSection2.setId(1L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setCode(Code.GENERAL);
        conditionSection2.setType(Type.GUARANTOR_COMPONENT);
        conditionSection2.setId(1L);
        conditionSection2.setContent("""
                {
                  "title": "guarantors title",
                  "actionButtons": [
                    {
                      "title": "register guarantor",
                      "size": "MEDIUM",
                      "style": "PRIMARY",
                      "absoluteAddress": "action://toast/display?message=add guarantor",
                      "disabled": true,
                      "disabledByExternalDecision": true
                    }
                  ]
                }""");
        conditionTemplateSection2.setConditionSection(conditionSection2);
        conditionTemplateSection2.setPriority(2L);
        conditionTemplateSection2.setVisible(true);
        sections.add(conditionTemplateSection2);

        ConditionTemplateSection conditionTemplateSection3 = new ConditionTemplateSection();
        conditionTemplateSection3.setId(1L);
        ConditionSection conditionSection3 = mockGuarantorSupportOverview();
        conditionTemplateSection3.setConditionSection(conditionSection3);
        conditionTemplateSection3.setPriority(3L);
        conditionTemplateSection3.setVisible(true);
        sections.add(conditionTemplateSection3);
        return sections;
    }

    public static List<ConditionTemplateSection> getSectionsForGuaranteeWaitingForApprove() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection conditionTemplateSection1 = new ConditionTemplateSection();
        conditionTemplateSection1.setId(1L);
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setId(1L);
        conditionSection1.setContent("""
                {
                  "rows": [
                    {
                      "title": "loan amount",
                      "value": "%s",
                      "placeholders": [
                        {
                          "value": "{{loanGuarantee.loanApplicationInfo.principalAmount}}",
                          "type": "AMOUNT"
                        }
                      ],
                      "style": "BOLD"
                    },
                    {
                      "title": "borrower",
                      "value": "%s",
                      "placeholders": [
                        {
                          "value": "{{loanGuarantee.borrowerCif}}",
                          "type": "CIF"
                        }
                      ]
                    },
                    {
                      "title": "loan terms",
                      "value": "%s month",
                      "placeholders": [
                        {
                          "value": "{{loanGuarantee.loanApplicationInfo.numberOfRepayments}}",
                          "type": "NUMBER"
                        }
                      ]
                    },
                    {
                      "title": "repayment amount",
                      "value": "%s",
                      "placeholders": [
                        {
                          "value": "{{loanGuarantee.loanApplicationInfo.repaymentAmount}}",
                          "type": "AMOUNT"
                        }
                      ]
                    },
                    {
                      "title": "total repayment amount",
                      "value": "%s",
                      "placeholders": [
                        {
                          "value": "{{loanGuarantee.loanApplicationInfo.totalRepaymentAmount}}",
                          "type": "AMOUNT"
                        }
                      ]
                    },
                    {
                      "title": "guarantor count",
                      "value": "%s guarantors",
                      "placeholders": [
                        {
                          "value": "{{loanGuarantee.guarantorDetail.guarantorsCount}}",
                          "type": "NUMBER"
                        }
                      ]
                    }
                  ],
                  "actionButtons": [
                    {
                      "title": "show terms",
                      "size": "UNSPECIFIED",
                      "style": "UNSPECIFIED",
                      "absoluteAddress": "absoluteAddress_0d30a5e014d5",
                      "disabled": false,
                      "disabledByExternalDecision": false
                    }
                  ]
                }
                """);
        conditionSection1.setType(Type.LOAN_DETAIL);
        conditionSection1.setCode(Code.GENERAL);
        conditionSection1.setHasPlaceHolder(true);

        conditionTemplateSection1.setVisible(true);
        conditionTemplateSection1.setConditionSection(conditionSection1);
        conditionTemplateSection1.setPriority(1L);
        sections.add(conditionTemplateSection1);

        ConditionTemplateSection conditionTemplateSection2 = new ConditionTemplateSection();
        conditionTemplateSection2.setId(1L);
        conditionTemplateSection2.setConditionSection(mockGuaranteeSupportOverview());
        conditionTemplateSection2.setPriority(2L);
        conditionTemplateSection2.setVisible(true);
        sections.add(conditionTemplateSection2);

        ConditionTemplateSection conditionTemplateSection3 = new ConditionTemplateSection();
        conditionTemplateSection3.setId(1L);

        conditionTemplateSection3.setConditionSection(mockGuaranteeFooterWithRejectAvailable());
        conditionTemplateSection3.setPriority(3L);
        conditionTemplateSection3.setVisible(true);
        sections.add(conditionTemplateSection3);
        return sections;
    }

    public static List<ConditionTemplateSection> getSectionsForGuaranteeWaitingForOtherApprove() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection conditionTemplateSection1 = new ConditionTemplateSection();
        conditionTemplateSection1.setId(1L);
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setId(1L);
        conditionSection1.setContent("""
                {
                  "text": "وضعیت چک برگشتی، اقساط معوق و امتیاز اعتباری شما و وام‌گیرنده، از بانک مرکزی استعلام می‌شود",
                  "style": "UNSPECIFIED",
                  "imagePath": "Investigating_User_Waiting_Big",
                  "title": "در انتظار استعلام سوابق بانکی"
                }
                """);
        conditionSection1.setType(Type.MARKDOWN); conditionSection1.setCode(Code.GENERAL);
        conditionSection1.setHasPlaceHolder(true);

        conditionTemplateSection1.setVisible(true);
        conditionTemplateSection1.setConditionSection(conditionSection1);
        conditionTemplateSection1.setPriority(1L);
        sections.add(conditionTemplateSection1);

        ConditionTemplateSection conditionTemplateSection2 = new ConditionTemplateSection();
        conditionTemplateSection2.setId(1L);
        conditionTemplateSection2.setConditionSection(mockHintWrapperSection(HintKey.GUARANTEE_WAITING_FOR_OTHER_APPROVE));
        conditionTemplateSection2.setPriority(2L);
        conditionTemplateSection2.setVisible(true);
        sections.add(conditionTemplateSection2);

        ConditionTemplateSection conditionTemplateSection3 = new ConditionTemplateSection();
        conditionTemplateSection3.setId(1L);
        conditionTemplateSection3.setConditionSection(mockGuaranteeSupportOverview());
        conditionTemplateSection3.setPriority(2L);
        conditionTemplateSection3.setVisible(true);
        sections.add(conditionTemplateSection3);

        ConditionTemplateSection conditionTemplateSection4 = new ConditionTemplateSection();
        conditionTemplateSection4.setId(1L);
        conditionTemplateSection4.setConditionSection(mockGuaranteeFooterWithRejectAvailable());

        conditionTemplateSection4.setPriority(3L);
        conditionTemplateSection4.setVisible(true);
        sections.add(conditionTemplateSection4);
        return sections;
    }

    public static ConditionSection mockConditionSection() {
        ConditionSection conditionSection = new ConditionSection();
        conditionSection.setId(0L);
        conditionSection.setContent("""
                {
                  "text": "test",
                  "style": "UNSPECIFIED",
                  "imagePath": "Investigating_User_Waiting_Big",
                  "title": "test title"
                }
                """);
        conditionSection.setType(Type.MARKDOWN);
        conditionSection.setCode(Code.GENERAL);
        conditionSection.setConditionSectionChild(new ConditionSection());
        conditionSection.setHasPlaceHolder(false);
        conditionSection.setVisibleInFrontEnd(true);

        return conditionSection;
    }


    public static List<ConditionTemplateSection> getSectionsForGuaranteeInquiryRejectedGuarantorAndCustomer() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection conditionTemplateSection1 = new ConditionTemplateSection();
        conditionTemplateSection1.setId(1L);
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setId(1L);
        conditionSection1.setContent("""
                {
                  "text": "متاسفانه استعلام بانکی شما از بانک مرکزی تایید نشد. در صورت تمایل مشکل را برطرف کنید و به وام‌گیرنده اطلاع دهید تا دوباره درخواست استعلام دهد",
                  "style": "UNSPECIFIED",
                  "imagePath": "Investigating_User_Failed_Big",
                  "title": "استعلام‌های بانکی وام‌گیرنده و شما رد شده"
                }
                """);
        conditionSection1.setType(Type.MARKDOWN);
        conditionSection1.setCode(Code.GENERAL);
        conditionSection1.setHasPlaceHolder(false);

        conditionTemplateSection1.setVisible(true);
        conditionTemplateSection1.setConditionSection(conditionSection1);
        conditionTemplateSection1.setPriority(1L);
        sections.add(conditionTemplateSection1);

        ConditionTemplateSection conditionTemplateSection2 = new ConditionTemplateSection();
        conditionTemplateSection2.setId(1L);
        conditionTemplateSection2.setConditionSection(mockGuaranteeSupportOverview());
        conditionTemplateSection2.setPriority(2L);
        conditionTemplateSection2.setVisible(true);
        sections.add(conditionTemplateSection2);

        ConditionTemplateSection conditionTemplateSection3 = new ConditionTemplateSection();
        conditionTemplateSection3.setId(1L);
        conditionTemplateSection3.setConditionSection(mockGuaranteeFooterWithRejectAvailable());
        conditionTemplateSection3.setPriority(3L);
        conditionTemplateSection3.setVisible(true);
        sections.add(conditionTemplateSection3);
        return sections;
    }

    public static List<ConditionTemplateSection> getSectionsForGuaranteeInquiryRejectedOtherGuarantorsAndCustomer() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection conditionTemplateSection1 = new ConditionTemplateSection();
        conditionTemplateSection1.setId(1L);
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setId(1L);
        conditionSection1.setContent("""
                {
                  "text": "مشکلی در استعلام‌های بانکی وام‌گیرنده و ضامن دیگر پیش آمده.  وام‌گیرنده باید مشکل را برطرف کند و دوباره درخواست استعلام دهد",
                  "style": "UNSPECIFIED",
                  "imagePath": "Investigating_User_Failed_Big",
                  "title": "استعلام‌های بانکی وام‌گیرنده و ضامن دیگر رد شده"
                }
                """);
        conditionSection1.setType(Type.MARKDOWN);
        conditionSection1.setCode(Code.GENERAL);
        conditionSection1.setHasPlaceHolder(false);

        conditionTemplateSection1.setVisible(true);
        conditionTemplateSection1.setConditionSection(conditionSection1);
        conditionTemplateSection1.setPriority(1L);
        sections.add(conditionTemplateSection1);

        ConditionTemplateSection conditionTemplateSection2 = new ConditionTemplateSection();
        conditionTemplateSection2.setId(1L);
        conditionTemplateSection2.setConditionSection(mockGuaranteeSupportOverview());
        conditionTemplateSection2.setPriority(2L);
        conditionTemplateSection2.setVisible(true);
        sections.add(conditionTemplateSection2);

        ConditionTemplateSection conditionTemplateSection3 = new ConditionTemplateSection();
        conditionTemplateSection3.setId(1L);
        conditionTemplateSection3.setConditionSection(mockGuaranteeFooterWithRejectAvailable());
        conditionTemplateSection3.setPriority(3L);
        conditionTemplateSection3.setVisible(true);
        sections.add(conditionTemplateSection3);
        return sections;
    }

    private static ConditionSection mockGuaranteeFooterWithRejectAvailable() {
        ConditionSection conditionSection = new ConditionSection();
        conditionSection.setId(0L);
        conditionSection.setContent("""
                            {
                             "actionButtons": [
                               {
                                 "title": "بازگشت به صفحه وام",
                                 "size": "MEDIUM",
                                 "style": "PRIMARY",
                                 "absoluteAddress": "blubank://app/navigate?page=loan/main",
                                 "disabled": "false"
                               },
                               {
                                 "title": "رد درخواست",
                                 "size": "MEDIUM",
                                 "style": "DESTRUCTIVE",
                                 "absoluteAddress": "action://loan/application/guarantee/reject",
                                 "disabled": "false"
                               }
                             ]
                           }
                """);
        conditionSection.setType(Type.FOOTER_ACTION_BUTTON);
        conditionSection.setCode(Code.GENERAL);
        conditionSection.setHasPlaceHolder(false);
        return conditionSection;
    }

    public static List<ConditionTemplateSection> getSectionsForGuaranteeInquiryRejectedGuarantorAndCustomerWithPlaceholder() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection conditionTemplateSection1 = new ConditionTemplateSection();
        conditionTemplateSection1.setId(1L);
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setId(1L);
        conditionSection1.setContent("""
                {
                  "text": "متاسفانه به دلیل داشتن %s در شبکه بانکی، استعلام اعتباری شما از سوی بانک مرکزی رد شد. در صورت تمایل مشکل را برطرف کنید و به وام‌گیرنده اطلاع دهید تا دوباره درخواست استعلام دهد",
                  "style": "UNSPECIFIED",
                  "imagePath": "Investigating_User_Failed_Big",
                  "title": "استعلام‌های بانکی وام‌گیرنده و شما رد شده"
                }
                """);
        conditionSection1.setType(Type.MARKDOWN);
        conditionSection1.setCode(Code.GENERAL);
        conditionSection1.setHasPlaceHolder(false);

        conditionTemplateSection1.setVisible(true);
        conditionTemplateSection1.setConditionSection(conditionSection1);
        conditionTemplateSection1.setPriority(1L);
        sections.add(conditionTemplateSection1);

        ConditionTemplateSection conditionTemplateSection2 = new ConditionTemplateSection();
        conditionTemplateSection2.setId(1L);
        conditionTemplateSection2.setConditionSection(mockGuaranteeSupportOverview());
        conditionTemplateSection2.setPriority(2L);
        conditionTemplateSection2.setVisible(true);
        sections.add(conditionTemplateSection2);

        ConditionTemplateSection conditionTemplateSection3 = new ConditionTemplateSection();
        conditionTemplateSection3.setId(1L);
        conditionTemplateSection3.setConditionSection(mockGuaranteeFooterWithRejectAvailable());
        conditionTemplateSection3.setPriority(3L);
        conditionTemplateSection3.setVisible(true);
        sections.add(conditionTemplateSection3);
        return sections;
    }

    public static List<ConditionTemplateSection> getSectionsForGuaranteeWaitingForEstablish() {
        List<ConditionTemplateSection> sections = new ArrayList<>();
        ConditionTemplateSection section1 = new ConditionTemplateSection();
        section1.setId(1L);
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setCode(Code.GENERAL);
        conditionSection1.setType(Type.FAILURE_STATE);
        conditionSection1.setId(1L);
        conditionSection1.setContent("""
                {
                  "title": "شما ضامن این وام شدید",
                  "description": "در انتظار واریز وام برای وام‌گیرنده هستیم",
                  "illustrationImage": "test-image"
                }
                """);
        section1.setConditionSection(conditionSection1);
        section1.setPriority(1L);
        section1.setVisible(true);


        ConditionTemplateSection section2 = new ConditionTemplateSection();
        section2.setId(1L);
        ConditionSection conditionSection2 = new ConditionSection();
        conditionSection2.setCode(Code.GENERAL);
        conditionSection2.setType(Type.FOOTER_ACTION_BUTTON);
        conditionSection2.setId(1L);
        conditionSection2.setContent("""
                            {
                             "actionButtons": [
                               {
                                 "title": "بازگشت به صفحه وام",
                                 "size": "MEDIUM",
                                 "style": "PRIMARY",
                                 "absoluteAddress": "blubank://app/navigate?page=loan/main",
                                 "disabled": "false"
                               }
                             ]
                           }
                """);
        section2.setConditionSection(conditionSection2);
        section2.setPriority(2L);
        section2.setVisible(true);

        sections.add(section1);
        sections.add(section2);
        return sections;
    }
    public static List<ConditionTemplateSection> getSectionsForGuaranteeAfterRolledBack() {
        List<ConditionTemplateSection> conditionTemplateSectionsList = new ArrayList<>();
        ConditionTemplateSection conditionTemplateSection1 = new ConditionTemplateSection();
        conditionTemplateSection1.setId(1L);
        ConditionSection conditionSection1 = new ConditionSection();
        conditionSection1.setCode(Code.GENERAL);
        conditionSection1.setType(Type.MARKDOWN);
        conditionSection1.setId(1L);
        conditionSection1.setContent("""
                {
                  "text": "متاسفانه به دلیل داشتن %s در شبکه بانکی، استعلام اعتباری شما از سوی بانک مرکزی رد شد. در صورت تمایل مشکل را برطرف کنید و به وام‌گیرنده اطلاع دهید تا دوباره درخواست استعلام دهد",
                  "style": "UNSPECIFIED",
                  "imagePath": "Investigating_User_Failed_Big",
                  "title": "استعلام‌های بانکی وام‌گیرنده و شما رد شده"
                }
                """);
        conditionTemplateSection1.setConditionSection(conditionSection1);
        conditionTemplateSection1.setPriority(1L);
        conditionTemplateSection1.setVisible(true);

        ConditionTemplateSection conditionTemplateSection2 = new ConditionTemplateSection();
        conditionTemplateSection2.setId(1L);
        ConditionSection conditionSection2 = mockHintWrapperSection(HintKey.GUARANTEE_ROLLED_BACK_BECAUSE_GUARANTOR_CHANGED_AFTER_INQUIRY);
        conditionTemplateSection2.setConditionSection(conditionSection2);
        conditionTemplateSection2.setPriority(2L);
        conditionTemplateSection2.setVisible(true);

        ConditionTemplateSection conditionTemplateSection3 = new ConditionTemplateSection();
        conditionTemplateSection3.setId(1L);
        ConditionSection conditionSection3 = mockGuaranteeSupportOverview();
        conditionTemplateSection3.setConditionSection(conditionSection3);
        conditionTemplateSection3.setPriority(3L);
        conditionTemplateSection3.setVisible(true);

        ConditionTemplateSection conditionTemplateSectionFooter = new ConditionTemplateSection();
        conditionTemplateSectionFooter.setId(1L);
        ConditionSection conditionSectionFooter = new ConditionSection();
        conditionSectionFooter.setCode(Code.GENERAL);
        conditionSectionFooter.setType(Type.FOOTER_ACTION_BUTTON);
        conditionSectionFooter.setId(1L);
        conditionSectionFooter.setContent("""
                            {
                             "actionButtons": [
                               {
                                 "title": "بازگشت به صفحه وام",
                                 "size": "MEDIUM",
                                 "style": "PRIMARY",
                                 "absoluteAddress": "blubank://app/navigate?page=loan/main",
                                 "disabled": "false"
                               }
                             ]
                           }
                """);

        conditionTemplateSectionFooter.setConditionSection(conditionSectionFooter);
        conditionTemplateSectionFooter.setPriority(4L);
        conditionTemplateSectionFooter.setVisible(true);

        conditionTemplateSectionsList.add(conditionTemplateSection1);
        conditionTemplateSectionsList.add(conditionTemplateSection2);
        conditionTemplateSectionsList.add(conditionTemplateSection3);
        conditionTemplateSectionsList.add(conditionTemplateSectionFooter);

        return conditionTemplateSectionsList;
    }
}
