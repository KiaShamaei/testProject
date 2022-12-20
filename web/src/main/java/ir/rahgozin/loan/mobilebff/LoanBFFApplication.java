package ir.rahgozin.loan.mobilebff;

import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableAsync;

import java.net.InetAddress;
import java.net.UnknownHostException;


@SpringBootApplication
@ComponentScan(basePackages = {"ir.rahgozin.loanbff","ir.rahgozin.loanbff.*"})
@EnableAsync
@Log4j2(topic = "trace")
//@EnableFeignClients(basePackages = "solutions.saman.blu", defaultConfiguration = CustomFeignConfiguration.class)
public class LoanBFFApplication {

    private final Environment env;

    public LoanBFFApplication(Environment env) {
        this.env = env;
    }

    public static void main(String[] args) {
        log.info("second stash");
        SpringApplication.run(LoanBFFApplication.class, args);
        log.info("****************** $ Application Started $ *******************");
    }

    private static void logApplicationStartup(Environment env) {
        String protocol = "http";
        if (env.getProperty("server.ssl.key-store") != null) {
            protocol = "https";
        }
        String serverPort = env.getProperty("server.port");
        String contextPath = env.getProperty("server.servlet.context-path");
        if (StringUtils.isBlank(contextPath)) {
            contextPath = "/";
        }
        String hostAddress = "localhost";
        try {
            hostAddress = InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            log.warn("The host name could not be determined, using `localhost` as fallback");
        }
        log.info(
                        "Application '{}' is running! Access URLs:\t" +
                        "Local: \t\t{}://localhost:{}{}\t" +
                        "External: \t{}://{}:{}{}\t" +
                        "Profile(s):{}",
                env.getProperty("spring.application.name"),
                protocol,
                serverPort,
                contextPath,
                protocol,
                hostAddress,
                serverPort,
                contextPath,
                env.getActiveProfiles());
    }

}
