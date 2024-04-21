package ir.rahgozin.loan.retail.service.loansummary.mapper;

import ir.rahgozin.loan.retail.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.retail.model.dto.ActionButton;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = MapstructConfig.class)
public interface LoanSummaryServiceMapper {

    @Mapping(target = "title", source = "title")
    @Mapping(target = "absoluteAddress", source = "absoluteAddress")
    @Mapping(target = "size", constant = "MEDIUM")
    @Mapping(target = "style", constant = "TEXT")
    @Mapping(target = "disabled", constant = "false")
    ActionButton mapActionButton(@MappingTarget ActionButton actionButton, String title, String absoluteAddress);
}
