package ir.rahgozin.loan.mobilebff.infrastructure.config;


import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackages = {"ir.rahgozin.loan"})
@ConditionalOnProperty(name = "feign.enabled", havingValue = "true")
public class SpringFeignConfig {
}