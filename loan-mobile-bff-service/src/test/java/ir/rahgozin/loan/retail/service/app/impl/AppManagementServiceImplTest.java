package ir.rahgozin.loan.retail.service.app.impl;

import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.service.app.AppManagementService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.base.App;
import solutions.saman.base.RequestContext;
import solutions.saman.base.Version;

import static org.junit.jupiter.api.Assertions.*;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        AppManagementServiceImpl.class,
})
class AppManagementServiceImplTest extends BaseUnitTest {
    @Autowired
    AppManagementService appManagementService;

    @Test
    void givenRequestContext_whenAppVersionIsValid_thenVerifyExpectedVersion() {
        RequestContext requestContext = buildRequestContext(2, 9, 7);
        String versionFormatted1 = appManagementService.getVersionFormatted(requestContext);
        assertEquals("2.9.7", versionFormatted1);

        requestContext = buildRequestContext(221, 34, 0);
        String versionFormatted2 = appManagementService.getVersionFormatted(requestContext);
        assertEquals("221.34.0", versionFormatted2);

        requestContext = buildRequestContext(9, 0, 0);
        String versionFormatted3 = appManagementService.getVersionFormatted(requestContext);
        assertEquals("9.0.0", versionFormatted3);
    }

    @Test
    void givenRequestContext_whenAppVersionIsNull_thenExpectedDefaultExpersionVersion() {
        RequestContext requestContext = RequestContext.getDefaultInstance();
        String versionFormatted = appManagementService.getVersionFormatted(requestContext);
        assertEquals("0.0.0", versionFormatted);
    }

    private RequestContext buildRequestContext(int major, int minor, int build) {
        return RequestContext.newBuilder()
                .setApp(App.newBuilder()
                        .setVersion(Version.newBuilder()
                                .setMajor(major)
                                .setMinor(minor)
                                .setBuild(build)
                                .build())
                        .build())
                .build();
    }

}