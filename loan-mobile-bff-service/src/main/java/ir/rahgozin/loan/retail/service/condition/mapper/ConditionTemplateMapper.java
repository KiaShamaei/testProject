package ir.rahgozin.loan.retail.service.condition.mapper;

import ir.rahgozin.loan.retail.adapter.loanapplication.model.ReInquiryAvailabilityDto;
import ir.rahgozin.loan.retail.model.dto.ActionButton;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.service.condition.dto.*;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import solutions.saman.base.URI;
import solutions.saman.bluebank.*;
import solutions.saman.presentation.ActionButtonSize;
import solutions.saman.presentation.ActionButtonStyle;
import solutions.saman.presentation.ImageAsset;

import java.util.List;
import java.util.Objects;

@Mapper(componentModel = "spring")
public abstract class ConditionTemplateMapper {
    @Autowired
    protected ImageAssetFactory imageAssetFactory;
    @Autowired
    protected GlobalAppInfo globalAppInfo;

    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "WAITING_FOR_INQUIRY")
    @ValueMapping(target = "WAITING_FOR_SIGN", source = "WAITING_FOR_SIGN")
    @ValueMapping(target = "INQUIRY_EXPIRED", source = "INQUIRY_EXPIRED")
    @ValueMapping(target = "INQUIRY_REJECTED", source = "INQUIRY_REJECTED")
    @ValueMapping(target = "WAITING_FOR_ESTABLISH", source = "WAITING_FOR_ESTABLISH")
    @ValueMapping(target = MappingConstants.THROW_EXCEPTION, source = MappingConstants.ANY_UNMAPPED)
    public abstract ConditionTemplate.State toTemplateState(GetLoanApplicationDto.Status status);

    @SuppressWarnings({"UnusedDeclaration"})
    public LoanConditionTemplateFooter toFooterActionButton(FooterActionButtonDTO footerActionButtonDTO, ReInquiryAvailabilityDto reInquiryAvailabilityDto) {
        footerActionButtonDTO.getActionButtons().forEach(actionButton -> {
            if (Boolean.TRUE.equals(actionButton.getDisabledByExternalDecision()) && reInquiryAvailabilityDto != null) {
                actionButton.setDisabled(!reInquiryAvailabilityDto.isAvailable());
                if (reInquiryAvailabilityDto.getDisabledMessage() != null) {
                    actionButton.setAbsoluteAddress(reInquiryAvailabilityDto.getDisabledMessage());
                }
            }
        });
        List<solutions.saman.presentation.ActionButton> actionButtons = footerActionButtonDTO.getActionButtons().stream()
                .map(this::toLoanActionButton).toList();
        LoanConditionTemplateFooter.Builder loanConditionTemplateFooterBuilder = LoanConditionTemplateFooter.newBuilder();
        return loanConditionTemplateFooterBuilder.addAllActionButtons(actionButtons).build();
    }

    @SuppressWarnings({"UnusedDeclaration"})
    @Mapping(source = "button.title", target = "title")
    @Mapping(source = "button.disabled", target = "disabled")
    @Mapping(expression = "java(toActionButtonSize(button.getSize()))", target = "size")
    @Mapping(expression = "java(toActionButtonStyle(button.getStyle()))", target = "style")
    @Mapping(target = "actionUri", expression = "java(toURI(button.getAbsoluteAddress()))")
    public abstract solutions.saman.presentation.ActionButton toLoanActionButton(ActionButton button);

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
    public abstract ActionButtonStyle toActionButtonStyle(ActionButton.LoanActionButtonStyle loanActionButtonStyle);

    @SuppressWarnings({"UnusedDeclaration"})
    @ValueMapping(target = "ACTION_BUTTON_SIZE_UNSPECIFIED", source = MappingConstants.ANY_UNMAPPED)
    @ValueMapping(target = "ACTION_BUTTON_SIZE_SMALL", source = "SMALL")
    @ValueMapping(target = "ACTION_BUTTON_SIZE_MEDIUM", source = "MEDIUM")
    public abstract ActionButtonSize toActionButtonSize(ActionButton.LoanActionButtonSize loanActionButtonSize);

    @SuppressWarnings({"UnusedDeclaration"})
    @Mapping(source = "markdownDTO.text", target = "markdownText")
    @Mapping(source = "title", target = "title", defaultValue = "")
    @Mapping(source = "imagePath", target = "image", qualifiedByName = "setMarkdownImage")
    @Mapping(expression = "java(toLoanConditionMarkDownStyle(markdownDTO.getStyle()))", target = "style")
    public abstract LoanConditionMarkDown toLoanConditionMarkDown(MarkdownDTO markdownDTO);

    @Named("setMarkdownImage")
    public ImageAsset setMarkdownImage(String imagePath) {
        if (Objects.isNull(imagePath)) {
            return ImageAsset.getDefaultInstance();
        }
        return imageAssetFactory.createImagePath(imagePath, imagePath);
    }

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
    @Mapping(source = "actionComponentDTO.description", target = "description", defaultValue = "")
    @Mapping(source = "actionComponentDTO.markdownDescription", target = "markdownDescription", defaultValue = "")
    @Mapping(target = "iconImage", expression = "java(imageAssetFactory.createImagePath(actionComponentDTO.getIconPath(), actionComponentDTO.getIconPath()))")
    public abstract LoanConditionActionComponent toLoanConditionActionComponent(ActionComponentDTO actionComponentDTO);

    @SuppressWarnings({"UnusedDeclaration"})
    @Mapping(source = "applicationProcessDTO.explanation", target = "explanation")
    @Mapping(target = "image", expression = "java(imageAssetFactory.createImagePath(globalAppInfo.getLoanApplicationProcessesImagePath().concat(applicationProcessDTO.getImage()), applicationProcessDTO.getImage()))")
    @Mapping(target = "sectionImage", expression = "java(imageAssetFactory.createImagePath(globalAppInfo.getLoanApplicationProcessesImagePath().concat(applicationProcessDTO.getSectionImage()), applicationProcessDTO.getSectionImage()))")
    public abstract LoanApplicationProcess toLoanApplicationProcess(ApplicationProcessDTO applicationProcessDTO);

    @ValueMapping(target = "GRAY_LIST", source = "GRAY_LIST_FIRST_STEP")
    @ValueMapping(target = "GRAY_LIST", source = "GRAY_LIST_NEXT_STEP")
    @ValueMapping(target = "WHITE_LIST", source = "WHITE_LIST_FIRST_STEP")
    @ValueMapping(target = "WHITE_LIST", source = "WHITE_LIST_NEXT_STEP")
    @ValueMapping(target = "BLOCK_LOAN", source = "BLOCK_LOAN")
    @ValueMapping(target = "BLOCK_USER", source = "BLOCK_USER")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "WAITING_FOR_INQUIRY")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "INQUIRY_EXPIRED")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "INQUIRY_REJECTED")
    @ValueMapping(target = "WAITING_FOR_SIGN", source = "WAITING_FOR_SIGN")
    @ValueMapping(target = "WAITING_FOR_ESTABLISH", source = "WAITING_FOR_ESTABLISH")
    @ValueMapping(target = MappingConstants.THROW_EXCEPTION, source = MappingConstants.ANY_UNMAPPED)
    public abstract OverviewDTO.StepState mapOverviewStepState(ConditionTemplate.State conditionTemplateState);
}
