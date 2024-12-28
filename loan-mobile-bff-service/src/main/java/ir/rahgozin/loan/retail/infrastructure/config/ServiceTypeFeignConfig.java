package ir.rahgozin.loan.retail.infrastructure.config;

import feign.RequestInterceptor;
import ir.rahgozin.loan.retail.client.login.LoginService;
import org.springframework.context.annotation.Bean;

public class ServiceTypeFeignConfig {

    @Bean
    RequestInterceptor serviceTypeAuthenticationInterceptor(LoginService loginService) {
        return new ServiceTypeAuthFeignClientInterceptor(loginService);
    }
}
