package ir.rahgozin.loan.retail.adapter.loansummary.mapper;

import ir.rahgozin.loan.retail.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.retail.model.BannerAlert;
import ir.rahgozin.loan.retail.model.dto.ActionButton;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ValueMapping;
import solutions.saman.base.URI;
import solutions.saman.bluebank.LoanAlert;
import solutions.saman.presentation.ActionButtonSize;
import solutions.saman.presentation.ActionButtonStyle;

@Mapper(config = MapstructConfig.class)
public interface LoanSummaryMapper {

    LoanAlert toLoanAlert(BannerAlert bannerAlert);

    @Mapping(target = "title", source = "button.title")
    @Mapping(target = "disabled", source = "button.disabled")
    @Mapping(target = "size", expression = "java(toActionButtonSize(button.getSize()))")
    @Mapping(target = "style", expression = "java(toActionButtonStyle(button.getStyle()))")
    @Mapping(target = "actionUri", expression = "java(toURI(button.getAbsoluteAddress()))")
    solutions.saman.presentation.ActionButton toActionButton(ActionButton button);

    @ValueMapping(target = "ACTION_BUTTON_STYLE_TEXT", source = "TEXT")
    @ValueMapping(target = "ACTION_BUTTON_STYLE_PRIMARY", source = "PRIMARY")
    @ValueMapping(target = "ACTION_BUTTON_STYLE_SECONDARY", source = "SECONDARY")
    @ValueMapping(target = "ACTION_BUTTON_STYLE_TERTIARY", source = "TERTIARY")
    @ValueMapping(target = "ACTION_BUTTON_STYLE_DESTRUCTIVE", source = "DESTRUCTIVE")
    @ValueMapping(target = "ACTION_BUTTON_STYLE_UNSPECIFIED", source = MappingConstants.ANY_UNMAPPED)
    ActionButtonStyle toActionButtonStyle(ActionButton.LoanActionButtonStyle loanActionButtonStyle);

    @ValueMapping(target = "ACTION_BUTTON_SIZE_SMALL", source = "SMALL")
    @ValueMapping(target = "ACTION_BUTTON_SIZE_MEDIUM", source = "MEDIUM")
    @ValueMapping(target = "ACTION_BUTTON_SIZE_UNSPECIFIED", source = MappingConstants.ANY_UNMAPPED)
    ActionButtonSize toActionButtonSize(ActionButton.LoanActionButtonSize loanActionButtonSize);

    default URI toURI(String absoluteAddress) {
        return URI.newBuilder().setAbsoluteString(absoluteAddress).build();
    }
}
