package ir.rahgozin.loan.retail.infrastructure.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import ir.rahgozin.loan.retail.client.login.LoginService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ServiceTypeAuthFeignClientInterceptor implements RequestInterceptor {
    static final String AUTHORIZATION_HEADER = "Authorization";
    final LoginService loginService;

    @Override
    public void apply(RequestTemplate requestTemplate) {
        String token = loginService.getLoanToken();
        requestTemplate.header(AUTHORIZATION_HEADER, token);
    }
}
