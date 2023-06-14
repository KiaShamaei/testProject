package ir.rahgozin.loan.mobilebff.externalservices.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Locale;

@FeignClient(value = "accountClient", url = "${address.account}")
public interface AccountFeign {

    @PostMapping("api/v3/customers/inquiry")
    ResponseEntity<Account> inquiryV3(@RequestBody RedisRequest redisRequest, @RequestHeader("Authorization") String var2, @RequestHeader("Accept-Language") Locale var3);

}