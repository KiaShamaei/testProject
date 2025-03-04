package ir.rahgozin.loan.retail.service.guarantee;

import com.fasterxml.jackson.core.JsonProcessingException;
import ir.rahgozin.loan.retail.base.BaseIntegrationTest;
import ir.rahgozin.loan.retail.base.TestHelper;
import ir.rahgozin.loan.retail.config.FeignClientsConstant;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.utils.WireMockFactory;
import ir.rahgozin.loan.retail.utils.mockhandler.GuaranteeMockHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import solutions.saman.bluebank.LoanApplicationGuarantorStatus;
import solutions.saman.bluebank.services.LoanApplicationAcceptGuaranteeRequest;
import solutions.saman.bluebank.services.LoanApplicationAcceptGuaranteeResponse;
import solutions.saman.bluebank.services.LoanApplicationRejectGuaranteeRequest;
import solutions.saman.bluebank.services.LoanApplicationRejectGuaranteeResponse;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@FieldDefaults(level = AccessLevel.PRIVATE)
class GuaranteeServiceIT extends BaseIntegrationTest {
    @Autowired
    GuaranteeService guaranteeService;

    @BeforeEach
    void setUp() {
        testHelper.initCifClient(TestHelper.getUSER_CIF());
    }

    @Test
    void givenAcceptGuaranteeRequest_whileGuarantorStatusIsWaitingForApprove_thenAcceptIsSuccessful() throws JsonProcessingException {
        LoanGuaranteeDTO loanGuaranteeBeforeAccept = GuaranteeMockHandler.mockLoanGuaranteeDTO(List.of(GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE,
                GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE));
        loanGuaranteeBeforeAccept.getGuarantorDetail().getGuarantors().get(0).setCif(testHelper.getUSER_CIF());

        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_GUARANTEE, loanGuaranteeBeforeAccept, HttpStatus.OK);

        LoanGuaranteeDTO loanGuaranteeAfterAccept = GuaranteeMockHandler.mockLoanGuaranteeDTO(List.of(GuarantorDTO.GuarantorStatus.APPROVED,
                GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE));
        loanGuaranteeAfterAccept.getGuarantorDetail().getGuarantors().get(0).setCif(testHelper.getUSER_CIF());

        WireMockFactory.stubForPostRequest(FeignClientsConstant.LOAN_POST_ACCEPT_LOAN_GUARANTEE.replace("{guaranteeId}", loanGuaranteeBeforeAccept.getGuaranteeId()),
                loanGuaranteeAfterAccept, HttpStatus.OK);

        String requestId = UUID.randomUUID().toString();
        LoanApplicationAcceptGuaranteeRequest request = LoanApplicationAcceptGuaranteeRequest.newBuilder()
                .setGuaranteeId(loanGuaranteeBeforeAccept.getGuaranteeId()).build();

        LoanApplicationAcceptGuaranteeResponse loanApplicationAcceptGuaranteeResponse = guaranteeService.acceptGuarantee(requestId, request);

        assertEquals(loanGuaranteeBeforeAccept.getGuaranteeId(), loanApplicationAcceptGuaranteeResponse.getLoanGuarantee().getGuaranteeId());
        assertEquals(loanGuaranteeBeforeAccept.getLoanApplicationInfo().getTotalRepaymentAmount().toString(), loanApplicationAcceptGuaranteeResponse.getLoanGuarantee().getTotalRepaymentAmount().getValue().getRawValue());
        assertEquals(loanGuaranteeBeforeAccept.getLoanApplicationInfo().getPrincipalAmount().toString(), loanApplicationAcceptGuaranteeResponse.getLoanGuarantee().getLoanAmount().getValue().getRawValue());
        assertEquals(loanGuaranteeBeforeAccept.getLoanApplicationInfo().getTotalRepaymentAmount().toString(), loanApplicationAcceptGuaranteeResponse.getLoanGuarantee().getGuaranteeAmount().getValue().getRawValue());
        assertEquals(LoanApplicationGuarantorStatus.LOAN_APPLICATION_GUARANTOR_STATUS_APPROVED, loanApplicationAcceptGuaranteeResponse.getLoanGuarantee().getGuaranteeStatus().getRawValue());
    }

    @Test
    void givenRejectGuaranteeRequest_whileGuarantorStatusIsWaitingForApprove_thenRejectIsSuccessful() throws JsonProcessingException {
        LoanGuaranteeDTO loanGuaranteeBeforeReject = GuaranteeMockHandler.mockLoanGuaranteeDTO(List.of(GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE,
                GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE));
        loanGuaranteeBeforeReject.getGuarantorDetail().getGuarantors().get(0).setCif(TestHelper.getUSER_CIF());

        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_GUARANTEE, loanGuaranteeBeforeReject, HttpStatus.OK);

        LoanGuaranteeDTO loanGuaranteeAfterReject = GuaranteeMockHandler.mockLoanGuaranteeDTO(List.of(GuarantorDTO.GuarantorStatus.NOT_APPROVED,
                GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE));
        loanGuaranteeAfterReject.getGuarantorDetail().getGuarantors().get(0).setCif(TestHelper.getUSER_CIF());

        WireMockFactory.stubForPostRequest(FeignClientsConstant.LOAN_POST_REJECT_LOAN_GUARANTEE.replace("{guaranteeId}", loanGuaranteeBeforeReject.getGuaranteeId()),
                loanGuaranteeAfterReject, HttpStatus.OK);

        String requestId = UUID.randomUUID().toString();
        LoanApplicationRejectGuaranteeRequest request = LoanApplicationRejectGuaranteeRequest.newBuilder()
                .setGuaranteeId(loanGuaranteeBeforeReject.getGuaranteeId()).build();

        LoanApplicationRejectGuaranteeResponse loanApplicationRejectGuaranteeResponse = guaranteeService.rejectGuarantee(requestId, request);

        assertEquals(loanGuaranteeBeforeReject.getGuaranteeId(), loanApplicationRejectGuaranteeResponse.getLoanGuarantee().getGuaranteeId());
        assertEquals(loanGuaranteeBeforeReject.getLoanApplicationInfo().getTotalRepaymentAmount().toString(), loanApplicationRejectGuaranteeResponse.getLoanGuarantee().getTotalRepaymentAmount().getValue().getRawValue());
        assertEquals(loanGuaranteeBeforeReject.getLoanApplicationInfo().getPrincipalAmount().toString(), loanApplicationRejectGuaranteeResponse.getLoanGuarantee().getLoanAmount().getValue().getRawValue());
        assertEquals(loanGuaranteeBeforeReject.getLoanApplicationInfo().getTotalRepaymentAmount().toString(), loanApplicationRejectGuaranteeResponse.getLoanGuarantee().getGuaranteeAmount().getValue().getRawValue());
        assertEquals(LoanApplicationGuarantorStatus.LOAN_APPLICATION_GUARANTOR_STATUS_NOT_APPROVED, loanApplicationRejectGuaranteeResponse.getLoanGuarantee().getGuaranteeStatus().getRawValue());
    }
}