package ir.rahgozin.loan.mobilebff.adapter.condition.impl;

import ir.rahgozin.loan.mobilebff.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.mobilebff.adapter.loanbanner.LoanBannerAdapter;
import ir.rahgozin.loan.mobilebff.service.sectioninquiry.model.BannerDTO;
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
        return loanConditionSectionBuilder.setId(dto.getSectionId())
            .setConditionSectionChildId(dto.getSectionChileId())
            .setBanner(loanBannerAdapter.adaptLoanBanner((BannerDTO) dto.getObject())).build();
    }
}