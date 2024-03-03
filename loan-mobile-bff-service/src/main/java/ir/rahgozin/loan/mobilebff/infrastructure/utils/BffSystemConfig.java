package ir.rahgozin.loan.mobilebff.infrastructure.utils;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@ConfigurationProperties("application.config")
public class BffSystemConfig {

    private MinioPath minioPath;

    public MinioPath getMinioPath() {
        return minioPath;
    }

    public void setMinioPath(MinioPath minioPath) {
        this.minioPath = minioPath;
    }

    @Setter
    @Getter
    @Component
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class MinioPath {
        String productCard;
        String whiteListProduct;
        String grayListProduct;
        String creditState;
        String loanApplicationProcesses;
    }
}
