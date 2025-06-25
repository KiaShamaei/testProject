package ir.rahgozin.loan.retail.infrastructure.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.util.Base64;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import ir.rahgozin.loan.common.exception.LogUtils;
import ir.rahgozin.loan.retail.infrastructure.constants.GlobalSystemConstant;
import ir.rahgozin.loan.retail.infrastructure.header.ProfileInfo;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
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
        ProfileInfo profileInfo = null;
        if (requestAttributes.isPresent()) {
            profileInfo = (ProfileInfo) requestAttributes.get().getAttribute(GlobalSystemConstant.PROFILE_INFO, RequestAttributes.SCOPE_REQUEST);
        }

        if (profileInfo != null) {
            try {
                String plainHeader = objectMapper.writeValueAsString(profileInfo);
                String encodedHeader = Base64.encode(plainHeader).toString();
                log.info("set loan request header by plain value: {}, and encoded value:{}", plainHeader, encodedHeader);
                requestTemplate.header(LOAN_REQUEST_HEADER_KEY, encodedHeader);
            } catch (JsonProcessingException e) {
                log.error(LogUtils.getErrorPattern("error during writing loan request header", e));
                throw new IllegalStateException(e);
            }
        }
    }
}