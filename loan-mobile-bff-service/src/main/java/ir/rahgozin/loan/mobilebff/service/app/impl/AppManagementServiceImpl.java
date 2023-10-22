package ir.rahgozin.loan.mobilebff.service.app.impl;

import ir.rahgozin.loan.mobilebff.service.app.AppManagementService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.base.App;
import solutions.saman.base.RequestContext;
import solutions.saman.base.Version;

import java.util.Objects;
import java.util.Optional;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AppManagementServiceImpl implements AppManagementService {

    @Override
    public String getVersionFormatted(RequestContext context) {
        String appVersion = String.format("%s.%s.%s", Optional.ofNullable(context).map(RequestContext::getApp).map(App::getVersion).map(Version::getMajor).map(Objects::toString).orElse("-"),
            Optional.ofNullable(context).map(RequestContext::getApp).map(App::getVersion).map(Version::getMinor).map(Objects::toString).orElse("-"),
            Optional.ofNullable(context).map(RequestContext::getApp).map(App::getVersion).map(Version::getBuild).map(Objects::toString).orElse("-")
        );
        log.info("appVersion={}", appVersion);
        return appVersion;
    }
}
