package ir.rahgozin.loan.mobilebff.externalservices.account;

import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.loaninterface.externalservice.account.model.GetAccountInfoDto;
import ir.rahgozin.loan.loaninterface.externalservice.account.port.AccountPort;
import ir.rahgozin.loan.mobilebff.externalservices.account.client.AccountFeign;
import ir.rahgozin.loan.mobilebff.externalservices.account.model.Account;
import ir.rahgozin.loan.mobilebff.externalservices.account.model.RedisRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AccountPortImpl implements AccountPort {
    private final AccountFeign accountFeign;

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
                        || accountValueInquiryResult.getProduct().equals("SAVINGS_QARZ_AL_HASNA"))) {
                    return Optional.of(accountValueInquiryResult);
                }
            }
        }
        return Optional.empty();
    }


}
