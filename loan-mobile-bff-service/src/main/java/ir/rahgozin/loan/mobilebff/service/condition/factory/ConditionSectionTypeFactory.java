package ir.rahgozin.loan.mobilebff.service.condition.factory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.mobilebff.entity.condition.ConditionSection;
import ir.rahgozin.loan.mobilebff.service.condition.dto.ActionComponentDTO;
import ir.rahgozin.loan.mobilebff.service.condition.dto.FooterActionButtonDTO;
import ir.rahgozin.loan.mobilebff.service.condition.dto.MarkdownDTO;
import ir.rahgozin.loan.mobilebff.service.condition.dto.OverviewDTO;
import ir.rahgozin.loan.mobilebff.service.sectioninquiry.model.BannerDTO;

public class ConditionSectionTypeFactory {
    public static Object createDTO(String content, ConditionSection.Type type) {
        return switch (type) {
            case MARKDOWN -> mapToDto(content, MarkdownDTO.class);
            case OVERVIEW -> mapToDto(content, OverviewDTO.class);
            case BANNER -> mapToDto(content, BannerDTO.class);
            case COMPONENT -> mapToDto(content, ActionComponentDTO.class);
            case FOOTER_ACTION_BUTTON -> mapToDto(content, FooterActionButtonDTO.class);
        };
    }

    public static <T> T mapToDto(String content, Class<T> dtoClass) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.readValue(content, dtoClass);
        } catch (JsonProcessingException e) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_DESERIALIZING_CONDITION_SECTION_CONTENT_VALUE);
        }
    }
}
