package ir.rahgozin.loan.retail.adapter.condition.impl;

import com.blubank.commons.types.util.NumberUtil;
import ir.rahgozin.loan.retail.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.model.mapper.ActionButtonMapper;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.dto.ActionComponentDTO;
import ir.rahgozin.loan.retail.service.condition.dto.CustomerProductDetailDTO;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang.StringUtils;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanConditionActionComponent;
import solutions.saman.bluebank.LoanConditionSection;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;


@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ActionComponentAdapter implements LoanConditionSectionAdapter<LoanConditionSection> {
    final ConditionTemplateMapper conditionTemplateMapper;
    final ActionButtonMapper actionButtonMapper;

    @Override
    public LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto) {
        ActionComponentDTO componentDTO = (ActionComponentDTO) dto.getObject();
        String titlePrefix = Optional.ofNullable(componentDTO.getPrefixTitle()).orElse("");
        ConditionSection conditionSection = (ConditionSection) dto.getBundle().get(ConditionSectionBundle.CONDITION_SECTION);
        ProductStatusDto productStatusDto = (ProductStatusDto) dto.getBundle().get(ConditionSectionBundle.PRODUCT);
        Optional<CreditEngineResponseDto> creditEngineResponseDto = Optional.ofNullable((CreditEngineResponseDto) dto.getBundle().get(ConditionSectionBundle.CREDIT_STATE));
        CustomerProductDetailDTO customerProductDetailDTO = (CustomerProductDetailDTO) dto.getBundle().get(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS);

        setMinAndMaxInAbsoluteAddress(conditionSection, customerProductDetailDTO, creditEngineResponseDto, componentDTO, productStatusDto);

        LoanConditionActionComponent.Builder actionComponent = conditionTemplateMapper.toLoanConditionActionComponent(componentDTO).toBuilder();

        Optional.ofNullable(componentDTO.getButtonAction())
            .ifPresent(actionButton -> actionComponent.setAction(actionButtonMapper.toActionButton(actionButton)));
        if (StringUtils.isNotBlank(componentDTO.getAmountTitle())) {
            actionComponent.setTitle(titlePrefix.concat(NumberUtil.convertNumberToText(new BigDecimal(componentDTO.getAmountTitle()), LocaleContextHolder.getLocale()))
                .concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE)));
        } else {
            actionComponent.setTitle(titlePrefix.concat(componentDTO.getTitle()));
        }
        return LoanConditionSection.newBuilder().setId(dto.getSectionId())
            .setConditionSectionChildId(dto.getSectionChileId())
            .setVisible(conditionSection.getVisibleInFrontEnd())
            .setActionComponent(actionComponent.build()).build();
    }

    private void setMinAndMaxInAbsoluteAddress(ConditionSection conditionSection, CustomerProductDetailDTO customerProductDetailDTO,
                                               Optional<CreditEngineResponseDto> creditEngineResponseDto, ActionComponentDTO componentDTO, ProductStatusDto productStatusDto) {
        if (Objects.isNull(componentDTO.getButtonAction()) || Objects.isNull(productStatusDto)) {
            log.info("setting min and max absolute address is ignored because the action component not contains any action button, section id: {}", conditionSection.getId());
            return;
        }
        log.info("setting min and max absolute address: {}", componentDTO.getButtonAction().getAbsoluteAddress());
        if (conditionSection.getCode().equals(ConditionSection.Code.INSTALLMENT_CALCULATOR) && customerProductDetailDTO.isGrayList() &&
            customerProductDetailDTO.isCreditEngineInquiryRequired() && creditEngineResponseDto.isPresent()) {
            String newAbsolutAddress = componentDTO.getButtonAction().getAbsoluteAddress().replace("minimum_amount=", "minimum_amount=".concat(creditEngineResponseDto.get().getMinLevelAmount().toString()))
                .replace("maximum_amount=", "maximum_amount=".concat(creditEngineResponseDto.get().getMaxLevelAmount().toString()));
            log.info("min and max amount set in new absolute address using credit engine info: {}", newAbsolutAddress);
            componentDTO.getButtonAction().setAbsoluteAddress(newAbsolutAddress);
        } else if (conditionSection.getCode().equals(ConditionSection.Code.INSTALLMENT_CALCULATOR) && customerProductDetailDTO.isGrayList()) {
            String newAbsolutAddress = componentDTO.getButtonAction().getAbsoluteAddress().replace("minimum_amount=", "minimum_amount=".concat(productStatusDto.getMinAmount().toString()))
                .replace("maximum_amount=", "maximum_amount=".concat(productStatusDto.getMaxAmount().toString()));

            log.info("min and max amount set in new absolute address using product status info for gray list state: {}", newAbsolutAddress);
            componentDTO.getButtonAction().setAbsoluteAddress(newAbsolutAddress);
        } else if (ConditionSection.Code.INSTALLMENT_CALCULATOR.equals(conditionSection.getCode()) && customerProductDetailDTO.isWhiteList()) {
            String newAbsolutAddress = componentDTO.getButtonAction().getAbsoluteAddress().replace("minimum_amount=", "minimum_amount=".concat(productStatusDto.getMinAmount().toString()))
                .replace("maximum_amount=", "maximum_amount=".concat(productStatusDto.getMaxAmount().toString()));

            log.info("min and max amount set in new absolute address using product status info for white list state: {}", newAbsolutAddress);
            componentDTO.getButtonAction().setAbsoluteAddress(newAbsolutAddress);
        }
        log.info("final absolute address: {}", componentDTO.getButtonAction().getAbsoluteAddress());
    }

}