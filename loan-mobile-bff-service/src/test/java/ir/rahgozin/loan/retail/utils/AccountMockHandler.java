package ir.rahgozin.loan.mobilebff.utils;

import ir.rahgozin.loan.loaninterface.externalservice.account.model.GetAccountInfoDto;
import org.springframework.context.annotation.Profile;

@Profile("test")
public class AccountMockHandler {

    public GetAccountInfoDto mockGetAccountInfoDto() {
        GetAccountInfoDto getAccountInfoDto = new GetAccountInfoDto();
        getAccountInfoDto.setFirstName("FirstName");
        getAccountInfoDto.setLastName("LastName");
        return getAccountInfoDto;
    }
}
