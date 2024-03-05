package ir.rahgozin.loan.mobilebff.client.account.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GetAccountInfoDto implements Serializable {
    String findingAccountNumber;
    String firstName;
    String lastName;

    public String getFullName() {
        return getFirstName().concat(" ").concat(getLastName());
    }
}
