package ir.rahgozin.loan.retail.infrastructure.utils;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GlobalAppInfo {
    final BffSystemConfig bffSystemConfig;

    public String getProductCardBaseImagePath() {
        return bffSystemConfig.getMinioPath().getProductCard();
    }

    public String getWhiteListProductImagePath() {
        return bffSystemConfig.getMinioPath().getWhiteListProduct();
    }

    public String getGrayListProductImagePath() {
        return bffSystemConfig.getMinioPath().getGrayListProduct();
    }

    public String getCreditStateImagePath() {
        return bffSystemConfig.getMinioPath().getCreditState();
    }

    public String getLoanApplicationProcessesImagePath() {
        return bffSystemConfig.getMinioPath().getLoanApplicationProcesses();
    }

    public String getGuaranteeImagePath() {
        return bffSystemConfig.getMinioPath().getGuaranteeImage();
    }
}
