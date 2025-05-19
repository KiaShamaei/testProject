package ir.rahgozin.loan.retail.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import ir.rahgozin.loan.common.utils.SpringApplicationContext;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;

import static com.github.tomakehurst.wiremock.client.WireMock.*;


@Profile("test")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WireMockFactory {

    static final String CONTENT_TYPE_KEY = "Content-Type";
    static final String CONTENT_TYPE_VALUES = "application/json";
    static WireMockServer wireMockServer;
    static ObjectMapper objectMapper;

    static {
        wireMockServer = SpringApplicationContext.getBean(WireMockServer.class);
        objectMapper = SpringApplicationContext.getBean(ObjectMapper.class);
    }

    public static void stubForAnyRequest(Object responseBody, HttpStatus httpStatus) throws JsonProcessingException {
        wireMockServer.stubFor(any(anyUrl())
                .willReturn(aResponse()
                        .withHeader(CONTENT_TYPE_KEY, CONTENT_TYPE_VALUES)
                        .withBody(objectMapper.writeValueAsString(responseBody))
                        .withStatus(httpStatus.value())));
    }

    public static void stubForPostRequest(String endPoint, Object responseBody, HttpStatus httpStatus) throws JsonProcessingException {
        wireMockServer.stubFor(post(urlEqualTo(endPoint))
                .willReturn(aResponse()
                        .withHeader(CONTENT_TYPE_KEY, CONTENT_TYPE_VALUES)
                        .withBody(objectMapper.writeValueAsString(responseBody))
                        .withStatus(httpStatus.value())));
    }

    public static void stubForPostRequestWithTimeout(String endPoint, Object responseBody) throws JsonProcessingException {
        wireMockServer.stubFor(post(urlEqualTo(endPoint))
                .willReturn(aResponse()
                        .withHeader(CONTENT_TYPE_KEY, CONTENT_TYPE_VALUES)
                        .withBody(objectMapper.writeValueAsString(responseBody))
                        .withStatus(500)
                        .withFixedDelay(1000)));
    }

    public static void stubForPostRequest(String endPoint, Object expectedRequest, Object responseBody, HttpStatus httpStatus) throws JsonProcessingException {
        wireMockServer.stubFor(post(urlEqualTo(endPoint))
                .withRequestBody(equalToJson(objectMapper.writeValueAsString(expectedRequest)))
                .willReturn(aResponse()
                        .withHeader(CONTENT_TYPE_KEY, CONTENT_TYPE_VALUES)
                        .withBody(objectMapper.writeValueAsString(responseBody))
                        .withStatus(httpStatus.value())));
    }

    public static void stubForPostRequestMatching(String endPoint, Object responseBody, HttpStatus httpStatus) throws JsonProcessingException {
        wireMockServer.stubFor(post(urlMatching(endPoint))
                .willReturn(aResponse()
                        .withHeader(CONTENT_TYPE_KEY, CONTENT_TYPE_VALUES)
                        .withBody(objectMapper.writeValueAsString(responseBody))
                        .withStatus(httpStatus.value())));
    }

    public static void stubForGetRequest(String endPoint, Object responseBody, HttpStatus httpStatus) throws JsonProcessingException {
        wireMockServer.stubFor(get(urlEqualTo(endPoint))
                .willReturn(aResponse()
                        .withHeader(CONTENT_TYPE_KEY, CONTENT_TYPE_VALUES)
                        .withBody(objectMapper.writeValueAsString(responseBody))
                        .withStatus(httpStatus.value())));
    }

    public static void stubForGetRequestMatching(String endPoint, Object responseBody, HttpStatus httpStatus) throws JsonProcessingException {
        wireMockServer.stubFor(get(urlMatching(endPoint))
                .willReturn(aResponse()
                        .withHeader(CONTENT_TYPE_KEY, CONTENT_TYPE_VALUES)
                        .withBody(objectMapper.writeValueAsString(responseBody))
                        .withStatus(httpStatus.value())));
    }

    public static void stubForPutRequest(String endPoint, Object responseBody, HttpStatus httpStatus) throws JsonProcessingException {
        wireMockServer.stubFor(put(urlEqualTo(endPoint))
                .willReturn(aResponse()
                        .withHeader(CONTENT_TYPE_KEY, CONTENT_TYPE_VALUES)
                        .withBody(objectMapper.writeValueAsString(responseBody))
                        .withStatus(httpStatus.value())));

    }

    public static void stubForDeleteRequest(String endPoint, Object responseBody, HttpStatus httpStatus) throws JsonProcessingException {
        wireMockServer.stubFor(delete(urlEqualTo(endPoint))
                .willReturn(aResponse()
                        .withHeader(CONTENT_TYPE_KEY, CONTENT_TYPE_VALUES)
                        .withBody(objectMapper.writeValueAsString(responseBody))
                        .withStatus(httpStatus.value())));

    }

    public static WireMockServer getWireMocServer() {
        return wireMockServer;
    }

    public static void restartWireMocServer() {
        if (!wireMockServer.isRunning()) {
            wireMockServer.start();
        }
    }

    public static void resetWireMockServer() {
        if (wireMockServer.isRunning()) {
            wireMockServer.resetAll();
        }
    }

}
