package ir.rahgozin.loan.retail.utils.mockhandler;

import ir.rahgozin.loan.retail.base.TestHelper;
import ir.rahgozin.loan.retail.client.login.model.OauthResponseDto;

import java.util.UUID;

public class IAMMockHandler {
    public static OauthResponseDto mockOauthResponseDto() {
        OauthResponseDto oauthResponseDto = new OauthResponseDto();
        oauthResponseDto.setAccessToken(TestHelper.getTOKEN());
        oauthResponseDto.withAccessToken("");
        oauthResponseDto.setRefreshToken("");
        oauthResponseDto.withRefreshToken("");
        oauthResponseDto.setScope("");
        oauthResponseDto.withScope("");
        oauthResponseDto.setIdToken("");
        oauthResponseDto.withIdToken("");
        oauthResponseDto.setTokenType("");
        oauthResponseDto.withTokenType("");
        oauthResponseDto.setExpiresIn(0);
        oauthResponseDto.withExpiresIn(0);
        return oauthResponseDto;
    }
}
