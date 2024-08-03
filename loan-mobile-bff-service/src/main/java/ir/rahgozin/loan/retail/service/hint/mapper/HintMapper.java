package ir.rahgozin.loan.retail.service.hint.mapper;

import ir.rahgozin.loan.retail.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.retail.model.enumuration.AlertLevelEnum;
import ir.rahgozin.loan.retail.model.enumuration.HintPage;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ValueMapping;
import solutions.saman.bluebank.LoanAlertLevel;
import solutions.saman.bluebank.LoanHint;
import solutions.saman.presentation.TextAlignment;

import java.util.List;

@Mapper(config = MapstructConfig.class)
public interface HintMapper {
    List<Hint.Page> toHintPages(List<HintPage> hintPages);

    Hint.Page toHintPage(HintPage hintPage);

    List<LoanHint> toLoanHints(List<Hint> hints);

    @Mapping(target = "level", source = "alertLevel")
    @Mapping(target = "id", source = "key")
    @Mapping(target = "message", source = "message")
    @Mapping(target = "messageAlignment", source = "messageAlignment")
    @Mapping(target = "hasIcon", source = "hasIcon")
    @Mapping(target = "positionNumber", source = "positionNumber")
    LoanHint toLoanHint(Hint hint);

    @ValueMapping(target = "LOAN_ALERT_LEVEL_UNSPECIFIED", source = "UNSPECIFIED")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_INFO", source = "INFO")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_WARNING", source = "WARNING")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_DANGER", source = "DANGER")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_SUCCESS", source = "SUCCESS")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_TRIVIAL", source = "TRIVIAL")
    @ValueMapping(target = "LOAN_ALERT_LEVEL_HIGH_EMPHASIS", source = "HIGH_EMPHASIS")
    @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "LOAN_ALERT_LEVEL_UNSPECIFIED")
    LoanAlertLevel toLoanAlertLevel(AlertLevelEnum alertLevel);

    @ValueMapping(target = "TEXT_ALIGNMENT_UNSPECIFIED", source = "UNSPECIFIED")
    @ValueMapping(target = "TEXT_ALIGNMENT_CENTER", source = "CENTER")
    @ValueMapping(target = "TEXT_ALIGNMENT_LEADING", source = "LEADING")
    @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "TEXT_ALIGNMENT_UNSPECIFIED")
    TextAlignment toTextAlignment(Hint.MessageAlignment messageAlignment);
}
