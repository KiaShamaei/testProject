package ir.rahgozin.loan.mobilebff.externalservices.login.client;


import feign.Headers;
import ir.rahgozin.loan.mobilebff.externalservices.login.model.OauthResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = "OauthClient", url = "${address.iam}")
public interface OauthClient {

    @PostMapping(value = "")
    @Headers("Content-Type: application/x-www-form-urlencoded")
    ResponseEntity<OauthResponseDto> login(@RequestBody MultiValueMap<String, ?> loginRequestDto);
}
