package ir.rahgozin.loan.retail.client.account.client;

import ir.rahgozin.loan.retail.client.account.model.Account;
import ir.rahgozin.loan.retail.client.account.model.RedisRequest;
import ir.rahgozin.loan.retail.infrastructure.config.SelfFeignConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Locale;

@FeignClient(value = "accountClient", url = "${address.account}", configuration = SelfFeignConfiguration.class)
public interface AccountFeign {

    @PostMapping("api/v3/customers/inquiry")
    ResponseEntity<Account> inquiryV3(@RequestBody RedisRequest redisRequest, @RequestHeader("Accept-Language") Locale var3);

}