package ir.rahgozin.loan.mobilebff.externalservices.client;

import feign.RequestInterceptor;
import ir.rahgozin.loan.mobilebff.infrastructure.config.FeignClientInterceptor;
import org.springframework.context.annotation.Bean;

public class SelFeignConfiguration {

    @Bean
    RequestInterceptor globalRequestInterceptor() {
        return new FeignClientInterceptor();
    }
}