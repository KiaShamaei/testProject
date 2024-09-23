package ir.rahgozin.loan.retail.config;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.common.ConsoleNotifier;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

import java.util.List;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

@TestConfiguration
@ConfigurationProperties(prefix = "wiremock-config")
@Getter
@Setter
@Profile("test")
public class WireMockConfig {
    private List<WireMockProxy> proxies;

    @Bean
    public WireMockServer wireMockServer() {
        return new WireMockServer(options()
                .port(proxies.stream().filter(WireMockProxy::isActive).findFirst().get().getPort())
                .notifier(new ConsoleNotifier(true)));
    }

}
