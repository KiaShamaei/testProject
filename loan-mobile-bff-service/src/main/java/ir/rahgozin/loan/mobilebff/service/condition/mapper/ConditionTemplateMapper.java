package ir.rahgozin.loan.mobilebff.service.condition.mapper;

import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.mobilebff.entity.condition.ConditionTemplate;
import ir.rahgozin.loan.mobilebff.model.dto.LoanActionButton;
import ir.rahgozin.loan.mobilebff.service.condition.dto.*;
import ir.rahgozin.loan.mobilebff.utils.ImageAssetFactory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ValueMapping;
import org.springframework.beans.factory.annotation.Autowired;
import solutions.saman.base.URI;
import solutions.saman.bluebank.*;
import solutions.saman.presentation.ActionButtonSize;
import solutions.saman.presentation.ActionButtonStyle;

import java.util.List;

@Mapper(componentModel = "spring")
public abstract class ConditionTemplateMapper {
    @Autowired
    protected ImageAssetFactory imageAssetFactory;

    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "WAITING_FOR_INQUIRY")
    @ValueMapping(target = "WAITING_FOR_SIGN", source = "WAITING_FOR_SIGN")
    @ValueMapping(target = "INQUIRY_EXPIRED", source = "INQUIRY_EXPIRED")
    @ValueMapping(target = "INQUIRY_REJECTED", source = "INQUIRY_REJECTED")
    @ValueMapping(target = "WAITING_FOR_ESTABLISH", source = "WAITING_FOR_ESTABLISH")
    @ValueMapping(target = MappingConstants.THROW_EXCEPTION, source = MappingConstants.ANY_UNMAPPED)
    public abstract ConditionTemplate.State toTemplateState(GetLoanApplicationDto.Status status);

    @Mapping(source = "button.title", target = "title")
    @Mapping(source = "button.disabled", target = "disabled")
    @Mapping(source = "button.size", target = "size")
    @Mapping(expression = "java(toActionButtonStyle(button.style))", target = "style")
    @Mapping(target = "actionUri", expression = "java(toURI(button.absoluteAddress))")
    public abstract List<solutions.saman.presentation.ActionButton> toLoanActionButtonList(List<LoanActionButton> button);

    @SuppressWarnings({"UnusedDeclaration"})
    public LoanConditionTemplateFooter toFooterActionButton(FooterActionButtonDTO footerActionButtonDTO) {
        List<solutions.saman.presentation.ActionButton> actionButtons = toLoanActionButtonList(footerActionButtonDTO.getActionButtons());
        LoanConditionTemplateFooter.Builder loanConditionTemplateFooterBuilder = LoanConditionTemplateFooter.newBuilder();
        return loanConditionTemplateFooterBuilder.addAllActionButtons(actionButtons).build();
    }

    @SuppressWarnings({"UnusedDeclaration"})
    @Mapping(source = "button.title", target = "title")
    @Mapping(source = "button.disabled", target = "disabled")
    @Mapping(expression = "java(toActionButtonSize(button.getSize()))", target = "size")
    @Mapping(expression = "java(toActionButtonStyle(button.getStyle()))", target = "style")
    @Mapping(target = "actionUri", expression = "java(toURI(button.getAbsoluteAddress()))")
    public abstract solutions.saman.presentation.ActionButton toLoanActionButton(LoanActionButton button);

    @SuppressWarnings({"UnusedDeclaration"})
    public URI toURI(String absoluteAddress) {
        return URI.newBuilder().setAbsoluteString(absoluteAddress).build();
    }

    @SuppressWarnings({"UnusedDeclaration"})
    @ValueMapping(target = "ACTION_BUTTON_STYLE_TEXT", source = "TEXT")
    @ValueMapping(target = "ACTION_BUTTON_STYLE_PRIMARY", source = "PRIMARY")
    @ValueMapping(target = "ACTION_BUTTON_STYLE_SECONDARY", source = "SECONDARY")
    @ValueMapping(target = "ACTION_BUTTON_STYLE_TERTIARY", source = "TERTIARY")
    @ValueMapping(target = "ACTION_BUTTON_STYLE_DESTRUCTIVE", source = "DESTRUCTIVE")
    @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "ACTION_BUTTON_STYLE_UNSPECIFIED")
    public abstract ActionButtonStyle toActionButtonStyle(LoanActionButton.LoanActionButtonStyle loanActionButtonStyle);

    @SuppressWarnings({"UnusedDeclaration"})
    @ValueMapping(target = "ACTION_BUTTON_SIZE_UNSPECIFIED", source = MappingConstants.ANY_UNMAPPED)
    @ValueMapping(target = "ACTION_BUTTON_SIZE_SMALL", source = "SMALL")
    @ValueMapping(target = "ACTION_BUTTON_SIZE_MEDIUM", source = "MEDIUM")
    public abstract ActionButtonSize toActionButtonSize(LoanActionButton.LoanActionButtonSize loanActionButtonSize);

    @SuppressWarnings({"UnusedDeclaration"})
    @Mapping(source = "markdownDTO.text", target = "markdownText")
    @Mapping(expression = "java(toLoanConditionMarkDownStyle(markdownDTO.getStyle()))", target = "style")
    public abstract LoanConditionMarkDown toLoanConditionMarkDown(MarkdownDTO markdownDTO);

    @SuppressWarnings({"UnusedDeclaration"})
    @ValueMapping(target = "LOAN_CONDITION_MARKDOWN_STYLE_UNSPECIFIED", source = "UNSPECIFIED")
    @ValueMapping(target = "LOAN_CONDITION_MARKDOWN_STYLE_BORDERED", source = "BORDERED")
    public abstract LoanConditionMarkDownStyle toLoanConditionMarkDownStyle(MarkdownDTO.MarkDownStyle style);

    @SuppressWarnings({"UnusedDeclaration"})
    public LoanConditionStatusOverview toLoanConditionStatusOverview(OverviewDTO overviewDTO) {
        List<LoanConditionStep> loanConditionSteps = toLoanConditionStep(overviewDTO.getLoanConditionSteps());
        LoanConditionStatusOverview.Builder loanConditionStatusOverview = LoanConditionStatusOverview.newBuilder();
        return loanConditionStatusOverview.addAllSteps(loanConditionSteps).build();
    }

    @SuppressWarnings({"UnusedDeclaration"})
    @Mapping(source = "loanConditionStep.title", target = "title")
    @Mapping(source = "loanConditionStep.description", target = "description")
    @Mapping(expression = "java(toLoanConditionStepStatus(loanConditionStep.getStatus()))", target = "status")
    public abstract List<LoanConditionStep> toLoanConditionStep(List<OverviewDTO.LoanConditionStep> loanConditionStep);

    @SuppressWarnings({"UnusedDeclaration"})
    @ValueMapping(target = "LOAN_CONDITION_STEP_STATUS_UNSPECIFIED", source = "UNSPECIFIED")
    @ValueMapping(target = "LOAN_CONDITION_STEP_STATUS_IN_PROGRESS", source = "IN_PROGRESS")
    @ValueMapping(target = "LOAN_CONDITION_STEP_STATUS_DONE", source = "DONE")
    @ValueMapping(target = "LOAN_CONDITION_STEP_STATUS_NOT_INITIATED", source = "NOT_INITIATED")
    public abstract LoanConditionStepStatus toLoanConditionStepStatus(OverviewDTO.StepStatus status);

    @SuppressWarnings({"UnusedDeclaration"})
    @Mapping(source = "actionComponentDTO.title", target = "title")
    @Mapping(source = "actionComponentDTO.description", target = "description")
    @Mapping(target = "iconImage", expression = "java(imageAssetFactory.generateBannerOrIconImage(bucketName,actionComponentDTO.getIconPath()))")
    @Mapping(expression = "java(toLoanActionButton(actionComponentDTO.getButtonAction()))", target = "action")
    public abstract LoanConditionActionComponent toLoanConditionActionComponent(ActionComponentDTO actionComponentDTO, String bucketName);

    @SuppressWarnings({"UnusedDeclaration"})
    @Mapping(source = "applicationProcessDTO.explanation", target = "explanation")
    @Mapping(target = "image", expression = "java(imageAssetFactory.generateBannerOrIconImage(bucketName, applicationProcessDTO.getImage()))")
    @Mapping(target = "sectionImage", expression = "java(imageAssetFactory.generateBannerOrIconImage(bucketName, applicationProcessDTO.getSectionImage()))")
    @Mapping(expression = "java(toLoanActionButton(applicationProcessDTO.getButtonAction()))", target = "actionButton")
    public abstract LoanApplicationProcess toLoanApplicationProcess(ApplicationProcessDTO applicationProcessDTO, String bucketName);

    @ValueMapping(target = "GRAY_LIST", source = "GRAY_LIST")
    @ValueMapping(target = "WHITE_LIST", source = "WHITE_LIST")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "WAITING_FOR_INQUIRY")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "INQUIRY_EXPIRED")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "INQUIRY_REJECTED")
    @ValueMapping(target = "WAITING_FOR_SIGN", source = "WAITING_FOR_SIGN")
    @ValueMapping(target = "WAITING_FOR_ESTABLISH", source = "WAITING_FOR_ESTABLISH")
    @ValueMapping(target = MappingConstants.THROW_EXCEPTION, source = MappingConstants.ANY_UNMAPPED)
    public abstract OverviewDTO.StepState mapOverviewStepState(ConditionTemplate.State conditionTemplateState);
}
