package ir.rahgozin.loan.mobilebff.service.condition.strategy;

import ir.rahgozin.loan.mobilebff.adapter.condition.ConditionTemplateAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.impl.ActionComponentAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.impl.BannerAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.impl.MarkdownAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.impl.OverviewAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.mobilebff.service.condition.dto.ActionComponentDTO;
import ir.rahgozin.loan.mobilebff.service.condition.dto.FooterActionButtonDTO;
import ir.rahgozin.loan.mobilebff.service.condition.dto.MarkdownDTO;
import ir.rahgozin.loan.mobilebff.service.condition.dto.OverviewDTO;
import ir.rahgozin.loan.mobilebff.service.sectioninquiry.model.BannerDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import solutions.saman.bluebank.LoanConditionSection;

@Log4j2
@Component
@RequiredArgsConstructor
public class ConditionSectionStrategy implements LoanConditionSectionAdapter {
    final ActionComponentAdapter actionComponentAdapter;
    final MarkdownAdapter markdownAdapter;
    final OverviewAdapter overviewAdapter;
    final BannerAdapter bannerAdapter;
    final ConditionTemplateAdapter footerAdapter;

    @Override
    public LoanConditionSection adapt(LoanConditionSectionAdapterDTO dto) {
        log.info("Adaption is started on dto class by type {}", dto.getObject().getClass().getSimpleName());
        return switch (dto.getObject()) {
            case MarkdownDTO markdownDTO -> markdownAdapter.adapt(dto);
            case OverviewDTO overviewDTO -> overviewAdapter.adapt(dto);
            case BannerDTO bannerDTO -> bannerAdapter.adapt(dto);
            case ActionComponentDTO actionComponentDTO -> actionComponentAdapter.adapt(dto);
            case FooterActionButtonDTO footerActionButtonDTO -> null;
            default -> throw new UnsupportedOperationException("Unsupported DTO type: " + dto.getObject().getClass());
        };
    }
}
