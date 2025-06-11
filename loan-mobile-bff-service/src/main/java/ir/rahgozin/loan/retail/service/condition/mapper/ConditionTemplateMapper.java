package ir.rahgozin.loan.retail.service.condition.mapper;

import ir.rahgozin.loan.retail.adapter.loanapplication.model.ReInquiryAvailabilityDto;
import ir.rahgozin.loan.retail.client.account.model.GetAccountInfoDto;
import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.mapper.ActionButtonMapper;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.service.condition.dto.*;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;
import org.springframework.beans.factory.annotation.Autowired;
import solutions.saman.base.Person;
import solutions.saman.base.PersonGender;
import solutions.saman.base.PersonName;
import solutions.saman.bluebank.*;
import solutions.saman.presentation.ImageAsset;
import solutions.saman.presentation.TextAlignment;

import java.util.List;

@Mapper(componentModel = "spring", uses = {ActionButtonMapper.class})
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
        ActionButtonMapper actionButtonMapper = Mappers.getMapper(ActionButtonMapper.class);
        List<solutions.saman.presentation.ActionButton> actionButtons = footerActionButtonDTO.getActionButtons().stream()
                .map(actionButtonMapper::toActionButton).toList();
        LoanConditionTemplateFooter.Builder loanConditionTemplateFooterBuilder = LoanConditionTemplateFooter.newBuilder();
        return loanConditionTemplateFooterBuilder.addAllActionButtons(actionButtons).build();
    }

    @SuppressWarnings({"UnusedDeclaration"})
    @Mapping(source = "markdownDTO.text", target = "markdownText")
    @Mapping(source = "title", target = "title", defaultValue = "")
    @Mapping(source = "imagePath", target = "image", qualifiedByName = "setMarkdownImage", conditionExpression = "java(markdownDTO.getImagePath() != null)")
    @Mapping(expression = "java(toLoanConditionMarkDownStyle(markdownDTO.getStyle()))", target = "style")
    @Mapping(source = "textAlignment", target = "textAlignment", qualifiedByName = "mapTextAlignment")
    public abstract LoanConditionMarkDown toLoanConditionMarkDown(MarkdownDTO markdownDTO);

    @Named("setMarkdownImage")
    public ImageAsset setMarkdownImage(String imagePath) {
        return imageAssetFactory.createImagePath(imagePath, imagePath);
    }

    @SuppressWarnings({"UnusedDeclaration"})
    @ValueMapping(target = "LOAN_CONDITION_MARKDOWN_STYLE_UNSPECIFIED", source = "UNSPECIFIED")
    @ValueMapping(target = "LOAN_CONDITION_MARKDOWN_STYLE_BORDERED", source = "BORDERED")
    public abstract LoanConditionMarkDownStyle toLoanConditionMarkDownStyle(MarkdownDTO.MarkDownStyle style);

    @Named("mapTextAlignment")
    @ValueMapping(target = "TEXT_ALIGNMENT_UNSPECIFIED", source = "UNSPECIFIED")
    @ValueMapping(target = "TEXT_ALIGNMENT_CENTER", source = "CENTER")
    @ValueMapping(target = "TEXT_ALIGNMENT_LEADING", source = "LEADING")
    @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "TEXT_ALIGNMENT_UNSPECIFIED")
    @ValueMapping(source = MappingConstants.NULL, target = "TEXT_ALIGNMENT_UNSPECIFIED")
    public abstract TextAlignment toLoanConditionMarkDownStyle(MarkdownDTO.MarkdownTextAlignment style);

    @SuppressWarnings({"UnusedDeclaration"})
    public LoanConditionStatusOverview toLoanConditionStatusOverview(OverviewDTO overviewDTO) {
        LoanConditionStatusOverview.Builder loanConditionStatusOverview = LoanConditionStatusOverview.newBuilder();
        overviewDTO.getLoanConditionSteps().forEach(loanConditionStep ->
                loanConditionStatusOverview.addSteps(toLoanConditionStep(loanConditionStep))
        );
        return loanConditionStatusOverview.build();
    }

    @SuppressWarnings({"UnusedDeclaration"})
    @Mapping(source = "title", target = "title")
    @Mapping(source = "description", target = "description", conditionExpression = "java(loanConditionStep.getDescription() != null)")
    @Mapping(expression = "java(toLoanConditionStepStatus(loanConditionStep.getStatus()))", target = "status")
    public abstract LoanConditionStep toLoanConditionStep(OverviewDTO.LoanConditionStep loanConditionStep);

    @SuppressWarnings({"UnusedDeclaration"})
    @ValueMapping(target = "LOAN_CONDITION_STEP_STATUS_UNSPECIFIED", source = "UNSPECIFIED")
    @ValueMapping(target = "LOAN_CONDITION_STEP_STATUS_IN_PROGRESS", source = "IN_PROGRESS")
    @ValueMapping(target = "LOAN_CONDITION_STEP_STATUS_DONE", source = "DONE")
    @ValueMapping(target = "LOAN_CONDITION_STEP_STATUS_NOT_INITIATED", source = "NOT_INITIATED")
    @ValueMapping(target = "LOAN_CONDITION_STEP_STATUS_FAILED", source = "FAILED")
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
    @ValueMapping(target = "WAITING_FOR_SIGN", source = "WAITING_FOR_SIGN_GUARANTORS")
    @ValueMapping(target = "WAITING_FOR_ESTABLISH", source = "WAITING_FOR_ESTABLISH")
    @ValueMapping(target = "WAITING_FOR_ADD_GUARANTOR", source = "WAITING_FOR_ADD_GUARANTOR")
    @ValueMapping(target = "WAITING_FOR_GUARANTOR_APPROVE", source = "WAITING_FOR_GUARANTOR_APPROVE")
    @ValueMapping(target = "WAITING_FOR_GUARANTOR_APPROVE", source = "NOT_APPROVED_AND_ROLLED_BACK_TO_WAITING_FOR_ADD_GUARANTOR")

    @ValueMapping(target = "WAITING_FOR_APPROVE", source = "GUARANTEE_WAITING_FOR_APPROVE")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "GUARANTEE_WAITING_FOR_OTHER_APPROVE")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "GUARANTEE_WAITING_FOR_INQUIRY")

    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "GUARANTEE_INQUIRY_REJECTED_GUARANTOR_AND_CUSTOMER")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "GUARANTEE_INQUIRY_REJECTED_CUSTOMER")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "GUARANTEE_INQUIRY_REJECTED_OTHER_GUARANTOR")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "GUARANTEE_INQUIRY_REJECTED_GUARANTOR_BLACK_LIST")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "GUARANTEE_INQUIRY_REJECTED_GUARANTOR")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "GUARANTEE_INQUIRY_REJECTED_GUARANTOR_BLACK_LIST_AND_CUSTOMER")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "GUARANTEE_INQUIRY_REJECTED_OTHER_GUARANTOR_AND_CUSTOMER")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "GUARANTEE_INQUIRY_REJECTED_GUARANTOR_WITH_PLACEHOLDER")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "GUARANTEE_INQUIRY_REJECTED_GUARANTOR_AND_CUSTOMER_WITH_PLACEHOLDER")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "GUARANTEE_INQUIRY_EXPIRED")

    @ValueMapping(target = "WAITING_FOR_SIGN", source = "GUARANTEE_WAITING_FOR_SIGN_GUARANTOR_AND_CUSTOMER")
    @ValueMapping(target = "WAITING_FOR_SIGN", source = "GUARANTEE_WAITING_FOR_SIGN_GUARANTOR")

    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "INQUIRY_REJECTED_CUSTOMER_AND_GUARANTORS")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "INQUIRY_REJECTED_GUARANTORS")
    @ValueMapping(target = "WAITING_FOR_INQUIRY", source = "GUARANTEE_ROLLED_BACK_BECAUSE_GUARANTOR_CHANGED_AFTER_INQUIRY")
    @ValueMapping(target = MappingConstants.THROW_EXCEPTION, source = MappingConstants.ANY_UNMAPPED)
    public abstract OverviewDTO.StepState mapOverviewStepState(ConditionTemplate.State conditionTemplateState);

    @Mapping(target = "title", source = "title")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "illustrationImage", expression = "java(imageAssetFactory.createImagePath(failureStateDTO.getIllustrationImage(), failureStateDTO.getIllustrationImage()))")
    @Mapping(target = "action", source = "action", conditionExpression = "java(failureStateDTO.getAction() != null)")
    public abstract LoanConditionFailureState toLoanConditionFailureState(FailureStateDTO failureStateDTO);

    @Mapping(target = "title", source = "title")
    public abstract LoanConditionGuarantorSection toLoanConditionGuarantorSection(GuarantorComponentDTO guarantorComponentDTO);

    public Person toPerson(CustomerInfoDTO customerInfoDTO) {
        return Person.newBuilder()
                .setName(toPersonName(customerInfoDTO))
                .setGender(toPersonGender(customerInfoDTO.getGender().getName()))
                .build();
    }

    @Named("toPersonGender")
    @ValueMapping(target = "PERSON_GENDER_FEMALE", source = "woman")
    @ValueMapping(target = "PERSON_GENDER_MALE", source = "man")
    @ValueMapping(target = "PERSON_GENDER_UNSPECIFIED", source = MappingConstants.ANY_UNMAPPED)
    public abstract PersonGender toPersonGender(String genderName);

    @Named("toPersonName")
    @Mapping(target = "firstName", source = "firstname")
    @Mapping(target = "lastName", source = "lastname")
    @Mapping(target = "localizedDescription", expression = "java(toNameLocalizedDescription(customerInfoDTO))")
    @Mapping(target = "id", ignore = true)
    public abstract PersonName toPersonName(CustomerInfoDTO customerInfoDTO);

    @Named("toNameLocalizedDescription")
    public String toNameLocalizedDescription(CustomerInfoDTO customerInfoDTO) {
        return customerInfoDTO.getFirstname().concat(" ").concat(customerInfoDTO.getLastname());
    }

    @ValueMapping(target = "GUARANTEE_WAITING_FOR_APPROVE", source = "WAITING_FOR_APPROVE")
    @ValueMapping(target = "GUARANTEE_WAITING_FOR_INQUIRY", source = "WAITING_FOR_INQUIRY")
    @ValueMapping(target = "GUARANTEE_WAITING_FOR_INQUIRY", source = "APPROVED")
    @ValueMapping(target = "GUARANTEE_WAITING_FOR_ESTABLISH", source = "SIGNED")
    @ValueMapping(target = MappingConstants.THROW_EXCEPTION, source = MappingConstants.ANY_UNMAPPED)
    public abstract ConditionTemplate.State toTemplateState(GuarantorDTO.GuarantorStatus status);

    @ValueMapping(target = "LOAN_CONDITION_DETAILS_ROW_STYLE_BOLD", source = "BOLD")
    @ValueMapping(target = "LOAN_CONDITION_DETAILS_ROW_STYLE_UNSPECIFIED", source = MappingConstants.ANY_UNMAPPED)
    public abstract LoanConditionDetailsRowStyle toLoanConditionDetailsRowStyle(LoanDetailDTO.Style style);


    @Named("toPersonName")
    @Mapping(target = "firstName", source = "firstName")
    @Mapping(target = "lastName", source = "lastName")
    public abstract PersonName toPersonName(GetAccountInfoDto getAccountInfoDto);
}
