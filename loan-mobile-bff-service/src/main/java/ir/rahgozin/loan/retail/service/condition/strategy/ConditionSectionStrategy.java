package ir.rahgozin.loan.retail.service.condition.strategy;

import ir.rahgozin.loan.retail.adapter.condition.LoanConditionSectionAdapter;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.impl.CreditStateAdapterImpl;
import ir.rahgozin.loan.retail.adapter.condition.impl.*;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.service.condition.dto.*;
import ir.rahgozin.loan.retail.service.sectioninquiry.model.BannerDTO;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Log4j2
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConditionSectionStrategy<T> implements LoanConditionSectionAdapter<T> {

    private final Map<Class<?>, LoanConditionSectionAdapter<?>> adapterMap;

    public ConditionSectionStrategy(
            ActionComponentAdapter actionComponentAdapter,
            MarkdownAdapter markdownAdapter,
            OverviewAdapter overviewAdapter,
            BannerAdapter bannerAdapter,
            FooterActionButtonAdapter footerActionButtonAdapter,
            ApplicationProcessAdapter applicationProcessAdapter,
            CreditStateAdapterImpl creditStateAdapterImpl,
            FailureStateAdapter failureStateAdapter,
            GuarantorComponentAdapter guarantorComponentAdapter,
            HintWrapperAdapter hintWrapperAdapter,
            LoanDetailAdapter loanDetailAdapter
    ) {
        this.adapterMap = new HashMap<>();
        this.adapterMap.put(MarkdownDTO.class, markdownAdapter);
        this.adapterMap.put(OverviewDTO.class, overviewAdapter);
        this.adapterMap.put(BannerDTO.class, bannerAdapter);
        this.adapterMap.put(ActionComponentDTO.class, actionComponentAdapter);
        this.adapterMap.put(ApplicationProcessDTO.class, applicationProcessAdapter);
        this.adapterMap.put(FooterActionButtonDTO.class, footerActionButtonAdapter);
        this.adapterMap.put(CreditStateDTO.class, creditStateAdapterImpl);
        this.adapterMap.put(FailureStateDTO.class, failureStateAdapter);
        this.adapterMap.put(GuarantorComponentDTO.class, guarantorComponentAdapter);
        this.adapterMap.put(HintWrapperDTO.class, hintWrapperAdapter);
        this.adapterMap.put(LoanDetailDTO.class, loanDetailAdapter);
    }

    @Override
    public T adapt(LoanConditionSectionAdapterDTO dto) {
        Class<?> dtoClass = dto.getObject().getClass();
        LoanConditionSectionAdapter<?> adapter = adapterMap.get(dtoClass);
        if (adapter == null) {
            throw new UnsupportedOperationException("Unsupported DTO type: " + dtoClass.getSimpleName());
        }
        return (T) adapter.adapt(dto);
    }
}
