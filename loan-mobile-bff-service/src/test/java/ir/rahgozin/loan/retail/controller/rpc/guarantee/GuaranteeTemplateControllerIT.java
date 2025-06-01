package ir.rahgozin.loan.retail.controller.rpc.guarantee;

import com.blubank.commons.types.util.NumberUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.constants.SystemConstant;
import ir.rahgozin.loan.retail.base.BaseIntegrationTest;
import ir.rahgozin.loan.retail.client.account.model.Account;
import ir.rahgozin.loan.retail.client.login.LoginService;
import ir.rahgozin.loan.retail.config.FeignClientsConstant;
import ir.rahgozin.loan.retail.controller.rpc.condition.ConditionTemplateController;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.dto.*;
import ir.rahgozin.loan.retail.model.enumuration.ActionStatusEnum;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.repository.condition.ConditionSectionRepository;
import ir.rahgozin.loan.retail.repository.condition.ConditionTemplateRepository;
import ir.rahgozin.loan.retail.repository.condition.ConditionTemplateSectionRepository;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.service.guarantee.GuaranteeTemplateService;
import ir.rahgozin.loan.retail.utils.WireMockFactory;
import ir.rahgozin.loan.retail.utils.mockhandler.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;
import solutions.saman.bluebank.LoanConditionStepStatus;
import solutions.saman.bluebank.LoanGuaranteeTemplateQuery;
import solutions.saman.bluebank.services.LoanGetGuaranteeTemplateRequest;
import solutions.saman.bluebank.services.LoanGetGuaranteeTemplateResponse;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@FieldDefaults(level = AccessLevel.PRIVATE)
class GuaranteeTemplateControllerIT extends BaseIntegrationTest {
    @Autowired
    GuaranteeTemplateController guaranteeTemplateController;
    @Autowired
    ProductMockHandler productMockHandler;
    @Autowired
    ConditionTemplateRepository conditionTemplateRepository;
    @Autowired
    ConditionSectionRepository conditionSectionRepository;
    @Autowired
    ConditionTemplateSectionRepository conditionTemplateSectionRepository;
    @Autowired
    JdbcTemplate jdbcTemplate;
    @Autowired
    TransactionTemplate transactionTemplate;
    @Autowired
    GuaranteeTemplateService guaranteeTemplateService;
    @Autowired
    ConditionTemplateController conditionTemplateController;
    @MockBean
    LoginService loginService;

    @BeforeEach
    void setUp() {
        testHelper.initTPClient();
        testHelper.saveAllHintsAndTheirProfile();
        testHelper.saveRequiredConfigs();
        testHelper.initCifClient(testHelper.getUSER_CIF());
    }

    @Test
    void givenGetGuaranteeTemplateRequest_whenLoanGuaranteeIsWaitingForApprove_thenValidateResponse() throws JsonProcessingException {
        testHelper.initTPClient();
        testHelper.saveGuaranteeWaitingForApprove();
        testHelper.initCifClient(testHelper.getUSER_CIF());

        LoanGuaranteeDTO loanGuaranteeDTO = GuaranteeMockHandler.mockLoanGuaranteeDTO(List.of(GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE,
                GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE));
        loanGuaranteeDTO.getGuarantorDetail().getGuarantors().get(0).setCif(testHelper.getUSER_CIF());
        loanGuaranteeDTO.getLoanApplicationInfo().setStatus(LoanGuaranteeDTO.LoanApplicationStatusEnum.WAITING_FOR_APPROVE);
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_GUARANTEE,
                loanGuaranteeDTO, HttpStatus.OK);

        Account account = AccountMockHandler.mockAccount();
        WireMockFactory.stubForPostRequest(FeignClientsConstant.ACCOUNT_POST_CUSTOMER_INQUIRY,
                account, HttpStatus.OK);

        String requestId = UUID.randomUUID().toString();
        LoanGetGuaranteeTemplateRequest request = LoanGetGuaranteeTemplateRequest.newBuilder()
                .setLoanGuaranteeTemplateQuery(LoanGuaranteeTemplateQuery
                        .newBuilder().setGuaranteeId(loanGuaranteeDTO.getGuaranteeId()))
                .build();
        LoanGetGuaranteeTemplateResponse guaranteeTemplate = guaranteeTemplateController.getGuaranteeTemplate(requestId, request);

        assertEquals(2, guaranteeTemplate.getLoanGuaranteeTemplate().getFooter().getActionButtonsCount());
        assertEquals(2, guaranteeTemplate.getLoanGuaranteeTemplate().getSectionsCount());
        assertFalse(guaranteeTemplate.getLoanGuaranteeTemplate().getHeader().getTitle().isBlank());
        assertEquals(6, guaranteeTemplate.getLoanGuaranteeTemplate().getSections(0).getLoanDetails().getDetailsRowsCount());
        String expectedLoanAmount = NumberUtil.convert(loanGuaranteeDTO.getLoanApplicationInfo().getPrincipalAmount(), new Locale(SystemConstant.LOCALE_FA)).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE));
        assertEquals(expectedLoanAmount, guaranteeTemplate.getLoanGuaranteeTemplate().getSections(0).getLoanDetails().getDetailsRows(0).getValue());
        assertEquals(account.getFirstName() + " " + account.getLastName(), guaranteeTemplate.getLoanGuaranteeTemplate().getSections(0).getLoanDetails().getDetailsRows(1).getValue());
        String expectedRepaymentNumber = NumberUtil.convert(String.valueOf(loanGuaranteeDTO.getLoanApplicationInfo().getNumberOfRepayments()), new Locale(SystemConstant.LOCALE_FA));
        assertTrue(guaranteeTemplate.getLoanGuaranteeTemplate().getSections(0).getLoanDetails().getDetailsRows(2).getValue().contains(expectedRepaymentNumber));
        String expectedGuarantorCount = NumberUtil.convert(String.valueOf(loanGuaranteeDTO.getGuarantorDetail().getGuarantorsCount()), new Locale(SystemConstant.LOCALE_FA));
        assertTrue(guaranteeTemplate.getLoanGuaranteeTemplate().getSections(0).getLoanDetails().getDetailsRows(5).getValue().contains(expectedGuarantorCount));
        assertEquals(3, guaranteeTemplate.getLoanGuaranteeTemplate().getSections(1).getStateOverview().getStepsCount());
        assertEquals(LoanConditionStepStatus.LOAN_CONDITION_STEP_STATUS_IN_PROGRESS, guaranteeTemplate.getLoanGuaranteeTemplate().getSections(1).getStateOverview().getSteps(0).getStatus());
    }

    @Test
    void givenGetGuaranteeTemplateRequest_whenLoanGuaranteeIsWaitingForOtherApprove_thenValidateResponse() throws JsonProcessingException {
        testHelper.initTPClient();
        testHelper.saveGuaranteeWaitingForOtherApprove();
        testHelper.initCifClient(testHelper.getUSER_CIF());

        LoanGuaranteeDTO loanGuaranteeDTO = GuaranteeMockHandler.mockLoanGuaranteeDTO(List.of(GuarantorDTO.GuarantorStatus.APPROVED,
                GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE));
        loanGuaranteeDTO.getGuarantorDetail().getGuarantors().get(0).setCif(testHelper.getUSER_CIF());
        loanGuaranteeDTO.getLoanApplicationInfo().setStatus(LoanGuaranteeDTO.LoanApplicationStatusEnum.WAITING_FOR_APPROVE);
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_GUARANTEE,
                loanGuaranteeDTO, HttpStatus.OK);

        Account account = AccountMockHandler.mockAccount();
        WireMockFactory.stubForPostRequest(FeignClientsConstant.ACCOUNT_POST_CUSTOMER_INQUIRY,
                account, HttpStatus.OK);

        String requestId = UUID.randomUUID().toString();
        LoanGetGuaranteeTemplateRequest request = LoanGetGuaranteeTemplateRequest.newBuilder()
                .setLoanGuaranteeTemplateQuery(LoanGuaranteeTemplateQuery
                        .newBuilder().setGuaranteeId(loanGuaranteeDTO.getGuaranteeId()))
                .build();
        LoanGetGuaranteeTemplateResponse guaranteeTemplate = guaranteeTemplateController.getGuaranteeTemplate(requestId, request);

        assertEquals(2, guaranteeTemplate.getLoanGuaranteeTemplate().getFooter().getActionButtonsCount());
        assertEquals(3, guaranteeTemplate.getLoanGuaranteeTemplate().getSectionsCount());
        assertEquals(3, guaranteeTemplate.getLoanGuaranteeTemplate().getSections(2).getStateOverview().getStepsCount());
        assertEquals(LoanConditionStepStatus.LOAN_CONDITION_STEP_STATUS_DONE, guaranteeTemplate.getLoanGuaranteeTemplate().getSections(2).getStateOverview().getSteps(0).getStatus());
        assertEquals(LoanConditionStepStatus.LOAN_CONDITION_STEP_STATUS_IN_PROGRESS, guaranteeTemplate.getLoanGuaranteeTemplate().getSections(2).getStateOverview().getSteps(1).getStatus());
    }

    @Test
    void givenGetGuaranteeTemplateRequest_whenGuarantorAndCustomerInquiryRejected_thenValidateResponse() throws JsonProcessingException {
        testHelper.initTPClient();
        testHelper.saveGuaranteeInquiryRejectedGuarantorAndCustomer();
        testHelper.initCifClient(testHelper.getUSER_CIF());

        LoanGuaranteeDTO loanGuaranteeDTO = GuaranteeMockHandler.mockLoanGuaranteeDTO(List.of(GuarantorDTO.GuarantorStatus.INQUIRY_REJECTED,
                GuarantorDTO.GuarantorStatus.INQUIRY_ACCEPTED));
        loanGuaranteeDTO.getLoanApplicationInfo().setStatus(LoanGuaranteeDTO.LoanApplicationStatusEnum.INQUIRY_REJECTED);
        loanGuaranteeDTO.getGuarantorDetail().getGuarantors().get(0).setCif(testHelper.getUSER_CIF());
        loanGuaranteeDTO.getGuarantorDetail().getGuarantors().get(0).setStatus(GuarantorDTO.GuarantorStatus.INQUIRY_REJECTED);
        DetailedInquiryStatus detailedInquiryStatus = new DetailedInquiryStatus();
        detailedInquiryStatus.setScore(ActionStatusEnum.FAILED);
        loanGuaranteeDTO.getGuarantorDetail().getGuarantors().get(0).setInquiryDetail(detailedInquiryStatus);

        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_GUARANTEE,
                loanGuaranteeDTO, HttpStatus.OK);

        Account account = AccountMockHandler.mockAccount();
        WireMockFactory.stubForPostRequest(FeignClientsConstant.ACCOUNT_POST_CUSTOMER_INQUIRY,
                account, HttpStatus.OK);

        String requestId = UUID.randomUUID().toString();
        LoanGetGuaranteeTemplateRequest request = LoanGetGuaranteeTemplateRequest.newBuilder()
                .setLoanGuaranteeTemplateQuery(LoanGuaranteeTemplateQuery
                        .newBuilder().setGuaranteeId(loanGuaranteeDTO.getGuaranteeId()))
                .build();
        LoanGetGuaranteeTemplateResponse guaranteeTemplate = guaranteeTemplateController.getGuaranteeTemplate(requestId, request);

        assertEquals(2, guaranteeTemplate.getLoanGuaranteeTemplate().getFooter().getActionButtonsCount());
        assertEquals(2, guaranteeTemplate.getLoanGuaranteeTemplate().getSectionsCount());
        assertEquals(3, guaranteeTemplate.getLoanGuaranteeTemplate().getSections(1).getStateOverview().getStepsCount());
        assertEquals(LoanConditionStepStatus.LOAN_CONDITION_STEP_STATUS_DONE, guaranteeTemplate.getLoanGuaranteeTemplate().getSections(1).getStateOverview().getSteps(0).getStatus());
        assertEquals(LoanConditionStepStatus.LOAN_CONDITION_STEP_STATUS_FAILED, guaranteeTemplate.getLoanGuaranteeTemplate().getSections(1).getStateOverview().getSteps(1).getStatus());
    }

    @Test
    void givenGetGuaranteeTemplateRequest_whenOtherGuarantorsAndCustomerInquiryRejected_thenValidateResponse() throws JsonProcessingException {
        testHelper.initTPClient();
        testHelper.saveGuaranteeInquiryRejectedOtherGuarantorsAndCustomer();
        testHelper.initCifClient(testHelper.getUSER_CIF());

        LoanGuaranteeDTO loanGuaranteeDTO = GuaranteeMockHandler.mockLoanGuaranteeDTO(List.of(GuarantorDTO.GuarantorStatus.INQUIRY_ACCEPTED,
                GuarantorDTO.GuarantorStatus.INQUIRY_REJECTED));
        loanGuaranteeDTO.getLoanApplicationInfo().setStatus(LoanGuaranteeDTO.LoanApplicationStatusEnum.INQUIRY_REJECTED);
        loanGuaranteeDTO.getGuarantorDetail().getGuarantors().get(0).setCif(testHelper.getUSER_CIF());
        loanGuaranteeDTO.getGuarantorDetail().getGuarantors().get(1).setStatus(GuarantorDTO.GuarantorStatus.INQUIRY_REJECTED);
        DetailedInquiryStatus detailedInquiryStatus = new DetailedInquiryStatus();
        detailedInquiryStatus.setScore(ActionStatusEnum.FAILED);
        loanGuaranteeDTO.getGuarantorDetail().getGuarantors().get(1).setInquiryDetail(detailedInquiryStatus);

        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_GUARANTEE,
                loanGuaranteeDTO, HttpStatus.OK);

        Account account = AccountMockHandler.mockAccount();
        WireMockFactory.stubForPostRequest(FeignClientsConstant.ACCOUNT_POST_CUSTOMER_INQUIRY,
                account, HttpStatus.OK);

        String requestId = UUID.randomUUID().toString();
        LoanGetGuaranteeTemplateRequest request = LoanGetGuaranteeTemplateRequest.newBuilder()
                .setLoanGuaranteeTemplateQuery(LoanGuaranteeTemplateQuery
                        .newBuilder().setGuaranteeId(loanGuaranteeDTO.getGuaranteeId()))
                .build();
        LoanGetGuaranteeTemplateResponse guaranteeTemplate = guaranteeTemplateController.getGuaranteeTemplate(requestId, request);

        assertEquals(2, guaranteeTemplate.getLoanGuaranteeTemplate().getFooter().getActionButtonsCount());
        assertEquals(2, guaranteeTemplate.getLoanGuaranteeTemplate().getSectionsCount());
        assertEquals(3, guaranteeTemplate.getLoanGuaranteeTemplate().getSections(1).getStateOverview().getStepsCount());
        assertEquals(LoanConditionStepStatus.LOAN_CONDITION_STEP_STATUS_DONE, guaranteeTemplate.getLoanGuaranteeTemplate().getSections(1).getStateOverview().getSteps(0).getStatus());
        assertEquals(LoanConditionStepStatus.LOAN_CONDITION_STEP_STATUS_FAILED, guaranteeTemplate.getLoanGuaranteeTemplate().getSections(1).getStateOverview().getSteps(1).getStatus());
    }

    @Test
    void givenGetGuaranteeTemplateRequest_whenGuarantorAndCustomerInquiryRejectedWithPlaceholder_thenValidateResponse() throws JsonProcessingException {
        testHelper.initTPClient();
        testHelper.saveGuaranteeInquiryRejectedGuarantorAndCustomerWithPlaceholder();
        testHelper.initCifClient(testHelper.getUSER_CIF());

        LoanGuaranteeDTO loanGuaranteeDTO = GuaranteeMockHandler.mockLoanGuaranteeDTO(List.of(GuarantorDTO.GuarantorStatus.INQUIRY_REJECTED,
                GuarantorDTO.GuarantorStatus.INQUIRY_REJECTED));
        loanGuaranteeDTO.getLoanApplicationInfo().setStatus(LoanGuaranteeDTO.LoanApplicationStatusEnum.INQUIRY_REJECTED);
        loanGuaranteeDTO.getGuarantorDetail().getGuarantors().get(0).setCif(testHelper.getUSER_CIF());
        loanGuaranteeDTO.getGuarantorDetail().getGuarantors().get(0).setStatus(GuarantorDTO.GuarantorStatus.INQUIRY_REJECTED);
        DetailedInquiryStatus detailedInquiryStatus = new DetailedInquiryStatus();
        detailedInquiryStatus.setSamat(ActionStatusEnum.FAILED);
        detailedInquiryStatus.setBouncedCheque(ActionStatusEnum.FAILED);
        loanGuaranteeDTO.getGuarantorDetail().getGuarantors().get(0).setInquiryDetail(detailedInquiryStatus);

        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_GUARANTEE,
                loanGuaranteeDTO, HttpStatus.OK);

        Account account = AccountMockHandler.mockAccount();
        WireMockFactory.stubForPostRequest(FeignClientsConstant.ACCOUNT_POST_CUSTOMER_INQUIRY,
                account, HttpStatus.OK);

        String requestId = UUID.randomUUID().toString();
        LoanGetGuaranteeTemplateRequest request = LoanGetGuaranteeTemplateRequest.newBuilder()
                .setLoanGuaranteeTemplateQuery(LoanGuaranteeTemplateQuery
                        .newBuilder().setGuaranteeId(loanGuaranteeDTO.getGuaranteeId()))
                .build();
        LoanGetGuaranteeTemplateResponse guaranteeTemplate = guaranteeTemplateController.getGuaranteeTemplate(requestId, request);

        assertEquals(2, guaranteeTemplate.getLoanGuaranteeTemplate().getFooter().getActionButtonsCount());
        assertEquals(2, guaranteeTemplate.getLoanGuaranteeTemplate().getSectionsCount());
        assertEquals(3, guaranteeTemplate.getLoanGuaranteeTemplate().getSections(1).getStateOverview().getStepsCount());
        assertEquals(LoanConditionStepStatus.LOAN_CONDITION_STEP_STATUS_DONE, guaranteeTemplate.getLoanGuaranteeTemplate().getSections(1).getStateOverview().getSteps(0).getStatus());
        assertEquals(LoanConditionStepStatus.LOAN_CONDITION_STEP_STATUS_FAILED, guaranteeTemplate.getLoanGuaranteeTemplate().getSections(1).getStateOverview().getSteps(1).getStatus());
    }

    @Test
    void givenGetGuaranteeTemplateRequest_whenGuarantorSignedAndOtherGuarantorDoesNotSignedYet_thenValidateResponse() throws JsonProcessingException {
        testHelper.initTPClient();
        testHelper.saveGuaranteeWaitingForEstablish();
        testHelper.initCifClient(testHelper.getUSER_CIF());

        LoanGuaranteeDTO loanGuaranteeDTO = GuaranteeMockHandler.mockLoanGuaranteeDTO(List.of(GuarantorDTO.GuarantorStatus.SIGNED,
                GuarantorDTO.GuarantorStatus.WAITING_FOR_SIGN));
        loanGuaranteeDTO.getLoanApplicationInfo().setStatus(LoanGuaranteeDTO.LoanApplicationStatusEnum.WAITING_FOR_SIGN);
        loanGuaranteeDTO.getGuarantorDetail().getGuarantors().get(0).setCif(testHelper.getUSER_CIF());
        loanGuaranteeDTO.getBorrower().setSigned(true);
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_GUARANTEE,
                loanGuaranteeDTO, HttpStatus.OK);

        Account account = AccountMockHandler.mockAccount();
        WireMockFactory.stubForPostRequest(FeignClientsConstant.ACCOUNT_POST_CUSTOMER_INQUIRY,
                account, HttpStatus.OK);

        String requestId = UUID.randomUUID().toString();
        LoanGetGuaranteeTemplateRequest request = LoanGetGuaranteeTemplateRequest.newBuilder()
                .setLoanGuaranteeTemplateQuery(LoanGuaranteeTemplateQuery
                        .newBuilder().setGuaranteeId(loanGuaranteeDTO.getGuaranteeId()))
                .build();
        LoanGetGuaranteeTemplateResponse guaranteeTemplate = guaranteeTemplateController.getGuaranteeTemplate(requestId, request);

        assertEquals(1, guaranteeTemplate.getLoanGuaranteeTemplate().getFooter().getActionButtonsCount());
        assertEquals(1, guaranteeTemplate.getLoanGuaranteeTemplate().getSectionsCount());
        assertFalse(guaranteeTemplate.getLoanGuaranteeTemplate().getSections(0).getFailureState().getTitle().isBlank());
    }

    /**
     * @apiNote  : We need to verify that after getGuaranteeTemplate API, then check the previous status for getting template
     * GIVEN getGuaranteeTemplate API when previous status is in "StatesThatContractIsMade"
     * WHEN getGuaranteeTemplate API
     * THEN Check previous status to get guarantee template
     */
    @Test
    void givenGetGuaranteeTemplateRequest_whenGuarantorSignedTheOtherGuarantorHasBeenChanged_thenGetTemplateForRolledBackAfterContract() throws JsonProcessingException {
        testHelper.initTPClient();
        testHelper.saveGuaranteeWithRolledBackAfterContractChanged();
        testHelper.initCifClient(testHelper.getUSER_CIF());


        LoanGuaranteeDTO loanGuaranteeDTO = GuaranteeMockHandler.mockLoanGuaranteeDTOWithPreviousStatus(List.of(GuarantorDTO.GuarantorStatus.APPROVED,
                GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE), List.of(GuarantorDTO.GuarantorStatus.WAITING_FOR_SIGN,
                GuarantorDTO.GuarantorStatus.INIT));
        loanGuaranteeDTO.getLoanApplicationInfo().setStatus(LoanGuaranteeDTO.LoanApplicationStatusEnum.WAITING_FOR_APPROVE);
        loanGuaranteeDTO.getGuarantorDetail().getGuarantors().get(0).setCif(testHelper.getUSER_CIF());
        loanGuaranteeDTO.getBorrower().setSigned(false);
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_GUARANTEE,
                loanGuaranteeDTO, HttpStatus.OK);

        Account account = AccountMockHandler.mockAccount();
        WireMockFactory.stubForPostRequest(FeignClientsConstant.ACCOUNT_POST_CUSTOMER_INQUIRY,
                account, HttpStatus.OK);

        String requestId = UUID.randomUUID().toString();
        LoanGetGuaranteeTemplateRequest request = LoanGetGuaranteeTemplateRequest.newBuilder()
                .setLoanGuaranteeTemplateQuery(LoanGuaranteeTemplateQuery
                        .newBuilder().setGuaranteeId(loanGuaranteeDTO.getGuaranteeId()))
                .build();

        LoanGetGuaranteeTemplateResponse guaranteeTemplate = guaranteeTemplateController.getGuaranteeTemplate(requestId, request);

        String cif = SecurityUtils.getCif();
        ConditionTemplate.State templateState = guaranteeTemplateService.getGuaranteeTemplateState(loanGuaranteeDTO.getGuarantorDetail().getGuarantors(),
                cif, loanGuaranteeDTO);

        assertEquals(templateState, ConditionTemplate.State.GUARANTEE_ROLLED_BACK_BECAUSE_GUARANTOR_CHANGED_AFTER_INQUIRY);
        assertEquals(1, guaranteeTemplate.getLoanGuaranteeTemplate().getFooter().getActionButtonsCount());
        assertEquals(3, guaranteeTemplate.getLoanGuaranteeTemplate().getSectionsCount());
    }
}