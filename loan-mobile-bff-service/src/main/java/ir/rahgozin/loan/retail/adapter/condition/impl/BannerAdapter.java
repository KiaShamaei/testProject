package ir.rahgozin.loan.retail.adapter.condition.impl;

import ir.rahgozin.loan.retail.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.adapter.loanbanner.LoanBannerAdapter;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.sectioninquiry.model.BannerDTO;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanConditionSection;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BannerAdapter implements LoanConditionSectionAdapter<LoanConditionSection> {
    final LoanBannerAdapter loanBannerAdapter;

    @Override
    public LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto) {
        LoanConditionSection.Builder loanConditionSectionBuilder = LoanConditionSection.newBuilder();
        ConditionSection conditionSection = (ConditionSection) dto.getBundle().get(ConditionSectionBundle.CONDITION_SECTION);
        return loanConditionSectionBuilder.setId(dto.getSectionId())
            .setConditionSectionChildId(dto.getSectionChileId())
            .setVisible(conditionSection.getVisibleInFrontEnd())
            .setBanner(loanBannerAdapter.adaptLoanBanner((BannerDTO) dto.getObject())).build();
    }
}