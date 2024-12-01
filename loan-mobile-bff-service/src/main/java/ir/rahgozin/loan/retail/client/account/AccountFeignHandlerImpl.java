package ir.rahgozin.loan.retail.client.account;

import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.client.account.client.AccountFeign;
import ir.rahgozin.loan.retail.client.account.client.AccountInquiryFeign;
import ir.rahgozin.loan.retail.client.account.model.Account;
import ir.rahgozin.loan.retail.client.account.model.GetAccountInfoDto;
import ir.rahgozin.loan.retail.client.account.model.RedisRequest;
import ir.rahgozin.loan.retail.client.account.model.AccountInquiryDTO;
import ir.rahgozin.loan.retail.client.account.model.InquiryKeyType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AccountFeignHandlerImpl implements AccountFeignHandler {
    private final AccountFeign accountFeign;
    private final AccountInquiryFeign accountInquiryFeign;

    @Override
    public GetAccountInfoDto getAccountInfo(String cif) {
        var redisRequest = new RedisRequest();
        redisRequest.setKeyType("CIF");
        redisRequest.setKey(cif);
        Account account = accountFeign.inquiryV3(redisRequest, Locale.ENGLISH).getBody();
        GetAccountInfoDto getAccountInfoDto = new GetAccountInfoDto();
        getAccountInfoDto.setFindingAccountNumber(getActiveAccountOrThrow(account));
        getAccountInfoDto.setFirstName(account.getFirstName());
        getAccountInfoDto.setLastName(account.getLastName());
        return getAccountInfoDto;
    }


    public String getActiveAccountOrThrow(Account accountInquiryResult) {
        return getActiveAccountNumber(accountInquiryResult)
                .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_INTERNAL_SERVER_ERROR));
    }

    public Optional<String> getActiveAccountNumber(Account accountInquiryResult) {
        return getActiveAccountOf(accountInquiryResult).map(Account.RedisAccountValue::getNumber);
    }


    /*
     * Temporary! better way later
     * */
    public Optional<Account.RedisAccountValue> getActiveAccountOf(Account accountInquiryResult) {
        List<Account.RedisAccountValue> accountValueInquiryResults = accountInquiryResult.getRedisAccountValues();
        if (accountValueInquiryResults != null) {
            for (Account.RedisAccountValue accountValueInquiryResult : accountValueInquiryResults) {
                if (accountValueInquiryResult.getStatus()
                        && (accountValueInquiryResult.getProduct().equals("SAVINGS_SHORT_TERM")
                        || accountValueInquiryResult.getProduct().equals("LEGAL_SAVINGS_SHORT_TERM")
                        || accountValueInquiryResult.getProduct().equals("SAVINGS"))) {
                    return Optional.of(accountValueInquiryResult);
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public AccountInquiryDTO inquiryAccount(InquiryKeyType keyType, String keyValue) {
        return accountInquiryFeign.inquiry(keyType, keyValue, "SAVINGS%2CPARTY%2CCARD");
    }
}
