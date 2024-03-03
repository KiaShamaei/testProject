package ir.rahgozin.loan.mobilebff.infrastructure.utils;

import ir.rahgozin.loan.common.config.SystemConfig;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.apache.http.client.utils.URIBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.*;
@Setter
@Getter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RequestUtil {

    URI downloadURI;
    URI uploadURI;
    URI mainURI;

    public RequestUtil(SystemConfig systemConfig) {
        downloadURI = URI.create(systemConfig.getMinioConfig().getDownloadAddress());
        uploadURI = URI.create(systemConfig.getMinioConfig().getDownloadAddress());
        mainURI = URI.create(systemConfig.getMinioConfig().getDownloadAddress());
    }

    public URI getAbsoluteDownloadURI(final String... pathSegments) {
        return generateURI(downloadURI, false, pathSegments);
    }

    public URI getAbsoluteDownloadDirectoryURI(final String... pathSegments) {
        return generateURI(downloadURI, true, pathSegments);
    }

    public URI getAbsoluteDownloadURIJava(final String... pathSegments) {
        return generateJavaURI(downloadURI, pathSegments);
    }

    public URI getAbsoluteUploadURI(final String... pathSegments) {
        return generateURI(uploadURI, false, pathSegments);
    }

    public URI getAbsoluteUploadDirectoryURI(final String... pathSegments) {
        return generateURI(uploadURI, true, pathSegments);
    }

    public URI getAbsoluteUploadURIJava(final String... pathSegments) {
        return generateJavaURI(uploadURI, pathSegments);
    }

    public URI getAbsoluteURI(final String... pathSegments) {
        return generateURI(mainURI, false, pathSegments);
    }

    public URI getAbsoluteDirectoryURI(final String... pathSegments) {
        return generateURI(mainURI, true, pathSegments);
    }

    public URI getAbsoluteURIJava(final String... pathSegments) {
        return generateJavaURI(mainURI, pathSegments);
    }

    private final String[] IP_HEADER_CANDIDATES = {
            "X-Forwarded-For",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_X_FORWARDED_FOR",
            "HTTP_X_FORWARDED",
            "HTTP_X_CLUSTER_CLIENT_IP",
            "HTTP_CLIENT_IP",
            "HTTP_FORWARDED_FOR",
            "HTTP_FORWARDED",
            "HTTP_VIA",
            "REMOTE_ADDR"
    };

    public String getClientIpAddress(HttpServletRequest request) {
        for (String header : IP_HEADER_CANDIDATES) {
            String ip = request.getHeader(header);
            if (ip != null && ip.length() != 0 && !"unknown".equalsIgnoreCase(ip)) {
                return ip;
            }
        }
        return request.getRemoteAddr();
    }

    public String getClientIpAddress() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
                .getRequest();
        return getClientIpAddress(request);
    }


    private URI generateURI(URI base, boolean isDirectory, String... pathSegments) {
        try {
            List<String> canonicalPathSegments = new ArrayList(Arrays.asList(pathSegments));
            if (isDirectory) {
                canonicalPathSegments.add("");
            }
            return new URIBuilder()
                    .setScheme(base.getScheme())
                    .setHost(base.getHost())
                    .setPort(base.getPort())
                    .setPathSegments(canonicalPathSegments)
                    .build();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    private URI generateURI(URI base, String... pathSegments) {
        return generateURI(base, false, pathSegments);
    }

    private URI generateJavaURI(URI base, String... pathSegments) {
        try {
            return new URIBuilder().setScheme(base.getScheme()).setPort(base.getPort()).setHost(base.getHost()).setPathSegments(pathSegments).build();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }


}
