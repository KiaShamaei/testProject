package ir.rahgozin.loan.mobilebff.externalservices.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = "accountClient", url = "${address.account}")
public interface AccountFeign {

    @PostMapping("api/v3/customers/inquiry")
    ResponseEntity<Account> inquiryV3(@RequestBody RedisRequest redisRequest);

}