package ir.rahgozin.loan.mobilebff.adapter.condition.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class LoanConditionSectionAdapterDTO {
    /**
     * object is one of the condition section types that should be adapted to correspondent one-of in LoanConditionSection
     * it includes {MarkdownDTO, FooterActionButtonDTO, ActionComponentDTO, BannerDTO, OverviewDTO}
     */
    Object object;

    /**
     * Condition Section ID
     */
    String sectionId;

    /**
     * whenever a Section has another section that is related  to it,
     * this field must be passed to the method, it is the id of another record in the condition section data model
     */
    String sectionChileId;
}
