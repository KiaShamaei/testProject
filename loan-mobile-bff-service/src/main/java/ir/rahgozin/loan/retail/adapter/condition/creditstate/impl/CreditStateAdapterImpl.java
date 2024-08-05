package ir.rahgozin.loan.retail.adapter.condition.creditstate.impl;

import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.CreditStateAdapterFactory;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.infrastructure.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.dto.CreditStateDTO;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanConditionSection;
import solutions.saman.bluebank.LoanProductCreditStateAchievement;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreditStateAdapterImpl implements LoanConditionSectionAdapter<LoanConditionSection> {
    final CreditStateAdapterFactory creditStateAdapterFactory;

    @Override
    public LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto) {
        if (!(dto.getObject() instanceof CreditStateDTO)) {
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_CLASS_TYPE_NOT_MATCH);
        }
        CreditEngineResponseDto creditState = (CreditEngineResponseDto) dto.getBundle().get(ConditionSectionBundle.CREDIT_STATE);

        LoanProductCreditStateAchievement creditStateAchievement = creditStateAdapterFactory.getAdapterByCreditState(creditState.getState().getStatus())
                .adapt(dto);

        LoanConditionSection.Builder loanConditionSectionBuilder = LoanConditionSection.newBuilder();
        return loanConditionSectionBuilder.setId(dto.getSectionId())
                .setConditionSectionChildId(dto.getSectionChileId())
                .setCreditState(creditStateAchievement)
                .build();
    }
}
