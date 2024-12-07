package ir.rahgozin.loan.retail.adapter.condition.impl;

import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.adapter.condition.template.GuarantorTemplate;
import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.dto.ActionButton;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.model.mapper.ActionButtonMapper;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapper;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.dto.CustomerProductDetailDTO;
import ir.rahgozin.loan.retail.service.condition.dto.GuarantorComponentDTO;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapper;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.base.Person;
import solutions.saman.bluebank.*;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GuarantorComponentAdapter implements LoanConditionSectionAdapter<LoanConditionSection> {
    final ConditionTemplateMapper conditionTemplateMapper;
    final GuarantorMapper guarantorMapper;
    final ActionButtonMapper actionButtonMapper;
    final BFFConfigurationService configurationService;


    @Override
    public LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto) {
        CustomerProductDetailDTO customerProductDetailDTO = (CustomerProductDetailDTO) dto.getBundle().get(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS);
        GuarantorComponentDTO guarantorComponentDTO = (GuarantorComponentDTO) dto.getObject();
        GetLoanApplicationDto loanApplicationDto = (GetLoanApplicationDto) dto.getBundle().get(ConditionSectionBundle.LOAN_APPLICATION);
        ProductStatusDto productStatusDto = (ProductStatusDto) dto.getBundle().get(ConditionSectionBundle.PRODUCT);
        ConditionTemplate.State templateState = (ConditionTemplate.State) dto.getBundle().get(ConditionSectionBundle.TEMPLATE_STATE);
        if (customerProductDetailDTO.isGrayList()) {
            log.info("User by gray list status doesn't has access to guarantor component, section id: {}, template state: {}, product code: {}", dto.getSectionId(), templateState, productStatusDto.getCode());
            throw new IllegalStateException("User by gray-list status doesn't have access to guarantor component");
        }

        if (Objects.isNull(loanApplicationDto)) {
            log.info("Guarantor component requires LoanApplicationDto object to be present, section id: {}, product: {}", dto.getSectionId(), productStatusDto.getCode());
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_APPLICATION_NOT_FOUND);
        }

        LoanConditionGuarantorSection loanConditionGuarantor = conditionTemplateMapper.toLoanConditionGuarantorSection(guarantorComponentDTO);
        LoanConditionGuarantorSection.Builder guarantorSectionBuilder = loanConditionGuarantor.toBuilder();

        Optional.ofNullable(guarantorComponentDTO.getActionButtons()).ifPresent(actionButtons -> {
            //ignore or disable button
            setButtonDisable(loanApplicationDto, templateState, actionButtons);
            //map buttons
            actionButtons.forEach(actionButton -> guarantorSectionBuilder.addActionButtons(actionButtonMapper.toActionButton(actionButton)));
        });

        setGuarantors(customerProductDetailDTO, loanApplicationDto, guarantorSectionBuilder);

        return LoanConditionSection.newBuilder()
                .setId(dto.getSectionId())
                .setGuarantorSection(guarantorSectionBuilder)
                .build();
    }

    private void setGuarantors(CustomerProductDetailDTO customerProductDetailDTO, GetLoanApplicationDto loanApplicationDto, LoanConditionGuarantorSection.Builder guarantorSectionBuilder) {
        Map<String, CustomerInfoDTO> guarantorsInfoMap = customerProductDetailDTO.getGuarantorsInfo();
        Map<Integer, GetLoanApplicationDto.GuarantorDTO> cguarantorMap = Optional.ofNullable(loanApplicationDto.getGuarantors())
                .orElse(Collections.emptyList()).stream().collect(Collectors.toMap(GetLoanApplicationDto.GuarantorDTO::getIndex, Function.identity()));

        for (int i = 0; i < loanApplicationDto.getGuarantorsCount(); i++) {
            if (cguarantorMap.containsKey(i)) {
                GetLoanApplicationDto.GuarantorDTO guarantor = cguarantorMap.get(i);
                CustomerInfoDTO customerInfoDTO = guarantorsInfoMap.get(guarantor.getCif());
                Person person = conditionTemplateMapper.toPerson(customerInfoDTO);
                guarantorSectionBuilder.addGuarantors(LoanApplicationGuarantor.newBuilder().setPerson(person)
                        .setApplicationGuarantorInfo(guarantorMapper.toLoanApplicationGuarantorInfo(guarantor))
                        .setDescription(getGuarantorDescription(guarantor.getStatus(), i)));
            } else {
                guarantorSectionBuilder.addGuarantors(LoanApplicationGuarantor.newBuilder()
                        .setDescription(getGuarantorDescription(null, i))
                        .setApplicationGuarantorInfo(LoanApplicationGuarantorInfo.newBuilder().setGuarantorIndex(i)
                                .setGuarantorStatus(LoanApplicationGuarantorStatus.LOAN_APPLICATION_GUARANTOR_STATUS_UNSPECIFIED)));
            }
        }
    }

    private String getGuarantorDescription(GetLoanApplicationDto.GuarantorStatus guarantorStatus, int index) {
        if (Objects.isNull(guarantorStatus)) {
            return MessageUtil.getMessage(MessageKey.GUARANTOR_WORD).concat(" ")
                    .concat(MessageUtil.getMessage(GuarantorTemplate.builder().index(index).build()));
        } else {
            switch (guarantorStatus) {
                case INIT -> {
                    return MessageUtil.getMessage(MessageKey.GUARANTOR_WORD).concat(" ")
                            .concat(MessageUtil.getMessage(GuarantorTemplate.builder().index(index).build()));
                }
                case WAITING_FOR_APPROVE -> {
                    return MessageUtil.getMessage(MessageKey.GUARANTOR_WORD).concat(" ")
                            .concat(MessageUtil.getMessage(GuarantorTemplate.builder().index(index).build()))
                            .concat(": ")
                            .concat(MessageUtil.getMessage(MessageKey.GUARANTOR_WAITING_FOR_APPROVE_STATUS));
                }
                case NOT_APPROVED -> {
                    return MessageUtil.getMessage(MessageKey.GUARANTOR_WORD).concat(" ")
                            .concat(MessageUtil.getMessage(GuarantorTemplate.builder().index(index).build()))
                            .concat(": ")
                            .concat(MessageUtil.getMessage(MessageKey.GUARANTOR_NOT_APPROVED_STATUS));
                }
                case APPROVED -> {
                    return MessageUtil.getMessage(MessageKey.GUARANTOR_WORD).concat(" ")
                            .concat(MessageUtil.getMessage(GuarantorTemplate.builder().index(index).build()))
                            .concat(": ")
                            .concat(MessageUtil.getMessage(MessageKey.GUARANTOR_APPROVED_STATUS));
                }
                //todo add other statuses
                default -> {
                    log.info("any match not found for status: {}", guarantorStatus);
                    return "";
                }
            }
        }
    }

    private void setButtonDisable(GetLoanApplicationDto getLoanApplicationDto, ConditionTemplate.State templateState, List<ActionButton> actionButtons) {
        switch (templateState) {
            case WAITING_FOR_ADD_GUARANTOR -> {
                boolean disabled = getLoanApplicationDto.getGuarantorsCount() != 0 && (Objects.isNull(getLoanApplicationDto.getGuarantors()) || getLoanApplicationDto.getGuarantors().size() != getLoanApplicationDto.getGuarantorsCount());
                if (disabled) {
                    String toastUrl = configurationService.get(BFFConfigurationEnum.DISABLED_REGISTER_GUARANTOR_BUTTON_TOAST).getStringValue();
                    actionButtons.get(0).setDisabled(true);
                    actionButtons.get(0).setAbsoluteAddress(toastUrl);
                }
            }
            //todo add other states
            default -> log.info("setting button disabled is ignored for state: {}", templateState);
        }
    }
}
