package ir.rahgozin.loan.mobilebff.client.account;

import ir.rahgozin.loan.mobilebff.client.account.model.GetAccountInfoDto;

public interface AccountService {
    GetAccountInfoDto getAccountInfo(String cif);
}
