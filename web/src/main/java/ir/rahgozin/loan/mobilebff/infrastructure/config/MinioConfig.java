package ir.rahgozin.loan.mobilebff.infrastructure.config;

import io.minio.MinioClient;
import ir.rahgozin.loan.common.config.SystemConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

@Configuration
@RequiredArgsConstructor
@Log4j2
public class MinioConfig {
    private final SystemConfig systemConfig;

    @Bean
    public MinioClient minioClient() {
        return new MinioClient.Builder()
                .endpoint(systemConfig.getMinioConfig().getAddress())
                .credentials(systemConfig.getMinioConfig().getUsername(), systemConfig.getMinioConfig().getPassword())
                .httpClient(new OkHttpClient()
                        .newBuilder()
                        .connectTimeout(3, TimeUnit.SECONDS)
                        .writeTimeout(5, TimeUnit.MINUTES)
                        .readTimeout(3, TimeUnit.SECONDS)
                        .protocols(Arrays.asList(Protocol.HTTP_1_1))
                        .build())
                .build();
    }
}