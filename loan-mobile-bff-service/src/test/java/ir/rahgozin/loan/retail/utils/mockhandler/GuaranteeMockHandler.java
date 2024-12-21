package ir.rahgozin.loan.retail.utils.mockhandler;

import ir.rahgozin.loan.retail.model.dto.GuarantorDTO.GuarantorStatus;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeRequestDTO;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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
}
