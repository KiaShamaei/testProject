package ir.rahgozin.loan.mobilebff.adapter.condition;

import solutions.saman.bluebank.LoanConditionSection;

public interface LoanConditionSectionAdapter {
    /**
     * @param dto is one of the condition section types that should be adapted to correspondent one-of in LoanConditionSection
     *            it includes {MarkdownDTO, FooterActionButtonDTO, ActionComponentDTO, BannerDTO, OverviewDTO}
     * @param id, whenever a Section has another section that is related  to it,
     *            this field must be passed to the method, it is the id of another record in the condition section data model
     * @return
     */
    LoanConditionSection adapt(Object dto, String id);

}
