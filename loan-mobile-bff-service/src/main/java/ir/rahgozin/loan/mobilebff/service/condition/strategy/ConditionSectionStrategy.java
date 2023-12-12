package ir.rahgozin.loan.mobilebff.service.condition.strategy;

import ir.rahgozin.loan.mobilebff.adapter.condition.ConditionTemplateAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.impl.ActionComponentAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.impl.BannerAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.impl.MarkdownAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.impl.OverviewAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.model.LoanConditionSectionAdapterDTO;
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
        return switch (dto.getClass().getSimpleName()) {
            case "MarkdownDTO" -> markdownAdapter.adapt(dto);
            case "OverviewDTO" -> overviewAdapter.adapt(dto);
            case "BannerDTO" -> bannerAdapter.adapt(dto);
            case "ActionComponentDTO" -> actionComponentAdapter.adapt(dto);
            case "FooterActionButtonDTO" -> null;
            default -> throw new UnsupportedOperationException("Unsupported DTO type: " + dto.getObject().getClass());
        };
    }
}
