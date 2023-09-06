package ir.rahgozin.loan.mobilebff.externalservices.account.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Account {

    private String lastName;
    private String firstName;
    private List<RedisAccountValue> redisAccountValues = new ArrayList<>();

    public void setRedisAccountValues(List<RedisAccountValue> redisAccountValues) {
        this.redisAccountValues = redisAccountValues;
    }

    public void setAccountValues(List<RedisAccountValue> redisAccountValues) {
        this.redisAccountValues = redisAccountValues;
    }

    @Data
    public static class RedisAccountValue {
        private String number;
        private Boolean status;
        private String productName;
        private Boolean blockDebit;
        private Boolean blockCredit;
        private Boolean block;
        private String iban;
        private String product;

    }
}
