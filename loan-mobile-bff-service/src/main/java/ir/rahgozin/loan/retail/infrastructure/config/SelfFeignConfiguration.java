package ir.rahgozin.loan.retail.infrastructure.config;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;

public class SelfFeignConfiguration {

    @Bean
    RequestInterceptor globalRequestInterceptor() {
        return new FeignClientInterceptor();
    }
}