package ir.rahgozin.loan.retail.client.account;

import ir.rahgozin.loan.retail.client.account.model.GetAccountInfoDto;
import ir.rahgozin.loan.retail.client.account.model.AccountInquiryDTO;
import ir.rahgozin.loan.retail.client.account.model.InquiryKeyType;

public interface AccountFeignHandler {
    GetAccountInfoDto getAccountInfo(String cif);

    AccountInquiryDTO inquiryAccount(InquiryKeyType keyType, String keyValue);
}
