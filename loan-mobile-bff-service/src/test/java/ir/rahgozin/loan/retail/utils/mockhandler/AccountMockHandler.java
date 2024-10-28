package ir.rahgozin.loan.retail.utils.mockhandler;

import com.google.common.collect.Lists;
import ir.rahgozin.loan.retail.client.account.model.Account;
import ir.rahgozin.loan.retail.client.account.model.GetAccountInfoDto;
import org.springframework.context.annotation.Profile;

import java.util.ArrayList;

@Profile("test")
public class AccountMockHandler {

    public GetAccountInfoDto mockGetAccountInfoDto() {
        GetAccountInfoDto getAccountInfoDto = new GetAccountInfoDto();
        getAccountInfoDto.setFirstName("FirstName");
        getAccountInfoDto.setLastName("LastName");
        return getAccountInfoDto;
    }

    public static Account mockAccount() {
        Account account = new Account();
        account.setLastName("FirstName");
        account.setFirstName("LastName");
        account.setAccountValues(Lists.newArrayList());

        ArrayList<Account.RedisAccountValue> redisAccountValues = new ArrayList<>();
        Account.RedisAccountValue redisAccountValue = new Account.RedisAccountValue();
        redisAccountValue.setNumber("611812341234122322");
        redisAccountValue.setStatus(true);
        redisAccountValue.setProductName("SAVINGS");
        redisAccountValue.setBlockDebit(false);
        redisAccountValue.setBlockCredit(false);
        redisAccountValue.setBlock(false);
        redisAccountValue.setIban("611812341234122322");
        redisAccountValue.setProduct("SAVINGS");

        redisAccountValues.add(redisAccountValue);
        account.setRedisAccountValues(redisAccountValues);
        return account;
    }
}
