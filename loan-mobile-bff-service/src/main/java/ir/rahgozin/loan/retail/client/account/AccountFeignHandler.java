package ir.rahgozin.loan.retail.client.account;

import ir.rahgozin.loan.retail.client.account.model.GetAccountInfoDto;

public interface AccountFeignHandler {
    GetAccountInfoDto getAccountInfo(String cif);
}
