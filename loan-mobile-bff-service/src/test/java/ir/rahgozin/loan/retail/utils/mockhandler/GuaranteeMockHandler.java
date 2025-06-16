package ir.rahgozin.loan.retail.utils.mockhandler;
import ir.rahgozin.loan.common.enums.LoanStatusEnum;
import ir.rahgozin.loan.retail.model.dto.*;

import ir.rahgozin.loan.retail.model.dto.GuarantorDTO.GuarantorStatus;
import ir.rahgozin.loan.retail.model.enumuration.ActionStatusEnum;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

@Profile("test")
public class GuaranteeMockHandler {

    public static List<LoanGuaranteeRequestDTO> mockLoanGuaranteeRequestList(GuarantorStatus guarantorStatus) {
        List<LoanGuaranteeRequestDTO> loanGuaranteeRequestDTOList = new ArrayList<>();
        LoanGuaranteeRequestDTO loanGuaranteeRequestDTO = new LoanGuaranteeRequestDTO();
        loanGuaranteeRequestDTO.setGuaranteeId(UUID.randomUUID().toString());
        loanGuaranteeRequestDTO.setLoanApplicationReference("LN_12345678");
        loanGuaranteeRequestDTO.setProductCode("90");
        loanGuaranteeRequestDTO.setLoanAmount(new BigDecimal(120_000_000));
        loanGuaranteeRequestDTO.setGuarantorStatus(guarantorStatus);
        loanGuaranteeRequestDTOList.add(loanGuaranteeRequestDTO);

        return loanGuaranteeRequestDTOList;
    }

    public static LoanGuaranteeDTO mockLoanGuaranteeDTO(List<GuarantorDTO.GuarantorStatus> guarantorStatuses) {
        LoanGuaranteeDTO loanGuaranteeDTO = new LoanGuaranteeDTO();
        loanGuaranteeDTO.setGuaranteeId("1234567890");
        loanGuaranteeDTO.setProductCode("1");
        LoanGuaranteeDTO.GuarantorDetailDto guaranteeDto = new LoanGuaranteeDTO.GuarantorDetailDto();
        ArrayList<GuarantorDTO> guarantors = mockGuarantorDTOS(guarantorStatuses);
        guaranteeDto.setGuarantorsCount(guarantors.size());
        guaranteeDto.setGuarantors(guarantors);
        loanGuaranteeDTO.setGuarantorDetail(guaranteeDto);
        loanGuaranteeDTO.setBorrower(mockBorrowerDto());

        LoanGuaranteeDTO.GuaranteeLoanApplication guaranteeLoanApplication = new LoanGuaranteeDTO.GuaranteeLoanApplication();
        guaranteeLoanApplication.setLoanApplicationReference("LN_12345678");
        guaranteeLoanApplication.setRepaymentAmount(new BigDecimal(10_000_000));
        guaranteeLoanApplication.setNumberOfRepayments(12);
        guaranteeLoanApplication.setPrincipalAmount(new BigDecimal(120_000_000));
        guaranteeLoanApplication.setTotalRepaymentAmount(new BigDecimal(125_000_000));

        loanGuaranteeDTO.setLoanApplicationInfo(guaranteeLoanApplication);
        loanGuaranteeDTO.setGuarantorDetail(guaranteeDto);

        return loanGuaranteeDTO;
    }

    public static LoanGuaranteeDTO.BorrowerDto mockBorrowerDto() {
        LoanGuaranteeDTO.BorrowerDto borrowerDto = new LoanGuaranteeDTO.BorrowerDto();
        borrowerDto.setCif("100033001");
        borrowerDto.setSigned(false);
        DetailedInquiryStatus inquiryDetail = new DetailedInquiryStatus();
        inquiryDetail.setScore(ActionStatusEnum.FAILED);
        borrowerDto.setInquiryDetail(inquiryDetail);
        return borrowerDto;
    }

    public static ArrayList<GuarantorDTO> mockGuarantorDTOS(List<GuarantorDTO.GuarantorStatus> guarantorStatuses) {
        ArrayList<GuarantorDTO> guarantorDTOs = new ArrayList<>();
        IntStream.range(0, guarantorStatuses.size()).forEach(i -> {
            GuarantorDTO guarantor = new GuarantorDTO();
            guarantor.setIndex(i);
            guarantor.setCif("5000123" + i);
            guarantor.setStatus(guarantorStatuses.get(i));
            guarantorDTOs.add(guarantor);
        });
        return guarantorDTOs;
    }

    public static LoanGuaranteeDTO mockLoanGuaranteeDTOWithPreviousStatus(List<GuarantorDTO.GuarantorStatus> guarantorStatuses, List<GuarantorDTO.GuarantorStatus> previousGuarantorStatuses) {
        LoanGuaranteeDTO loanGuaranteeDTO = new LoanGuaranteeDTO();
        loanGuaranteeDTO.setGuaranteeId("1234567890");
        loanGuaranteeDTO.setProductCode("1");
        LoanGuaranteeDTO.GuarantorDetailDto guaranteeDto = new LoanGuaranteeDTO.GuarantorDetailDto();
        ArrayList<GuarantorDTO> guarantors = mockGuarantorDTOSWithPreviousStatus(guarantorStatuses, previousGuarantorStatuses);
        guaranteeDto.setGuarantorsCount(guarantors.size());
        guaranteeDto.setGuarantors(guarantors);
        loanGuaranteeDTO.setGuarantorDetail(guaranteeDto);
        loanGuaranteeDTO.setBorrower(mockBorrowerDto());

        LoanGuaranteeDTO.GuaranteeLoanApplication guaranteeLoanApplication = new LoanGuaranteeDTO.GuaranteeLoanApplication();
        guaranteeLoanApplication.setLoanApplicationReference("LN_12345678");
        guaranteeLoanApplication.setRepaymentAmount(new BigDecimal(10_000_000));
        guaranteeLoanApplication.setNumberOfRepayments(12);
        guaranteeLoanApplication.setPrincipalAmount(new BigDecimal(120_000_000));
        guaranteeLoanApplication.setTotalRepaymentAmount(new BigDecimal(125_000_000));

        loanGuaranteeDTO.setLoanApplicationInfo(guaranteeLoanApplication);
        loanGuaranteeDTO.setGuarantorDetail(guaranteeDto);

        return loanGuaranteeDTO;
    }

    public static ArrayList<GuarantorDTO> mockGuarantorDTOSWithPreviousStatus(List<GuarantorDTO.GuarantorStatus> guarantorStatuses, List<GuarantorDTO.GuarantorStatus> previousGuarantorStatuses) {
        ArrayList<GuarantorDTO> guarantorDTOs = new ArrayList<>();
        IntStream.range(0, guarantorStatuses.size()).forEach(i -> {
            GuarantorDTO guarantor = new GuarantorDTO();
            guarantor.setIndex(i);
            guarantor.setPreviousStatus(previousGuarantorStatuses.get(i));
            guarantor.setCif("5000123" + i);
            guarantor.setStatus(guarantorStatuses.get(i));
            guarantorDTOs.add(guarantor);
        });
        return guarantorDTOs;
    }

    public static GuaranteeDetailsDTO mockGuaranteeDetailsDTOWithDeLinkedGuarantor(){
        GuaranteeDetailsDTO guaranteeDetailsDTO = new GuaranteeDetailsDTO();
        guaranteeDetailsDTO.setLoanApplicationReference("1234567890");
        guaranteeDetailsDTO.setGuarantorStatus(GuaranteeDetailsDTO.GuarantorStatus.DE_LINKED);
        guaranteeDetailsDTO.setLoanPrincipalAmount(BigDecimal.valueOf(2000));
        guaranteeDetailsDTO.setLoanApplicationStatus(GuaranteeDetailsDTO.LoanApplicationStatusEnum.ESTABLISHED);
        LocalDate date = LocalDate.of(2025, 6, 4);
        guaranteeDetailsDTO.setActionDate(date);
        return guaranteeDetailsDTO;

    }

    public static LoanDetailResponseDto mockLoanDetailResponse(){

        LoanDetailResponseDto loanDetailResponse = new LoanDetailResponseDto();
        loanDetailResponse.setLoanStatus(LoanStatusEnum.SETTLED);
        loanDetailResponse.setSettlementDate(LocalDate.of(2025, 6, 4));
        loanDetailResponse.setLoanAccountNumber("1234567890");
        return loanDetailResponse;
    }

    public static GuaranteeDetailsDTO mockGetGuaranteeDetailsDTO() {
        GuaranteeDetailsDTO guaranteeDetailsDTO = new GuaranteeDetailsDTO();
        guaranteeDetailsDTO.setLoanApplicationReference("12345678");
        guaranteeDetailsDTO.setActionDate(LocalDate.of(2025, 6, 9));
        guaranteeDetailsDTO.setLoanApplicationStatus(GuaranteeDetailsDTO.LoanApplicationStatusEnum.ESTABLISHED);
        guaranteeDetailsDTO.setLoanPrincipalAmount(new BigDecimal(120000000));
        return guaranteeDetailsDTO;
    }

    }


