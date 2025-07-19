package ir.rahgozin.loan.retail.adapter.condition.impl;

import ir.rahgozin.loan.retail.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.dto.CustomerProductDetailDTO;
import ir.rahgozin.loan.retail.service.condition.dto.HintWrapperDTO;
import ir.rahgozin.loan.retail.service.hint.HintManagementService;
import ir.rahgozin.loan.retail.service.hint.dto.HintProductFilterDto;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanConditionSection;

import java.util.List;
import java.util.Objects;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class HintWrapperAdapter implements LoanConditionSectionAdapter<LoanConditionSection> {
    final HintMapper hintMapper;
    final HintManagementService hintManagementService;

    @Override
    public LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto) {
        HintWrapperDTO hintWrapperDTO = (HintWrapperDTO) dto.getObject();
        CustomerProductDetailDTO customerProductDetailDTO = (CustomerProductDetailDTO) dto.getBundle().get(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS);
        ConditionSection conditionSection = (ConditionSection) dto.getBundle().get(ConditionSectionBundle.CONDITION_SECTION);

        List<Hint> hints;
        if (Objects.isNull(customerProductDetailDTO)) {
            //when it calls by get guarantee template service
            hints = hintManagementService.getHintsByKeysInAndPagesIn(List.of(hintWrapperDTO.getHintKey()), List.of(Hint.Page.GUARANTEE_PAGE));
        } else {
            //when it calls by get condition template service
            HintProductFilterDto hintProductFilterDto = hintMapper.toHintProductFilterDto(customerProductDetailDTO);
            hints = hintManagementService.getHintsByProductFilterAndKeysInAndPagesIn(hintProductFilterDto, List.of(hintWrapperDTO.getHintKey()), List.of(Hint.Page.CONDITION_PAGE));
        }
        log.info("{} hints are fetched in hint wrapper adapter, hint key: {}", hints.size(), hintWrapperDTO.getHintKey());

        LoanConditionSection.Builder sectionBuilder = LoanConditionSection.newBuilder();
        hints.forEach(hint -> sectionBuilder.setConditionHint(hintMapper.mapLoanHint(hint)));

        return sectionBuilder.setId(dto.getSectionId())
                .setVisible(conditionSection.getVisibleInFrontEnd())
                .build();
    }
}
