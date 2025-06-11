package ir.rahgozin.loan.retail.utils.mockhandler;

import com.google.common.collect.Lists;
import ir.rahgozin.loan.retail.client.account.model.Account;
import ir.rahgozin.loan.retail.client.account.model.AccountInquiryDTO;
import ir.rahgozin.loan.retail.client.account.model.GetAccountInfoDto;
import ir.rahgozin.loan.retail.client.account.model.InquiryKeyType;
import ir.rahgozin.loan.retail.service.guarantor.StatusConstants;
import org.springframework.context.annotation.Profile;

import java.util.ArrayList;
import java.util.List;

@Profile("test")
public class AccountMockHandler {

    public static GetAccountInfoDto mockGetAccountInfoDto() {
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

    public static AccountInquiryDTO mockAccountInquiryDTO(InquiryKeyType inquiryKeyType, String value, String cif) {
        AccountInquiryDTO accountInquiryDTO = new AccountInquiryDTO();
        if (inquiryKeyType.equals(InquiryKeyType.PAN)) {
            AccountInquiryDTO.Card card = new AccountInquiryDTO.Card();
            card.setPan(value);
            card.setStatus("VALID");
            accountInquiryDTO.setCards(List.of(card));
        } else if (inquiryKeyType.equals(InquiryKeyType.IBAN)) {
            AccountInquiryDTO.Saving saving = new AccountInquiryDTO.Saving();
            saving.setCif(cif);
            saving.setAccountNo("52359203");
            saving.setIban(value);
            AccountInquiryDTO.Status status = new AccountInquiryDTO.Status();
            status.setId(StatusConstants.ACTIVATE.getCode());
            saving.setStatus(status);
            accountInquiryDTO.setSavings(List.of(saving));
        }

        AccountInquiryDTO.Party party = new AccountInquiryDTO.Party();
        party.setCif(cif);
        accountInquiryDTO.setParty(party);

        return accountInquiryDTO;
    }
}
