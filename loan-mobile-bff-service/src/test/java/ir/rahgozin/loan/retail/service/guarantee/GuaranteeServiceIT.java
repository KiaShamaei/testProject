package ir.rahgozin.loan.retail.service.guarantee;

import com.fasterxml.jackson.core.JsonProcessingException;
import ir.rahgozin.loan.retail.base.BaseIntegrationTest;
import ir.rahgozin.loan.retail.base.TestHelper;
import ir.rahgozin.loan.retail.client.account.model.Account;
import ir.rahgozin.loan.retail.config.FeignClientsConstant;
import ir.rahgozin.loan.retail.model.dto.GuaranteeDetailsDTO;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanDetailResponseDto;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.model.enumuration.HintKey;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.utils.WireMockFactory;
import ir.rahgozin.loan.retail.utils.mockhandler.AccountMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.GuaranteeMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.HintMockHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import solutions.saman.bluebank.LoanApplicationGuarantorStatus;
import solutions.saman.bluebank.LoanHint;
import solutions.saman.bluebank.services.*;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@FieldDefaults(level = AccessLevel.PRIVATE)
class GuaranteeServiceIT extends BaseIntegrationTest {
    @Autowired
    GuaranteeService guaranteeService;

    @BeforeEach
    void setUp() {
        testHelper.initCifClient(TestHelper.getUSER_CIF());
        testHelper.saveAllHintsAndTheirProfile();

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
    /**
     * @apiNote
     * Integration Test Scenario:
     * GIVEN a LoanGetApplicationGuaranteeDetailsRequest obj with GuaranteeDetailsDTO and "deLinked guarantor"
     * WHEN call getDetails service
     * THEN appropriate Date and Hint must return from Loan service
     */
    @Test
    void givenLoanGetApplicationGuaranteeDetailsRequest_whileGuarantorStatusIsDeLinked_thenAppropriateSettledDateMustReturn() throws JsonProcessingException {

        GuaranteeDetailsDTO guaranteeDetailsDTO = GuaranteeMockHandler.mockGuaranteeDetailsDTOWithDeLinkedGuarantor();

        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GUARANTEE_DETAILS.replace("{guaranteeId}", "1234567890"),
                guaranteeDetailsDTO, HttpStatus.OK);
        Account account = AccountMockHandler.mockAccount();
        WireMockFactory.stubForPostRequest(FeignClientsConstant.ACCOUNT_POST_CUSTOMER_INQUIRY,
                account, HttpStatus.OK);

        LoanGetApplicationGuaranteeDetailsRequest request = LoanGetApplicationGuaranteeDetailsRequest.newBuilder()
                .setGuaranteeId("1234567890").build();

        String requestId = UUID.randomUUID().toString();

        LoanDetailResponseDto loanDetailResponse = GuaranteeMockHandler.mockLoanDetailResponse();
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GUARANTEE_DETAILS_WITH_SETTLED_DATE.replace("{loanApplicationReference}", "1234567890"),
                loanDetailResponse, HttpStatus.OK);

        LoanGetApplicationGuaranteeDetailsResponse response = guaranteeService.getDetails(requestId, request);
        assertNotNull(response.getDetails().getDetailsRows(2).getValue());

        List<LoanHint> hints = response.getDetails().getHintsList();
        Hint expectedHint = HintMockHandler.mockHintList().stream().filter(hint -> hint.getKey().equals(HintKey.LOAN_GUARANTEED_WAS_SETTLED)).findFirst().get();
        assertEquals(expectedHint.getMessage(), hints.get(0).getMessage());
    }

}