package ir.rahgozin.loan.retail.adapter.condition.impl;

import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.adapter.condition.template.GuarantorTemplate;
import ir.rahgozin.loan.retail.adapter.loanapplication.LoanApplicationAdapter;
import ir.rahgozin.loan.retail.adapter.loanapplication.model.ReInquiryAvailabilityDto;
import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.dto.ActionButton;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.model.mapper.ActionButtonMapper;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapper;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.dto.CustomerProductDetailDTO;
import ir.rahgozin.loan.retail.service.condition.dto.GuarantorComponentDTO;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapper;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.guarantee.rejection.GuarantorRejectionUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang.NotImplementedException;
import org.springframework.stereotype.Component;
import solutions.saman.base.Person;
import solutions.saman.bluebank.*;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static solutions.saman.bluebank.LoanApplicationBorrowerStatus.*;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GuarantorComponentAdapter implements LoanConditionSectionAdapter<LoanConditionSection> {
    final ConditionTemplateMapper conditionTemplateMapper;
    final GuarantorMapper guarantorMapper;
    final ActionButtonMapper actionButtonMapper;
    final BFFConfigurationService configurationService;
    final LoanApplicationAdapter loanApplicationAdapter;


    @Override
    public LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto) {
        CustomerProductDetailDTO customerProductDetailDTO = (CustomerProductDetailDTO) dto.getBundle().get(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS);
        GuarantorComponentDTO guarantorComponentDTO = (GuarantorComponentDTO) dto.getObject();
        GetLoanApplicationDto loanApplicationDto = (GetLoanApplicationDto) dto.getBundle().get(ConditionSectionBundle.LOAN_APPLICATION);
        ProductStatusDto productStatusDto = (ProductStatusDto) dto.getBundle().get(ConditionSectionBundle.PRODUCT);
        ConditionSection conditionSection = (ConditionSection) dto.getBundle().get(ConditionSectionBundle.CONDITION_SECTION);
        ConditionTemplate.State templateState = (ConditionTemplate.State) dto.getBundle().get(ConditionSectionBundle.TEMPLATE_STATE);
        if (customerProductDetailDTO.isGrayList()) {
            log.info("User by gray list status doesn't has access to guarantor component, section id: {}, template state: {}, product code: {}",
                dto.getSectionId(), templateState, productStatusDto.getCode());
            throw new IllegalStateException("User by gray-list status doesn't have access to guarantor component");
        }

        if (Objects.isNull(loanApplicationDto)) {
            log.info("Guarantor component requires LoanApplicationDto object to be present, section id: {}, product: {}",
                dto.getSectionId(), productStatusDto.getCode());
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_APPLICATION_NOT_FOUND);
        }

        LoanConditionGuarantorSection loanConditionGuarantor = conditionTemplateMapper.toLoanConditionGuarantorSection(guarantorComponentDTO);
        LoanConditionGuarantorSection.Builder guarantorSectionBuilder = loanConditionGuarantor.toBuilder();
        LoanApplicationBorrower.Builder borrowerBuilder = LoanApplicationBorrower.newBuilder();

        Optional.ofNullable(guarantorComponentDTO.getActionButtons()).ifPresent(actionButtons -> {
            //ignore or disable button
            setButtonDisable(loanApplicationDto, templateState, actionButtons);
            //map buttons
            actionButtons.forEach(actionButton -> guarantorSectionBuilder.addActionButtons(actionButtonMapper.toActionButton(actionButton)));
        });

        setGuarantors(customerProductDetailDTO, loanApplicationDto, guarantorSectionBuilder);
        setCustomerInfo(loanApplicationDto, guarantorSectionBuilder, borrowerBuilder, customerProductDetailDTO);

        return LoanConditionSection.newBuilder()
            .setId(dto.getSectionId())
            .setGuarantorSection(guarantorSectionBuilder)
            .setVisible(conditionSection.getVisibleInFrontEnd())
            .build();
    }

    private void setCustomerInfo(GetLoanApplicationDto loanApplicationDto, LoanConditionGuarantorSection.Builder guarantorSectionBuilder, LoanApplicationBorrower.Builder borrowerBuilder, CustomerProductDetailDTO customerProductDetailDTO) {
        if (GetLoanApplicationDto.getValidStatusOfCustomerSection().contains(loanApplicationDto.getLoanApplicationStatus())) {
            if (loanApplicationDto.getInquiriesResult().isEmpty()) {
                guarantorSectionBuilder.setBorrower(borrowerBuilder.setPerson(conditionTemplateMapper.toPerson(customerProductDetailDTO.getBorrowerInfo()))
                    .setBorrowerStatus(LOAN_APPLICATION_BORROWER_STATUS_WAITING_FOR_INQUIRY)
                    .setDescription(MessageUtil.getMessage(MessageKey.BORROWER_WORD)
                        .concat(": ").concat(MessageUtil.getMessage(MessageKey.BORROWER_STATUS_WAITING_FOR_INQUIRY))));
                return;
            }
            var hasRejectedCustomer = Optional.of(loanApplicationDto.getInquiriesResult())
                .map(Map::values)
                .map(values -> values.stream().anyMatch(value -> !value))
                .orElse(false);

            guarantorSectionBuilder.setBorrower(borrowerBuilder.setPerson(conditionTemplateMapper.toPerson(customerProductDetailDTO.getBorrowerInfo()))
                .setBorrowerStatus(hasRejectedCustomer ? LOAN_APPLICATION_BORROWER_STATUS_INQUIRY_REJECTED :
                    (loanApplicationDto.getLoanApplicationStatus() == GetLoanApplicationDto.Status.INQUIRY_EXPIRED ?
                        LOAN_APPLICATION_BORROWER_STATUS_INQUIRY_EXPIRED : LOAN_APPLICATION_BORROWER_STATUS_INQUIRY_ACCEPTED))
                .setDescription(hasRejectedCustomer ? MessageUtil.getMessage(MessageKey.BORROWER_WORD)
                    .concat(": ").concat(MessageUtil.getMessage(MessageKey.BORROWER_STATUS_INQUIRY_REJECTED)) :
                    (loanApplicationDto.getLoanApplicationStatus() == GetLoanApplicationDto.Status.INQUIRY_EXPIRED ?
                        MessageUtil.getMessage(MessageKey.BORROWER_WORD)
                            .concat(": ").concat(MessageUtil.getMessage(MessageKey.BORROWER_STATUS_INQUIRY_EXPIRED))
                        : MessageUtil.getMessage(MessageKey.BORROWER_WORD)
                        .concat(": ").concat(MessageUtil.getMessage(MessageKey.BORROWER_STATUS_INQUIRY_ACCEPTED))
                    )));
        } if (loanApplicationDto.getLoanApplicationStatus().equals(GetLoanApplicationDto.Status.WAITING_FOR_INQUIRY)) {
            borrowerBuilder.setPerson(conditionTemplateMapper.toPerson(customerProductDetailDTO.getBorrowerInfo()));
            setBorrowerStatusInWaitingForInquiryState(loanApplicationDto, borrowerBuilder);
            guarantorSectionBuilder.setBorrower(borrowerBuilder);
        } else if (loanApplicationDto.getLoanApplicationStatus().equals(GetLoanApplicationDto.Status.WAITING_FOR_SIGN)) {
            borrowerBuilder.setPerson(conditionTemplateMapper.toPerson(customerProductDetailDTO.getBorrowerInfo()));
            setBorrowerStatusInWaitingForSignState(loanApplicationDto, borrowerBuilder);
            guarantorSectionBuilder.setBorrower(borrowerBuilder);
        } else if (loanApplicationDto.getLoanApplicationStatus().equals(GetLoanApplicationDto.Status.WAITING_FOR_ESTABLISH)) {
            borrowerBuilder.setPerson(conditionTemplateMapper.toPerson(customerProductDetailDTO.getBorrowerInfo()));
            setBorrowerStatusInWaitingForEstablishState(borrowerBuilder);
            guarantorSectionBuilder.setBorrower(borrowerBuilder);
        }
    }

    private void setBorrowerStatusInWaitingForInquiryState(GetLoanApplicationDto loanApplicationDto, LoanApplicationBorrower.Builder borrowerBuilder) {
        borrowerBuilder.setBorrowerStatus(LOAN_APPLICATION_BORROWER_STATUS_WAITING_FOR_INQUIRY)
                .setDescription(MessageUtil.getMessage(MessageKey.BORROWER_WORD)
                        .concat(": ")
                        .concat(MessageUtil.getMessage(MessageKey.BORROWER_STATUS_WAITING_FOR_INQUIRY)));
    }
    private void setBorrowerStatusInWaitingForSignState(GetLoanApplicationDto loanApplicationDto, LoanApplicationBorrower.Builder borrowerBuilder) {
        borrowerBuilder.setBorrowerStatus(loanApplicationDto.getGuarantorDetail().isBorrowerSigned() ? LOAN_APPLICATION_BORROWER_STATUS_SIGNED :
                        LOAN_APPLICATION_BORROWER_STATUS_WAITING_FOR_SIGN)
                .setDescription(MessageUtil.getMessage(MessageKey.BORROWER_WORD)
                        .concat(": ")
                        .concat(loanApplicationDto.getGuarantorDetail().isBorrowerSigned() ? MessageUtil.getMessage(MessageKey.BORROWER_STATUS_SIGNED) :
                                MessageUtil.getMessage(MessageKey.BORROWER_STATUS_WAITING_FOR_SIGN)));
    }

    private void setBorrowerStatusInWaitingForEstablishState(LoanApplicationBorrower.Builder borrowerBuilder) {
        borrowerBuilder.setBorrowerStatus(LOAN_APPLICATION_BORROWER_STATUS_WAITING_FOR_ESTABLISH)
                .setDescription(MessageUtil.getMessage(MessageKey.BORROWER_WORD)
                        .concat(": ")
                        .concat(MessageUtil.getMessage(MessageKey.BORROWER_STATUS_WAITING_FOR_ESTABLISH)));
    }

    private void setGuarantors(CustomerProductDetailDTO customerProductDetailDTO, GetLoanApplicationDto loanApplicationDto,
                               LoanConditionGuarantorSection.Builder guarantorSectionBuilder) {
        Map<String, CustomerInfoDTO> guarantorsInfoMap = customerProductDetailDTO.getGuarantorsInfo();
        Map<Integer, GuarantorDTO> guarantorMap = Optional.ofNullable(loanApplicationDto.getGuarantorDetail().getGuarantors())
            .map(list -> list.stream().collect(
                Collectors.toMap(
                    GuarantorDTO::getIndex,
                    Function.identity(),
                    (e1, e2) -> e1,
                    TreeMap::new
                )))
            .orElseGet(TreeMap::new);

        int guarantorCount = Optional.ofNullable(loanApplicationDto.getGuarantorDetail().getGuarantorsCount())
            .orElse(0);
        for (int i = 0; i < guarantorCount; i++) {
            if (guarantorMap.containsKey(i)) {
                GuarantorDTO guarantor = guarantorMap.get(i);
                CustomerInfoDTO customerInfoDTO = guarantorsInfoMap.get(guarantor.getCif());
                Person person = conditionTemplateMapper.toPerson(customerInfoDTO);
                //If the customer guarantor inquiries passed but all guarantors status is INQUIRY_REJECTED, we replaced their status by accepted
                if (guarantor.getStatus().equals(GuarantorDTO.GuarantorStatus.INQUIRY_REJECTED)
                    && !GuarantorRejectionUtil.isGuarantorRejected(guarantor)) {
                    log.info("The guarantor {} is rejected in customerGuarantorStatus but the their inquiries are passed", guarantor.getCif());
                    guarantor.setStatus(GuarantorDTO.GuarantorStatus.INQUIRY_ACCEPTED);
                }
                guarantorSectionBuilder.addGuarantors(LoanApplicationGuarantor.newBuilder().setPerson(person)
                    .setApplicationGuarantorInfo(guarantorMapper.toLoanApplicationGuarantorInfo(guarantor))
                    .setDescription(getGuarantorDescription(guarantor.getStatus(), i, loanApplicationDto.getLoanApplicationStatus())));
            } else {
                guarantorSectionBuilder.addGuarantors(LoanApplicationGuarantor.newBuilder()
                    .setDescription(getGuarantorDescription(null, i, loanApplicationDto.getLoanApplicationStatus()))
                    .setApplicationGuarantorInfo(LoanApplicationGuarantorInfo.newBuilder().setGuarantorIndex(i)
                        .setGuarantorStatus(LoanApplicationGuarantorStatus.LOAN_APPLICATION_GUARANTOR_STATUS_UNSPECIFIED)));
            }
        }
    }

    private String getGuarantorDescription(GuarantorDTO.GuarantorStatus guarantorStatus, int index, GetLoanApplicationDto.Status loanApplicationStatus) {

        var description = MessageUtil.getMessage(MessageKey.GUARANTOR_WORD).concat(" ")
            .concat(MessageUtil.getMessage(GuarantorTemplate.builder().index(index).build()));

        return Optional.ofNullable(guarantorStatus)
            .map(status -> switch (status) {
                case INIT -> description;
                case WAITING_FOR_APPROVE -> description + ": " +
                    MessageUtil.getMessage(MessageKey.GUARANTOR_WAITING_FOR_APPROVE_STATUS);
                case NOT_APPROVED -> description + ": " +
                    MessageUtil.getMessage(MessageKey.GUARANTOR_NOT_APPROVED_STATUS);
                case APPROVED -> description + ": " +
                    MessageUtil.getMessage(MessageKey.GUARANTOR_APPROVED_STATUS);
                case WAITING_FOR_INQUIRY -> description + ": " +
                    MessageUtil.getMessage(MessageKey.GUARANTOR_WAITING_FOR_INQUIRY_STATUS);
                case INQUIRY_REJECTED -> description + ": " +
                    MessageUtil.getMessage(MessageKey.GUARANTOR_INQUIRY_REJECTED_STATUS);
                case INQUIRY_EXPIRED -> description + ": " +
                    MessageUtil.getMessage(MessageKey.GUARANTOR_INQUIRY_EXPIRED_STATUS);
                case INQUIRY_ACCEPTED -> description + ": " +
                    MessageUtil.getMessage(MessageKey.GUARANTOR_INQUIRY_ACCEPTED_STATUS);
                case WAITING_FOR_SIGN -> description + ": " +
                    MessageUtil.getMessage(MessageKey.GUARANTOR_STATUS_WAITING_FOR_SIGN);
                case SIGNED -> loanApplicationStatus.equals(GetLoanApplicationDto.Status.WAITING_FOR_ESTABLISH) ? description :
                        description + ": " + MessageUtil.getMessage(MessageKey.GUARANTOR_SIGNED);
                case GUARANTEED -> throw new NotImplementedException("Not Implemented GUARANTEED");
                case WAITING_FOR_CUSTOMER_SIGN -> description + ": " +
                    MessageUtil.getMessage(MessageKey.GUARANTOR_WAITING_FOR_CUSTOMER_SIGN);
                case CANCELED -> throw new NotImplementedException("Not Implemented CANCELED");
                case DE_LINKED -> throw new NotImplementedException("Not Implemented DE_LINKED");
                default -> throw new IllegalStateException("Unexpected value: " + status);
            })
            .orElseGet(() -> {
                log.info("Any match not found for status");
                return description;
            });
    }

    private void setButtonDisable(GetLoanApplicationDto getLoanApplicationDto, ConditionTemplate.State templateState, List<ActionButton> actionButtons) {
        switch (templateState) {
            case WAITING_FOR_ADD_GUARANTOR -> {
                boolean disabled = getLoanApplicationDto.getGuarantorDetail().getGuarantorsCount() != 0 &&
                    (Objects.isNull(getLoanApplicationDto.getGuarantorDetail().getGuarantors()) || getLoanApplicationDto.getGuarantorDetail().getGuarantors().size() != getLoanApplicationDto.getGuarantorDetail().getGuarantorsCount());
                if (disabled) {
                    String toastUrl = configurationService.get(BFFConfigurationEnum.DISABLED_REGISTER_GUARANTOR_BUTTON_TOAST).getStringValue();
                    actionButtons.get(0).setDisabled(true);
                    actionButtons.get(0).setAbsoluteAddress(toastUrl);
                }
            }
            case INQUIRY_EXPIRED -> {
                actionButtons.get(0).setDisabled(false);
            }
            case INQUIRY_REJECTED_GUARANTORS, INQUIRY_REJECTED, INQUIRY_REJECTED_CUSTOMER_AND_GUARANTORS -> {
                ReInquiryAvailabilityDto inquiryAvailable = loanApplicationAdapter.isInquiryAvailable(getLoanApplicationDto);
                actionButtons.get(0).setDisabled(!inquiryAvailable.isAvailable());
                if (inquiryAvailable.getDisabledMessage() != null) {
                    actionButtons.get(0).setAbsoluteAddress(inquiryAvailable.getDisabledMessage());
                }
            }
            //todo add other states
            default -> log.info("setting button disabled is ignored for state: {}", templateState);
        }
    }
}
