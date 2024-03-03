package ir.rahgozin.loan.mobilebff.adapter.condition.impl;

import com.blubank.commons.types.util.NumberUtil;
import ir.rahgozin.loan.mobilebff.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.mobilebff.model.enumuration.MessageKey;
import ir.rahgozin.loan.mobilebff.service.condition.dto.ActionComponentDTO;
import ir.rahgozin.loan.mobilebff.service.condition.mapper.ConditionTemplateMapper;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping.ProtoMapperUtil;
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
import java.util.Optional;


@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ActionComponentAdapter implements LoanConditionSectionAdapter<LoanConditionSection> {
    final ConditionTemplateMapper conditionTemplateMapper;
    final ProtoMapperUtil protoMapperUtil;

    @Override
    public LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto) {
        ActionComponentDTO componentDTO = (ActionComponentDTO) dto.getObject();
        LoanConditionSection.Builder loanConditionSectionBuilder = LoanConditionSection.newBuilder();
        String titlePrefix = Optional.ofNullable(componentDTO.getPrefixTitle()).orElse("");
        LoanConditionActionComponent.Builder actionComponent = conditionTemplateMapper.toLoanConditionActionComponent(componentDTO).toBuilder();
        if (StringUtils.isNotBlank(componentDTO.getAmountTitle())) {
            actionComponent.setTitle(titlePrefix.concat(NumberUtil.convertNumberToText(new BigDecimal(componentDTO.getAmountTitle()), LocaleContextHolder.getLocale()))
                    .concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE)));
        } else {
            actionComponent.setTitle(titlePrefix.concat(componentDTO.getTitle()));
        }
        return loanConditionSectionBuilder.setId(dto.getSectionId())
            .setConditionSectionChildId(dto.getSectionChileId())
            .setActionComponent(actionComponent.build()).build();
    }
}