package ir.rahgozin.loan.retail.infrastructure.config;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;

public class SelFeignConfiguration {

    @Bean
    RequestInterceptor globalRequestInterceptor() {
        return new FeignClientInterceptor();
    }
}