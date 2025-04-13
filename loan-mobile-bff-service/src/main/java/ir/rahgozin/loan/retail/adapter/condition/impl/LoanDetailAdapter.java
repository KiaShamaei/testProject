package ir.rahgozin.loan.retail.adapter.condition.impl;

import com.blubank.commons.types.util.DateTimeUtils;
import com.blubank.commons.types.util.NumberUtil;
import ir.rahgozin.common.dateutils.PersianDateUtils;
import ir.rahgozin.loan.common.exception.LogUtils;
import ir.rahgozin.loan.retail.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.client.account.AccountFeignHandler;
import ir.rahgozin.loan.retail.client.account.model.GetAccountInfoDto;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.model.mapper.ActionButtonMapper;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.dto.LoanDetailDTO;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanConditionDetails;
import solutions.saman.bluebank.LoanConditionDetailsRow;
import solutions.saman.bluebank.LoanConditionSection;

import java.math.BigDecimal;
import java.text.ParseException;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanDetailAdapter implements LoanConditionSectionAdapter<LoanConditionSection> {
    final ConditionTemplateMapper conditionTemplateMapper;
    final ActionButtonMapper actionButtonMapper;
    final AccountFeignHandler accountFeignHandler;

    @Override
    public LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto) {
        LoanDetailDTO loanDetailDTO = (LoanDetailDTO) dto.getObject();
        ConditionSection conditionSection = (ConditionSection) dto.getBundle().get(ConditionSectionBundle.CONDITION_SECTION);

        LoanConditionDetails.Builder loanDetailBuilder = LoanConditionDetails.newBuilder();
        Optional.ofNullable(loanDetailDTO.getActionButtons()).ifPresent(actionButtons -> {
            log.info("setting action buttons in LoanDetailAdapter");
            actionButtons.forEach(actionButton -> loanDetailBuilder.addActionButtons(actionButtonMapper.toActionButton(actionButton)));
        });

        LoanConditionDetailsRow.Builder detailRowBuilder = LoanConditionDetailsRow.newBuilder();
        Optional.ofNullable(loanDetailDTO.getRows()).ifPresent(rows -> {
            log.info("setting rows in LoanDetailAdapter");
            rows.forEach(row -> {
                detailRowBuilder.setTitle(row.getTitle());
                LoanDetailDTO.Style style = Optional.ofNullable(row.getStyle()).orElse(LoanDetailDTO.Style.UNSPECIFIED);
                detailRowBuilder.setStyle(conditionTemplateMapper.toLoanConditionDetailsRowStyle(style));
                String value = convertValue(row.getValue(), row.getPlaceholders());
                detailRowBuilder.setValue(value);
                loanDetailBuilder.addDetailsRows(detailRowBuilder);
            });
        });

        return LoanConditionSection.newBuilder()
            .setId(dto.getSectionId())
            .setConditionSectionChildId(dto.getSectionChileId())
            .setVisible(conditionSection.getVisibleInFrontEnd())
            .setLoanDetails(loanDetailBuilder)
            .build();
    }

    private String convertValue(String value, List<LoanDetailDTO.Placeholder> placeholders) {
        List<String> adaptedPlaceholders = new LinkedList<>();
        Optional.ofNullable(placeholders).ifPresent(placeholders1 ->
            placeholders1.forEach(placeholder -> {
                switch (placeholder.getType()) {
                    case CIF -> {
                        log.info("getting name using cif {} from account", placeholder.getValue());
                        GetAccountInfoDto accountInfo = accountFeignHandler.getAccountInfo(placeholder.getValue());
                        adaptedPlaceholders.add(accountInfo.getFullName());
                    }
                    case AMOUNT -> {
                        String amount = NumberUtil.convert(new BigDecimal(placeholder.getValue()), LocaleContextHolder.getLocale())
                            .concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE));
                        adaptedPlaceholders.add(amount);
                    }
                    case NUMBER -> {
                        String number = NumberUtil.convert(placeholder.getValue(), LocaleContextHolder.getLocale());
                        adaptedPlaceholders.add(number);
                    }
                    case LOCAL_DATE -> {
                        try {
                            Date date = DateTimeUtils.commonDateStringToDate(placeholder.getValue(), "yyyy-MM-dd");
                            String persianDate = PersianDateUtils.getPersianDateByPattern(date, "yyyy/MM/dd", PersianDateUtils.PERSIAN_LOCALE);
                            adaptedPlaceholders.add(persianDate);
                        } catch (ParseException e) {
                            log.info("catch exception during parsing date {}", placeholder.getValue());
                            String errorPattern = LogUtils.getErrorPattern(e);
                            log.error(errorPattern);
                            adaptedPlaceholders.add(" ");
                        }
                    }
                    default -> adaptedPlaceholders.add(placeholder.getValue());
                }
            }));

        log.info("value: {}, adapted placeholders: {}", value, adaptedPlaceholders);
        return value.formatted(adaptedPlaceholders.toArray());
    }
}
