package ir.rahgozin.loan.retail.utils;

import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Profile("test")
public class LoanApplicationMockHandler {
    public List<GetLoanApplicationDto> mockGetLoanApplicationDto() {
        List<GetLoanApplicationDto> getLoanApplicationDtoList = new ArrayList<>();
        GetLoanApplicationDto getLoanApplicationDto1 = new GetLoanApplicationDto();
        getLoanApplicationDto1.setCreditProductCode("10");
        getLoanApplicationDto1.setLoanPrincipalAmount(BigDecimal.valueOf(1_000_000));
        getLoanApplicationDto1.setCreditProductName("test1");
        getLoanApplicationDto1.setInterestRate(BigDecimal.valueOf(12.5));
        getLoanApplicationDto1.setLoanApplicationReference("LN_10004444");
        getLoanApplicationDto1.setLoanApplicationStatus(GetLoanApplicationDto.Status.WAITING_FOR_SIGN);
        getLoanApplicationDto1.setLastInquiryDate(CurrentDateUtils.getCurrentZonedDateTime().minusMinutes(1440));
        GetLoanApplicationDto getLoanApplicationDto2 = new GetLoanApplicationDto();
        getLoanApplicationDto2.setCreditProductCode("20");
        getLoanApplicationDto2.setLoanPrincipalAmount(BigDecimal.valueOf(1_000_000));
        getLoanApplicationDto2.setCreditProductName("test2");
        getLoanApplicationDto2.setInterestRate(BigDecimal.valueOf(12.5));
        getLoanApplicationDto2.setLoanApplicationReference("LN_10004445");
        getLoanApplicationDto2.setLoanApplicationStatus(GetLoanApplicationDto.Status.WAITING_FOR_SIGN);
        getLoanApplicationDto2.setLastInquiryDate(CurrentDateUtils.getCurrentZonedDateTime().minusMonths(1));

        getLoanApplicationDtoList.add(getLoanApplicationDto1);
        getLoanApplicationDtoList.add(getLoanApplicationDto2);
        return getLoanApplicationDtoList;
    }
}
