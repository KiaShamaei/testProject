package ir.rahgozin.loan.mobilebff.infrastructure.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class FeignClientInterceptor implements RequestInterceptor {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String TOKEN_TYPE = "Bearer ";

    @Override
    public void apply(RequestTemplate requestTemplate) {
        String token = TOKEN_TYPE + SecurityContextHolder.getContext().getAuthentication().getDetails();
        requestTemplate.header(AUTHORIZATION_HEADER, token);
    }
}