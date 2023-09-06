package ir.rahgozin.loan.mobilebff.externalservices.account.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.Objects;

public class RedisRequest {
    @JsonProperty("keyType")
    @NotNull(message = "keyType cannot be null")
    @Pattern(regexp = "[A-Z][A-Z\\d]+", message = "keyType must be one of these options: ACCOUNT, IBAN, CIF, USER, MOBILE, NATIONALCODE")
    private String keyType;
    @JsonProperty("key")
    @NotNull(message = "key cannot be null")
    private String key;

    public RedisRequest() {
    }

    @JsonProperty("keyType")
    public String getKeyType() {
        return this.keyType;
    }

    @JsonProperty("keyType")
    public void setKeyType(String keyType) {
        this.keyType = keyType;
    }

    @JsonProperty("key")
    public String getKey() {
        return this.key;
    }

    @JsonProperty("key")
    public void setKey(String key) {
        this.key = key;
    }

    public String toString() {
        return "RedisRequest{keyTpe='" + this.keyType + '\'' + ", key='" + this.key + '\'' + '}';
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        } else if (o != null && this.getClass() == o.getClass()) {
            RedisRequest that = (RedisRequest) o;
            return Objects.equals(this.keyType, that.keyType) && Objects.equals(this.key, that.key);
        } else {
            return false;
        }
    }

    public int hashCode() {
        return Objects.hash(this.keyType, this.key);
    }

}
