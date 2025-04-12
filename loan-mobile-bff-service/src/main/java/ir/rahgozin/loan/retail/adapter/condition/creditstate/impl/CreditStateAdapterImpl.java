package ir.rahgozin.loan.retail.adapter.condition.creditstate.impl;

import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.CreditStateAdapterFactory;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.infrastructure.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.dto.CreditStateDTO;
import ir.rahgozin.loan.retail.service.condition.dto.CustomerProductDetailDTO;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanConditionSection;
import solutions.saman.bluebank.LoanProductCreditStateAchievement;

import java.util.Objects;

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
        CustomerProductDetailDTO customerProductDetailDTO = (CustomerProductDetailDTO) dto.getBundle().get(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS);
        ConditionSection conditionSection = (ConditionSection) dto.getBundle().get(ConditionSectionBundle.CONDITION_SECTION);

        LoanConditionSection.Builder loanConditionSectionBuilder = LoanConditionSection.newBuilder();
        if (!Objects.isNull(creditState) && customerProductDetailDTO.isCreditEngineInquiryRequired()) {
            LoanProductCreditStateAchievement creditStateAchievement = creditStateAdapterFactory.getAdapterByCreditState(creditState.getState())
                .adapt(dto);
            loanConditionSectionBuilder.setCreditState(creditStateAchievement);
        } else if (!customerProductDetailDTO.isCreditEngineInquiryRequired()) {
            LoanProductCreditStateAchievement creditStateAchievement = creditStateAdapterFactory.getAdapterBasedOnProductStatus(customerProductDetailDTO.isWhiteList())
                .adapt(dto);
            loanConditionSectionBuilder.setCreditState(creditStateAchievement);
        } else {
            ProductStatusDto productStatusDto = (ProductStatusDto) dto.getBundle().get(ConditionSectionBundle.PRODUCT);
            log.info("No credit state found for credit state component adaption, product code: {}, section ID: {}", productStatusDto.getCode(), dto.getSectionId());
        }

        return loanConditionSectionBuilder.setId(dto.getSectionId())
            .setConditionSectionChildId(dto.getSectionChileId())
            .setVisible(conditionSection.getVisibleInFrontEnd())
            .build();
    }
}
