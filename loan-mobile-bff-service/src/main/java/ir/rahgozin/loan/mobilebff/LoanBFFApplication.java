package ir.rahgozin.loan.mobilebff;

import lombok.extern.log4j.Log4j2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;


@SpringBootApplication
@ComponentScan(basePackages = {"ir.rahgozin.loan.*"})
@EnableFeignClients(basePackages = {"ir.rahgozin.loan.*"})
@EnableJpaRepositories(basePackages = "ir.rahgozin.*")
@EntityScan(basePackages = {"ir.rahgozin.*"})
@EnableAsync
@Log4j2(topic = "trace")
public class LoanBFFApplication {

    public static void main(String[] args) {
        log.info("second stash");
        SpringApplication.run(LoanBFFApplication.class, args);
        log.info("****************** $ Application Started $ *******************");
    }
}
