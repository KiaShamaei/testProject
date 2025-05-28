package ir.rahgozin.loan.retail.infrastructure.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import ir.rahgozin.loan.common.exception.LogUtils;
import ir.rahgozin.loan.retail.infrastructure.constants.GlobalSystemConstant;
import ir.rahgozin.loan.retail.infrastructure.header.LoanHeaderModel;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import java.util.Optional;

@Log4j2
@RequiredArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FeignClientInterceptor implements RequestInterceptor {

    static String AUTHORIZATION_HEADER = "Authorization";
    static String TOKEN_TYPE = "Bearer ";
    static String LOAN_REQUEST_HEADER_KEY = "x-profile";
    ObjectMapper objectMapper;

    @Override
    public void apply(RequestTemplate requestTemplate) {
        String token = TOKEN_TYPE + SecurityContextHolder.getContext().getAuthentication().getDetails();
        requestTemplate.header(AUTHORIZATION_HEADER, token);
        Optional<RequestAttributes> requestAttributes = Optional.ofNullable(RequestContextHolder.getRequestAttributes());
        var accountNumber = "";
        if (requestAttributes.isPresent()) {
            accountNumber = (String) requestAttributes.get().getAttribute(GlobalSystemConstant.ACCOUNT_ATTRIBUTE_KEY, RequestAttributes.SCOPE_REQUEST);
        }

        if (!StringUtils.isBlank(accountNumber)) {
            try {
                LoanHeaderModel loanHeader = new LoanHeaderModel(accountNumber);
                log.info("set loan request header by value: {}", loanHeader);
                requestTemplate.header(LOAN_REQUEST_HEADER_KEY, objectMapper.writeValueAsString(loanHeader));
            } catch (JsonProcessingException e) {
                log.error(LogUtils.getErrorPattern("error during writing loan request header", e));
                throw new IllegalStateException(e);
            }
        }
    }
}