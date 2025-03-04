package ir.rahgozin.loan.retail.repository.condition.entity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.service.condition.dto.*;
import ir.rahgozin.loan.retail.service.sectioninquiry.model.BannerDTO;
import lombok.extern.log4j.Log4j2;

@Log4j2
public enum Type {
    /*Text with markdown*/
    MARKDOWN {
        @Override
        public Object createDTO(String content) {
            return mapToDto(content, MarkdownDTO.class);
        }
    },
    /*Ordered Items */
    OVERVIEW {
        @Override
        public Object createDTO(String content) {
            return mapToDto(content, OverviewDTO.class);
        }
    },
    /*Banner with Action*/
    BANNER {
        @Override
        public Object createDTO(String content) {
            return mapToDto(content, BannerDTO.class);
        }
    },
    /*Component type */
    COMPONENT {
        @Override
        public Object createDTO(String content) {
            return mapToDto(content, ActionComponentDTO.class);
        }
    },
    /*States of loan application workflow */
    LOAN_APPLICATION_PROCESS {
        @Override
        public Object createDTO(String content) {
            return mapToDto(content, ApplicationProcessDTO.class);
        }
    },
    /*Call to Action*/
    FOOTER_ACTION_BUTTON {
        @Override
        public Object createDTO(String content) {
            return mapToDto(content, FooterActionButtonDTO.class);
        }
    },
    /*Credit State*/
    CREDIT_STATE {
        @Override
        public Object createDTO(String content) {
            return mapToDto(content, CreditStateDTO.class);
        }
    },
    /*Failure State*/
    FAILURE_STATE {
        @Override
        public Object createDTO(String content) {
            return mapToDto(content, FailureStateDTO.class);
        }
    },
    /*Guarantor Component*/
    GUARANTOR_COMPONENT {
        @Override
        public Object createDTO(String content) {
            return mapToDto(content, GuarantorComponentDTO.class);
        }
    },
    /*Hint Wrapper*/
    HINT_WRAPPER {
        @Override
        public Object createDTO(String content) {
            return mapToDto(content, HintWrapperDTO.class);
        }
    },
    /*Loan Detail*/
    LOAN_DETAIL {
        @Override
        public Object createDTO(String content) {
            return mapToDto(content, LoanDetailDTO.class);
        }
    };

    public abstract Object createDTO(String content);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    protected <T> T mapToDto(String content, Class<T> dtoClass) {
        try {
            return OBJECT_MAPPER.readValue(content, dtoClass);
        } catch (JsonProcessingException e) {
            log.error("Content for deserializing to POJO is {}",content);
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_DESERIALIZING_CONDITION_SECTION_CONTENT_VALUE);
        }
    }
}
