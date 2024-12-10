package ir.rahgozin.loan.retail.config;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.matching.RequestPatternBuilder;
import com.github.tomakehurst.wiremock.recording.RecordSpec;
import com.github.tomakehurst.wiremock.recording.RecordingStatus;
import ir.rahgozin.loan.common.utils.SpringApplicationContext;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class WireMockExtension implements BeforeAllCallback, ExtensionContext.Store.CloseableResource {
    static WireMockServer wireMockServer;
    static boolean isStarted;

    @Override
    public void beforeAll(ExtensionContext extensionContext) {
        if (!isStarted) {
            isStarted = true;
            WireMockConfig wireMockConfig = SpringApplicationContext.getBean(WireMockConfig.class);
            List<WireMockProxy> proxies = wireMockConfig.getProxies();
            if (!CollectionUtils.isEmpty(proxies)) {
                Optional<WireMockProxy> wireMockProxy = proxies.stream().filter(proxy -> proxy.isActive()).findFirst();
                if (wireMockProxy.isPresent()) {
                    WireMockProxy activeProxy = wireMockProxy.get();
                    wireMockServer = wireMockConfig.wireMockServer();
                    if (!wireMockServer.isRunning()) {
                        wireMockServer.start();
                        if (activeProxy.isRecordingEnable()) {
                            wireMockServer.startRecording(captureConfig(activeProxy.getUrl(), true));
                        }
                    }
                }
            }
        }
    }

    @Override
    public void close() {
        if (!Objects.isNull(wireMockServer) && wireMockServer.isRunning()) {
            if (wireMockServer.getRecordingStatus().getStatus().equals(RecordingStatus.Recording)) {
                wireMockServer.stopRecording();
            }
            wireMockServer.stop();
        }
    }

    private RecordSpec captureConfig(String targetUrl, boolean isRecordingEnable) {
        return WireMock.recordSpec()
            .forTarget(targetUrl)
            .onlyRequestsMatching(RequestPatternBuilder.allRequests())
            .captureHeader("Accept")
            .makeStubsPersistent(isRecordingEnable)
            .ignoreRepeatRequests()
            .matchRequestBodyWithEqualToJson(true, true)
            .build();
    }

}
