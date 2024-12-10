package ir.rahgozin.loan.retail.utils.mockhandler;

import ir.rahgozin.loan.retail.client.account.model.GetAccountInfoDto;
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
