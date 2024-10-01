package ir.rahgozin.loan.retail.service.condition.strategy;

import ir.rahgozin.loan.retail.adapter.condition.ConditionTemplateAdapter;
import ir.rahgozin.loan.retail.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.impl.CreditStateAdapterImpl;
import ir.rahgozin.loan.retail.adapter.condition.impl.*;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

@Log4j2
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConditionSectionStrategy<T> implements LoanConditionSectionAdapter<T> {
    final ActionComponentAdapter actionComponentAdapter;
    final MarkdownAdapter markdownAdapter;
    final OverviewAdapter overviewAdapter;
    final BannerAdapter bannerAdapter;
    final ConditionTemplateAdapter footerAdapter;
    final FooterActionButtonAdapter footerActionButtonAdapter;
    final ApplicationProcessAdapter applicationProcessAdapter;
    final CreditStateAdapterImpl creditStateAdapterImpl;

    @Override
    public T adapt(LoanConditionSectionAdapterDTO dto) {
        log.info("Adaption is started on dto class by type {}", dto.getObject().getClass());
        return switch (dto.getObject().getClass().getSimpleName()) {
            case "MarkdownDTO" -> (T) markdownAdapter.adapt(dto);
            case "OverviewDTO" -> (T) overviewAdapter.adapt(dto);
            case "BannerDTO" -> (T) bannerAdapter.adapt(dto);
            case "ActionComponentDTO" -> (T) actionComponentAdapter.adapt(dto);
            case "ApplicationProcessDTO" -> (T) applicationProcessAdapter.adapt(dto);
            case "FooterActionButtonDTO" -> (T) footerActionButtonAdapter.adapt(dto);
            case "CreditStateDTO" -> (T) creditStateAdapterImpl.adapt(dto);
            default -> throw new UnsupportedOperationException("Unsupported DTO type {} " + dto.getObject().getClass());
        };
    }
}
