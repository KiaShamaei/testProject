package ir.rahgozin.loan.mobilebff.externalservices.client;

import ir.rahgozin.loan.loaninterface.externalservice.model.GetAccountInfoDto;
import ir.rahgozin.loan.loaninterface.externalservice.port.ExternalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExternalServiceImpl implements ExternalService {
    private final AccountFeign accountFeign;

    @Override
    public GetAccountInfoDto getAccountInfo(String cif) {
        var redisRequest = new RedisRequest();
        redisRequest.setKeyType("CIF");
        redisRequest.setKey(cif);
        Account account = accountFeign.inquiryV3(redisRequest).getBody();
        GetAccountInfoDto getAccountInfoDto = new GetAccountInfoDto();
        getAccountInfoDto.setFindingAccountNumber(null);
        getAccountInfoDto.setFirstName(account.getFirstName());
        getAccountInfoDto.setLastName(account.getLastName());
        return getAccountInfoDto;
    }
}
