package ir.rahgozin.loan.retail.utils.mockhandler;

import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Profile("test")
public class LoanApplicationMockHandler {
    public List<GetLoanApplicationDto> mockGetLoanApplicationDto() {
        List<GetLoanApplicationDto> getLoanApplicationDtoList = new ArrayList<>();
        GetLoanApplicationDto getLoanApplicationDto1 = new GetLoanApplicationDto();
        GetLoanApplicationDto.GuarantorDetail guarantorDetail1 = new GetLoanApplicationDto.GuarantorDetail();
        getLoanApplicationDto1.setCreditProductCode("10");
        getLoanApplicationDto1.setCif("10003333");
        getLoanApplicationDto1.setLoanPrincipalAmount(BigDecimal.valueOf(1_000_000));
        getLoanApplicationDto1.setCreditProductName("test1");
        getLoanApplicationDto1.setInterestRate(BigDecimal.valueOf(12.5));
        getLoanApplicationDto1.setLoanApplicationReference("LN_10004444");
        getLoanApplicationDto1.setLoanApplicationStatus(GetLoanApplicationDto.Status.WAITING_FOR_SIGN);
        getLoanApplicationDto1.setLastInquiryDate(CurrentDateUtils.getCurrentZonedDateTime().minusMinutes(1440));
        guarantorDetail1.setJourneyType(GetLoanApplicationDto.JourneyType.MOBILE_APP);
        getLoanApplicationDto1.setInquiriesResult(Map.of("SAMAT", Boolean.FALSE, "BOUNCED_CHEQUE", Boolean.FALSE, "SCORE", Boolean.FALSE, "BLU_BLACKLIST", Boolean.FALSE));
        getLoanApplicationDto1.setGuarantorDetail(guarantorDetail1);
        GetLoanApplicationDto getLoanApplicationDto2 = new GetLoanApplicationDto();
        GetLoanApplicationDto.GuarantorDetail guarantorDetail2 = new GetLoanApplicationDto.GuarantorDetail();
        getLoanApplicationDto2.setCreditProductCode("20");
        getLoanApplicationDto2.setCif("10003333");
        getLoanApplicationDto2.setLoanPrincipalAmount(BigDecimal.valueOf(1_000_000));
        getLoanApplicationDto2.setCreditProductName("test2");
        getLoanApplicationDto2.setInterestRate(BigDecimal.valueOf(12.5));
        getLoanApplicationDto2.setLoanApplicationReference("LN_10004445");
        getLoanApplicationDto2.setLoanApplicationStatus(GetLoanApplicationDto.Status.WAITING_FOR_SIGN);
        getLoanApplicationDto2.setLastInquiryDate(CurrentDateUtils.getCurrentZonedDateTime().minusMonths(1));
        guarantorDetail2.setJourneyType(GetLoanApplicationDto.JourneyType.MOBILE_APP);
        getLoanApplicationDto2.setGuarantorDetail(guarantorDetail2);
        getLoanApplicationDtoList.add(getLoanApplicationDto1);
        getLoanApplicationDtoList.add(getLoanApplicationDto2);
        return getLoanApplicationDtoList;
    }

    public static GetLoanApplicationDto mockGetLoanApplicationDto(GetLoanApplicationDto.Status status) {
        GetLoanApplicationDto getLoanApplicationDto = new GetLoanApplicationDto();
        getLoanApplicationDto.setCif("50001234");
        getLoanApplicationDto.setCreditProductCode("10");
        getLoanApplicationDto.setLoanPrincipalAmount(BigDecimal.valueOf(1_000_000));
        getLoanApplicationDto.setCreditProductName("test1");
        getLoanApplicationDto.setInterestRate(BigDecimal.valueOf(12.5));
        getLoanApplicationDto.setLoanApplicationReference("LN_10004444");
        getLoanApplicationDto.setLoanApplicationStatus(status);
        getLoanApplicationDto.setLoanApplicationDate(ZonedDateTime.now());
        getLoanApplicationDto.setLastInquiryDate(ZonedDateTime.now());
        return getLoanApplicationDto;
    }

    public static GetLoanApplicationDto mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status status, int requiredGuarantors, int presentNo) {
        GetLoanApplicationDto getLoanApplicationDto = new GetLoanApplicationDto();
        GetLoanApplicationDto.GuarantorDetail guarantorDetail = new GetLoanApplicationDto.GuarantorDetail();
        getLoanApplicationDto.setCif("50001234");
        getLoanApplicationDto.setCreditProductCode("10");
        getLoanApplicationDto.setLoanPrincipalAmount(BigDecimal.valueOf(1_000_000));
        getLoanApplicationDto.setCreditProductName("test1");
        getLoanApplicationDto.setInterestRate(BigDecimal.valueOf(12.5));
        getLoanApplicationDto.setLoanApplicationReference("LN_10004444");
        getLoanApplicationDto.setLoanApplicationStatus(status);
        getLoanApplicationDto.setLoanApplicationDate(ZonedDateTime.now());
        getLoanApplicationDto.setLastInquiryDate(ZonedDateTime.now());
        ArrayList<GuarantorDTO> guarantorDTOs = mockGuarantorDTOS(status, presentNo);
        guarantorDetail.setGuarantors(guarantorDTOs);
        guarantorDetail.setGuarantorsCount(requiredGuarantors);
        getLoanApplicationDto.setGuarantorDetail(guarantorDetail);
        return getLoanApplicationDto;
    }

    public static ArrayList<GuarantorDTO> mockGuarantorDTOS(GetLoanApplicationDto.Status status, int presentNo) {
        GuarantorDTO.GuarantorStatus guarantorStatus;
        if (Objects.requireNonNull(status) == GetLoanApplicationDto.Status.WAITING_FOR_GUARANTOR_APPROVE) {
            guarantorStatus = GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE;
        } else {
            guarantorStatus = GuarantorDTO.GuarantorStatus.INIT;
        }
        ArrayList<GuarantorDTO> guarantorDTOs = new ArrayList<>();
        for (int i = 0; i < presentNo; i++) {
            GuarantorDTO guarantor = new GuarantorDTO();
            guarantor.setIndex(i);
            guarantor.setCif("5000123" + i);
            guarantor.setStatus(guarantorStatus);
            guarantorDTOs.add(guarantor);
        }
        return guarantorDTOs;
    }

    public static List<GetLoanApplicationDto> mockGetLoanApplicationDtoList() {
        List<GetLoanApplicationDto> getLoanApplicationDtoList = new ArrayList<>();
        GetLoanApplicationDto getLoanApplicationDto1 = new GetLoanApplicationDto();
        getLoanApplicationDto1.setCreditProductCode("10");
        getLoanApplicationDto1.setLoanApplicationDate(CurrentDateUtils.getCurrentZonedDateTime().minusDays(2));
        getLoanApplicationDto1.setCif("500001327");
        getLoanApplicationDto1.setLoanPrincipalAmount(BigDecimal.valueOf(1_000_000));
        getLoanApplicationDto1.setCreditProductName("test1");
        getLoanApplicationDto1.setInterestRate(BigDecimal.valueOf(12.5));
        getLoanApplicationDto1.setLoanApplicationReference("LN_10004444");
        getLoanApplicationDto1.setLoanApplicationStatus(GetLoanApplicationDto.Status.WAITING_FOR_SIGN);
        getLoanApplicationDto1.setLastInquiryDate(CurrentDateUtils.getCurrentZonedDateTime().minusMinutes(1440));

        GetLoanApplicationDto getLoanApplicationDto2 = new GetLoanApplicationDto();
        getLoanApplicationDto2.setCreditProductCode("20");
        getLoanApplicationDto2.setLoanApplicationDate(CurrentDateUtils.getCurrentZonedDateTime().minusDays(2));
        getLoanApplicationDto2.setCif("500001327");
        getLoanApplicationDto2.setLoanPrincipalAmount(BigDecimal.valueOf(2_000_000));
        getLoanApplicationDto2.setCreditProductName("test2");
        getLoanApplicationDto2.setInterestRate(BigDecimal.valueOf(12.5));
        getLoanApplicationDto2.setLoanApplicationReference("LN_10004445");
        getLoanApplicationDto2.setLoanApplicationStatus(GetLoanApplicationDto.Status.ESTABLISHED);
        getLoanApplicationDto2.setLastInquiryDate(CurrentDateUtils.getCurrentZonedDateTime().minusMonths(1));

        GetLoanApplicationDto getLoanApplicationDto3 = new GetLoanApplicationDto();
        getLoanApplicationDto3.setCreditProductCode("30");
        getLoanApplicationDto3.setCif("500001327");
        getLoanApplicationDto3.setLoanApplicationDate(CurrentDateUtils.getCurrentZonedDateTime().minusDays(2));
        getLoanApplicationDto3.setLoanPrincipalAmount(BigDecimal.valueOf(3_000_000));
        getLoanApplicationDto3.setCreditProductName("test3");
        getLoanApplicationDto3.setInterestRate(BigDecimal.valueOf(12.5));
        getLoanApplicationDto3.setLoanApplicationReference("LN_10004445");
        getLoanApplicationDto3.setLoanApplicationStatus(GetLoanApplicationDto.Status.WAITING_FOR_INQUIRY);
        getLoanApplicationDto3.setLastInquiryDate(CurrentDateUtils.getCurrentZonedDateTime().minusMonths(1));

        getLoanApplicationDtoList.add(getLoanApplicationDto1);
        getLoanApplicationDtoList.add(getLoanApplicationDto2);
        getLoanApplicationDtoList.add(getLoanApplicationDto3);
        return getLoanApplicationDtoList;
    }
}
