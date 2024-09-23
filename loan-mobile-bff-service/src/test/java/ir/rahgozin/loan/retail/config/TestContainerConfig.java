package ir.rahgozin.loan.retail.config;

import com.redis.testcontainers.RedisContainer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Profile;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.testcontainers.containers.OracleContainer;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.lifecycle.Startables;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration
@Profile("testcontainer")
@Testcontainers
@SpringJUnitConfig
public class TestContainerConfig {

    private static final String ORACLE_XE_IMAGE = "gvenzl/oracle-xe:18.4.0-slim";
    public static final OracleContainer ORACLE_XE_CONTAINER = new OracleContainer(DockerImageName.parse(ORACLE_XE_IMAGE))
            .withExposedPorts(1521)
            .withReuse(true);
    private static final String REDIS_IMAGE = "redis:5.0.3-alpine";
    private static final RedisContainer REDIS_CONTAINER = new RedisContainer(DockerImageName.parse(REDIS_IMAGE))
            .withExposedPorts(6379)
            .withReuse(true);

    static {
        Startables.deepStart(ORACLE_XE_CONTAINER, REDIS_CONTAINER).join();

        System.setProperty("spring.datasource.url", ORACLE_XE_CONTAINER.getJdbcUrl());
        System.setProperty("spring.datasource.username", ORACLE_XE_CONTAINER.getUsername());
        System.setProperty("spring.datasource.password", ORACLE_XE_CONTAINER.getPassword());
        System.setProperty("spring.redis.host", REDIS_CONTAINER.getHost());
        System.setProperty("spring.redis.port", REDIS_CONTAINER.getMappedPort(6379).toString());
    }

}
