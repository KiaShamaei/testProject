package ir.rahgozin.loan.retail.service.condition.factory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.dto.*;
import ir.rahgozin.loan.retail.service.sectioninquiry.model.BannerDTO;
import ir.rahgozin.loan.retail.infrastructure.utils.PlaceHolderUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConditionSectionTypeFactory {

    final PlaceHolderUtil placeHolderUtil;

    public Object createDTO(ConditionSection conditionSection, Map<ConditionSectionBundle, Object> bundle) {
        String content = conditionSection.getContent();
        if (Boolean.TRUE.equals(conditionSection.getHasPlaceHolder())) {
            Map<String, Object> context = bundle.keySet().stream().collect(Collectors.toMap(ConditionSectionBundle::getPlaceholderName, bundle::get));
            content = placeHolderUtil.render(conditionSection.getContent(), context);
        }
        return switch (conditionSection.getType()) {
            case MARKDOWN -> mapToDto(content, MarkdownDTO.class);
            case OVERVIEW -> mapToDto(content, OverviewDTO.class);
            case BANNER -> mapToDto(content, BannerDTO.class);
            case COMPONENT -> mapToDto(content, ActionComponentDTO.class);
            case LOAN_APPLICATION_PROCESS -> mapToDto(content, ApplicationProcessDTO.class);
            case FOOTER_ACTION_BUTTON -> mapToDto(content, FooterActionButtonDTO.class);
            case CREDIT_STATE -> mapToDto(content, CreditStateDTO.class);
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
