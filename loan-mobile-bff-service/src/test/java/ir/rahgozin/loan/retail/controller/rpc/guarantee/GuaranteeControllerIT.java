package ir.rahgozin.loan.retail.controller.rpc.guarantee;

import com.fasterxml.jackson.core.JsonProcessingException;
import ir.rahgozin.loan.retail.base.BaseIntegrationTest;
import ir.rahgozin.loan.retail.base.TestHelper;
import ir.rahgozin.loan.retail.client.login.LoginService;
import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO;
import ir.rahgozin.loan.retail.config.FeignClientsConstant;
import ir.rahgozin.loan.retail.model.dto.GuaranteeDetailsDTO;
import ir.rahgozin.loan.retail.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.retail.model.enumuration.HintKey;
import ir.rahgozin.loan.retail.utils.WireMockFactory;
import ir.rahgozin.loan.retail.utils.mockhandler.GuaranteeMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.LoanSummaryMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.PartyMockHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import solutions.saman.bluebank.services.LoanGetGuaranteeDetailsRequest;
import solutions.saman.bluebank.services.LoanGetGuaranteeDetailsResponse;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

public class GuaranteeControllerIT extends BaseIntegrationTest {
    @Autowired
    GuaranteeController getGuaranteeDetailController;
    @MockBean
    LoginService loginService;

    @BeforeEach
    void setUp() {
        testHelper.initTPClient();
        testHelper.saveAllHintsAndTheirProfile();
        testHelper.initCifClient(TestHelper.getUSER_CIF());
        when(loginService.getLoanToken())
                .thenReturn("Bearer ".concat(TestHelper.getTOKEN()));
    }

    /**
     * @apiNote : We need to verify that after getGuaranteeDetail API, then check the LoanGetGuaranteeDetailsResponse is filling correctly
     * GIVEN getGuaranteeDetail API with loan summary with "penalty"
     * WHEN calling getGuaranteeDetail API
     * THEN Check fields of details and count of hits
     */
    @Test
    void givenGetGuaranteeRequest_whenHavingLoanGuarantee_thenValidateResponseWithPenalty() throws JsonProcessingException {
        String requestId = UUID.randomUUID().toString();
        LoanGetGuaranteeDetailsRequest request = LoanGetGuaranteeDetailsRequest.newBuilder()
                .setGuaranteeId("12345678")
                .build();

        GuaranteeDetailsDTO loanGuaranteeDTO = GuaranteeMockHandler.mockGetGuaranteeDetailsDTO();
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GUARANTEE_DETAILS.replace("{guaranteeId}", request.getGuaranteeId()),
                loanGuaranteeDTO, HttpStatus.OK);


        CustomerInfoDTO customerInfoDTO = PartyMockHandler.mockCustomer("12345");
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.PARTY_GET_CLIENT_INFO,
                customerInfoDTO, HttpStatus.OK);

        List<LoanSummaryDto> loanSummary = LoanSummaryMockHandler.mockLoanSummaries();
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_SUMMARIES,
                loanSummary, HttpStatus.OK);

        LoanGetGuaranteeDetailsResponse guaranteeDetails = getGuaranteeDetailController.getLoanGuaranteeDetail(requestId, request);
        assertNotNull(guaranteeDetails.getContext());
        assertNotNull(guaranteeDetails.getDetails().getContractNumber());
        assertNotNull(guaranteeDetails.getDetails().getBorrower());
        assertNotNull(guaranteeDetails.getDetails().getIcon());
        assertNotNull(guaranteeDetails.getDetails().getBorrower());
        assertNotNull(guaranteeDetails.getDetails().getAutoRepaymentIntervalText());
        assertNotNull(guaranteeDetails.getDetails().getTitle());

        assertNotNull(guaranteeDetails.getDetails().getAmounts().getPrincipalAmount());
        assertNotNull(guaranteeDetails.getDetails().getAmounts().getTotalOverDueAmount());
        assertNotNull(guaranteeDetails.getDetails().getAmounts().getInstallmentAmount());

        assertNotNull(guaranteeDetails.getDetails().getDates().getLastInstallmentDate());
        assertNotNull(guaranteeDetails.getDetails().getDates().getDisbursalDate());
        assertNotNull(guaranteeDetails.getDetails().getDates().getNextInstallmentDate());

        assertEquals(3, guaranteeDetails.getDetails().getHintsCount());
        assertEquals(guaranteeDetails.getDetails().getHints(0).getId(), HintKey.GUARANTEED_LOAN_OVERDUE.toString());
        assertEquals(guaranteeDetails.getDetails().getHints(1).getId(), HintKey.GUARANTEED_LOAN_MORE_INFO_MESSAGE_ONE.toString());
        assertEquals(guaranteeDetails.getDetails().getHints(2).getId(), HintKey.GUARANTEED_LOAN_MORE_INFO_MESSAGE_TWO.toString());

    }

    /**
     * @apiNote : We need to verify that after getGuaranteeDetail API, then check the LoanGetGuaranteeDetailsResponse is filling correctly
     * GIVEN getGuaranteeDetail API with loan summary with "no penalty"
     * WHEN calling getGuaranteeDetail API
     * THEN Check count of hits
     */
    @Test
    void givenGetGuaranteeRequest_whenHavingLoanGuarantee_thenValidateResponseWithoutPenalty() throws JsonProcessingException {

        String requestId = UUID.randomUUID().toString();
        LoanGetGuaranteeDetailsRequest request = LoanGetGuaranteeDetailsRequest.newBuilder()
                .setGuaranteeId("12345678")
                .build();
        CustomerInfoDTO customerInfoDTO = PartyMockHandler.mockCustomer("12345");
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.PARTY_GET_CLIENT_INFO,
                customerInfoDTO, HttpStatus.OK);

        GuaranteeDetailsDTO loanGuaranteeDTO = GuaranteeMockHandler.mockGetGuaranteeDetailsDTO();
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GUARANTEE_DETAILS.replace("{guaranteeId}", request.getGuaranteeId()),
                loanGuaranteeDTO, HttpStatus.OK);

        List<LoanSummaryDto> loanSummary = LoanSummaryMockHandler.mockLoanSummaries();
        LoanSummaryDto loanSummaryDto = loanSummary.get(0);
        loanSummaryDto.setNumberOfOverdueInstallments(0);
        loanSummary.add(loanSummaryDto);

        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_SUMMARIES,
                loanSummary, HttpStatus.OK);

        LoanGetGuaranteeDetailsResponse guaranteeDetails = getGuaranteeDetailController.getLoanGuaranteeDetail(requestId, request);
        assertEquals(2, guaranteeDetails.getDetails().getHintsCount());
    }

}
