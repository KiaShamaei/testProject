package ir.rahgozin.loan.retail.utils;

import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditStateScoreDto;
import ir.rahgozin.loan.retail.client.creditengine.model.LoanProductCreditStateDto;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.util.List;

@Profile("test")
public class CreditEngineMockHandler {

    public CreditEngineResponseDto getConditionCreditState(CreditEngineResponseDto.CreditStateScoreStatus status) {
        CreditEngineResponseDto responseDto = new CreditEngineResponseDto();
        CreditStateScoreDto stateScoreDto = new CreditStateScoreDto();
        stateScoreDto.setReason("vip");
        stateScoreDto.setStatus(status);
        responseDto.setState(stateScoreDto);
        responseDto.setAllocationCount(1);
        responseDto.setWhitelistCount(1);
        responseDto.setAvailableAmount(BigDecimal.valueOf(100000000));
        LoanProductCreditStateDto loanProductCreditStateDto = new LoanProductCreditStateDto();
        loanProductCreditStateDto.setStatus(LoanProductCreditStateDto.Status.PASSED);
        loanProductCreditStateDto.setKey("user_passed");
        loanProductCreditStateDto.setValue("true");
        responseDto.setCheckList(List.of(loanProductCreditStateDto));
        return responseDto;
    }
}
