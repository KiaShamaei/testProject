package ir.rahgozin.loan.mobilebff.externalservices.login;

import feign.FeignException;
import ir.rahgozin.loan.common.config.SystemConfig;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.common.exception.LogUtils;
import ir.rahgozin.loan.mobilebff.externalservices.login.model.OauthResponseDto;
import ir.rahgozin.loan.mobilebff.externalservices.login.client.OauthClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.text.MessageFormat;

@RequiredArgsConstructor
@Service
@Log4j2
public class LoginServiceImpl implements LoginService {

    private static final String OAUTH_GRANT_TYPE = "grant_type";
    private static final String OAUTH_SCOPE = "scope";
    private static final String OAUTH_CLIENT_ID = "client_id";
    private static final String OAUTH_CLIENT_SECRET = "client_secret";

    private static final String BEARER_STR = "Bearer ";
    private static String cached_token = null;
    private final OauthClient oauthClient;
    private final SystemConfig systemConfig;

    public String getLoanToken() {
        if (cached_token == null) {
            String accessToken;
            try {
                MultiValueMap<String, String> loginData = prepareLoginData();
                OauthResponseDto token = getTokenFromIamServer(loginData);
                accessToken = token.getAccessToken();
            } catch (Exception e) {
                log.error(LogUtils.getErrorPattern(e));
                throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
            }
            cached_token = BEARER_STR + accessToken;
        }
        return cached_token;
    }

    private MultiValueMap<String, String> prepareLoginData() throws FeignException {
        MultiValueMap<String, String> dto = new LinkedMultiValueMap<>();
        dto.add(OAUTH_GRANT_TYPE, systemConfig.getOauthGrantType());
        dto.add(OAUTH_SCOPE, systemConfig.getOauthScope());
        dto.add(OAUTH_CLIENT_ID, systemConfig.getClientId());
        dto.add(OAUTH_CLIENT_SECRET, systemConfig.getClientSecret());

        if (log.isDebugEnabled()) {
            log.debug(MessageFormat.format("the data to send IAM login:{0}", dto));
        }

        return dto;
    }

    private OauthResponseDto getTokenFromIamServer(MultiValueMap<String, ?> requestDto) throws FeignException {
        log.info("Try get token from IAM server");
        ResponseEntity<OauthResponseDto> oauthResponseDtoResponseEntity = oauthClient.login(requestDto);
        OauthResponseDto body = oauthResponseDtoResponseEntity.getBody();
        if (body == null) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
        }
        return body;
    }
}
