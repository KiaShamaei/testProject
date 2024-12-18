package ir.rahgozin.loan.retail.infrastructure.utils;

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
    private Integer whatIfMaxModes;
    private int productPlanCacheTtl;
    private int productPlanCacheTtlCleanable;
    private int bffConfigurationCacheTtl;
    private int bffConfigurationCacheTtlCleanable;
    private String loanApplicationActionsDatePattern;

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
        String guaranteeImage;
    }
}
