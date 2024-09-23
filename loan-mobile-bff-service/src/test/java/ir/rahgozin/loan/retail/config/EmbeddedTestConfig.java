package ir.rahgozin.loan.retail.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Profile;
import redis.embedded.RedisServer;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.Objects;

@TestConfiguration
@Profile("testembedded")
public class EmbeddedTestConfig {

    private static RedisServer redisServer;
    private static int redisPort;

    public EmbeddedTestConfig(@Value("${spring.redis.port}") int redisPort) {
        EmbeddedTestConfig.redisPort = redisPort;
    }

    public static void startRedisSeverIfNeeded() {
        if (Objects.isNull(redisServer)) {
            EmbeddedTestConfig.redisServer = RedisServer.builder().port(redisPort).setting("maxmemory 50M").build();
            EmbeddedTestConfig.redisServer.start();
        }
    }

    public static void stopRedisServerIfNeeded() {
        if (Objects.nonNull(redisServer)) {
            EmbeddedTestConfig.redisServer.stop();
            EmbeddedTestConfig.redisServer = null;
        }
    }

    @PostConstruct
    public void setup() {
        startRedisSeverIfNeeded();
    }

    @PreDestroy
    public void stopServer() {
        stopRedisServerIfNeeded();
    }
}
