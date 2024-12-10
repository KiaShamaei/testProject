package ir.rahgozin.loan.retail.base;

import io.minio.MinioClient;
import ir.rahgozin.common.lock.LockCacheService;
import ir.rahgozin.common.lock.LockObject;
import ir.rahgozin.common.lock.RedisConfig;
import ir.rahgozin.loan.retail.LoanBFFApplication;
import ir.rahgozin.loan.retail.config.EmbeddedTestConfig;
import ir.rahgozin.loan.retail.config.TestContainerConfig;
import ir.rahgozin.loan.retail.config.WireMockConfig;
import ir.rahgozin.loan.retail.config.WireMockExtension;
import ir.rahgozin.loan.retail.utils.WireMockFactory;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestTemplate;

import java.util.Locale;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = {LoanBFFApplication.class, WireMockConfig.class})
@ActiveProfiles("test")
@Import({EmbeddedTestConfig.class, TestContainerConfig.class})
@FieldDefaults(level = AccessLevel.PROTECTED)
@ExtendWith(WireMockExtension.class)
public class BaseIntegrationTest {

    @MockBean
    LockCacheService lockCacheService;
    @MockBean
    RedisConfig redisConfig;/*todo remove mocking redis lock*/
    @MockBean
    MinioClient minioClient;
    @Autowired
    @Qualifier("restTemplate")
    RestTemplate restTemplate;

    @Autowired
    TestRestTemplate testRestTemplate;
    @Autowired
    TestHelper testHelper;


    @BeforeEach
    public void initialBeforeEach() {
        TestHelper.initCifClient(TestHelper.USER_CIF);
        when(lockCacheService.lock(any(), any())).thenAnswer(invocation -> {
            LockObject lockObject = invocation.getArgument(0);
            return lockObject.getLockKey();
        });
        LocaleContextHolder.setLocale(new Locale("fa", "IR"));
    }

    @BeforeEach
    protected void clearAllData() {
        testHelper.clearDataBase();
        testHelper.clearALLCaches();
    }

    @AfterEach
    public void destroy() {
        WireMockFactory.resetWireMockServer();
    }

}
