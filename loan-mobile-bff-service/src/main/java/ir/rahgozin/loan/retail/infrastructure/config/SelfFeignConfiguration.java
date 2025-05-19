package ir.rahgozin.loan.retail.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;

public class SelfFeignConfiguration {

    @Bean
    RequestInterceptor globalRequestInterceptor(ObjectMapper objectMapper) {
        return new FeignClientInterceptor(objectMapper);
    }
}