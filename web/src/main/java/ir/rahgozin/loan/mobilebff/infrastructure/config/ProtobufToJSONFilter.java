package ir.rahgozin.loan.mobilebff.infrastructure.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.protobuf.DescriptorProtos;
import com.google.protobuf.DynamicMessage;
import com.google.protobuf.InvalidProtocolBufferException;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
@Log4j2
public class ProtobufToJSONFilter extends OncePerRequestFilter {
    private static final String PROTOBUF_MEDIA_TYPE = "application/x-protobuf";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (MediaType.APPLICATION_OCTET_STREAM_VALUE.equals(request.getContentType()) || request.getContentType().contains(PROTOBUF_MEDIA_TYPE)) {
            String requestPath = request.getRequestURI();
            ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request);
            filterChain.doFilter(requestWrapper, response);
            byte[] requestBody = requestWrapper.getContentAsByteArray();
            String jsonRequest = convertProtobufToJson(requestBody);

            // Log request details
            Map<String, String> requestDetails = new HashMap<>();
            requestDetails.put("RequestPath", requestPath);
            requestDetails.put("JSONRequest", jsonRequest);
            log.info("Request Details: {}", requestDetails);

            // Capture the response
            ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);
            responseWrapper.copyBodyToResponse();

            byte[] responseBody = responseWrapper.getContentAsByteArray();

            // Convert response protobuf to JSON
            String jsonResponse = convertProtobufToJson(responseBody);

            // Log response details
            Map<String, String> responseDetails = new HashMap<>();
            responseDetails.put("RequestPath", requestPath);
            responseDetails.put("JSONResponse", jsonResponse);
            log.info("Response Details: {}", responseDetails);
        }
    }

    private String convertProtobufToJson(byte[] protobufData) {
        try {
            // Deserialize the protobuf data into a dynamic Message object
            DynamicMessage.Builder messageBuilder = DynamicMessage.newBuilder(DescriptorProtos.DescriptorProto.getDescriptor());
            messageBuilder.mergeFrom(protobufData);
            DynamicMessage message = messageBuilder.build();

            // Convert the Message to JSON using Gson
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            String json = gson.toJson(message.getAllFields());

            return json;
        } catch (InvalidProtocolBufferException e) {
            log.error("Error converting protobuf to JSON: {}", e.getMessage());
            return null;
        }
    }

}
