package ir.rahgozin.loan.retail.controller.rpc.condition;

import com.fasterxml.jackson.core.JsonProcessingException;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.adapter.condition.template.GuarantorTemplate;
import ir.rahgozin.loan.retail.base.BaseIntegrationTest;
import ir.rahgozin.loan.retail.base.TestHelper;
import ir.rahgozin.loan.retail.client.config.model.GetConfigDto;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.client.login.LoginService;
import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO;
import ir.rahgozin.loan.retail.config.FeignClientsConstant;
import ir.rahgozin.loan.retail.controller.rpc.loanapplication.LoanApplicationController;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.enumuration.HintKey;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.repository.condition.ConditionSectionRepository;
import ir.rahgozin.loan.retail.repository.condition.ConditionTemplateRepository;
import ir.rahgozin.loan.retail.repository.condition.ConditionTemplateSectionRepository;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.repository.product.ProductRepository;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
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
import solutions.saman.bluebank.LoanConditionTemplate;
import solutions.saman.bluebank.LoanConditionTemplateQuery;
import solutions.saman.bluebank.services.LoanCancelApplicationRequest;
import solutions.saman.bluebank.services.LoanGetConditionTemplateRequest;
import solutions.saman.bluebank.services.LoanGetConditionTemplateResponse;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
class ConditionTemplateControllerIT extends BaseIntegrationTest {
    @Autowired
    ConditionTemplateController conditionTemplateController;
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
    ProductRepository productRepository;
    @Autowired
    LoanApplicationController loanApplicationController;
    @MockBean
    LoginService loginService;
    Product product;

    @BeforeEach
    void setUp() throws JsonProcessingException {
        testHelper.initTPClient();
        testHelper.saveAllHintsAndTheirProfile();
        product = testHelper.saveSectionsAndProducts(true, false);
        testHelper.saveRequiredConfigs();
        testHelper.initCifClient(testHelper.getUSER_CIF());
        when(loginService.getLoanToken())
                .thenReturn("Bearer ".concat(TestHelper.getTOKEN()));
    }

    @Test
    void getConditionTemplate() throws JsonProcessingException {
        testHelper.initTPClient();
        testHelper.saveGrayListFirstStepTemplateForProduct(product);
        testHelper.initCifClient(testHelper.getUSER_CIF());
        LoanGetConditionTemplateRequest request = LoanGetConditionTemplateRequest.newBuilder()
                .setLoanConditionTemplateQuery(LoanConditionTemplateQuery.newBuilder().setProductId(product.getCode()).build())
                .build();
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForGrayList();

        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_PRODUCT_STATUS.replace("{cif}", TestHelper.getUSER_CIF()),
                productStatusDtos, HttpStatus.OK);
        CreditEngineResponseDto creditEngineResponseDto = CreditEngineMockHandler.mockInProgressCreditStates().get(0);
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.CREDIT_ENGINE_GET_CREDIT_STATUS,
                creditEngineResponseDto, HttpStatus.OK);
        String requestId = UUID.randomUUID().toString();
        LoanGetConditionTemplateResponse executedResult = transactionTemplate.execute(status -> conditionTemplateController.getConditionTemplate(requestId, request));
        LoanConditionTemplate loanConditionTemplate = executedResult.getLoanConditionTemplate();
        assertEquals(5, loanConditionTemplate.getSectionsCount());
        assertEquals(1, loanConditionTemplate.getSections(0).getCreditState().getHintsCount());
        assertEquals(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_INACTIVE), loanConditionTemplate.getSections(0).getCreditState().getBadgeStatus().getText());
        assertEquals(creditEngineResponseDto.getAvailableAmount().toString(), loanConditionTemplate.getSections(0).getCreditState().getAvailableAmount().getValue().getRawValue());
        assertEquals(1, loanConditionTemplate.getSections(0).getCreditState().getActionButtonsCount());
        assertEquals(3, loanConditionTemplate.getSections(0).getCreditState().getCreditStateStepsCount());
    }

    @Test
    void testCancelFlowForNonCancelableProduct() throws JsonProcessingException {
        testHelper.initTPClient();
        testHelper.saveWaitingForInquiryTemplateForProduct(product);
        testHelper.initCifClient(testHelper.getUSER_CIF());
        String applicationId = "LN_123456";
        LoanGetConditionTemplateRequest request = LoanGetConditionTemplateRequest.newBuilder()
                .setLoanConditionTemplateQuery(LoanConditionTemplateQuery.newBuilder().setProductId(product.getCode()).setLoanApplicationId(applicationId).build())
                .build();
        product.setCancelable(false);
        productRepository.save(product);
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListContainsOverDueRegistrationDateForWhiteList();

        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_PRODUCT_STATUS.replace("{cif}", TestHelper.getUSER_CIF()),
                productStatusDtos, HttpStatus.OK);

        GetLoanApplicationDto getLoanApplicationDto = LoanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.WAITING_FOR_INQUIRY);
        getLoanApplicationDto.setCif(TestHelper.getUSER_CIF());
        getLoanApplicationDto.setCreditProductCode(product.getCode());
        getLoanApplicationDto.setInquiriesResult(Map.of("SAMAT", Boolean.FALSE, "BOUNCED_CHEQUE", Boolean.FALSE, "SCORE", Boolean.FALSE, "BLU_BLACKLIST", Boolean.FALSE));
        GetLoanApplicationDto.GuarantorDetail guarantorDetail = new GetLoanApplicationDto.GuarantorDetail();
        guarantorDetail.setJourneyType(GetLoanApplicationDto.JourneyType.MOBILE_APP);
        getLoanApplicationDto.setGuarantorDetail(guarantorDetail);
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_APPLICATION.replace("{loanApplicationReference}", request.getLoanConditionTemplateQuery().getLoanApplicationId()),
                getLoanApplicationDto, HttpStatus.OK);
        GetConfigDto<Long> getConfigDto = new GetConfigDto<>("KEY", 1440L);
        WireMockFactory.stubForPostRequestMatching(FeignClientsConstant.LOAN_GET_INQUIRY_COOL_DOWN_CONFIG,
                getConfigDto, HttpStatus.OK);
        String requestId = UUID.randomUUID().toString();

        LoanGetConditionTemplateResponse executedResult = transactionTemplate.execute(status -> conditionTemplateController.getConditionTemplate(requestId, request));

        LoanConditionTemplate loanConditionTemplate = executedResult.getLoanConditionTemplate();
        assertTrue(loanConditionTemplate.getFooter().getActionButtonsList().get(1).getDisabled());

        LoanCancelApplicationRequest cancelApplicationRequest = LoanCancelApplicationRequest.newBuilder().setLoanApplicationId(applicationId).build();
        assertThrows(LoanGeneralException.class, () -> loanApplicationController.cancelLoan(requestId, cancelApplicationRequest));
    }

    @Test
    void testCreditEngineFailureState() throws JsonProcessingException {
        testHelper.initTPClient();
        testHelper.saveFailureStateTemplateForProduct(product);
        testHelper.initCifClient(testHelper.getUSER_CIF());
        LoanGetConditionTemplateRequest request = LoanGetConditionTemplateRequest.newBuilder()
                .setLoanConditionTemplateQuery(LoanConditionTemplateQuery.newBuilder().setProductId(product.getCode()).build())
                .build();
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListContainsOverDueRegistrationDateForWhiteList();
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_PRODUCT_STATUS.replace("{cif}", TestHelper.getUSER_CIF()),
                productStatusDtos, HttpStatus.OK);
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.CREDIT_ENGINE_GET_CREDIT_STATUS,
                null, HttpStatus.NOT_FOUND);

        String requestId = UUID.randomUUID().toString();

        LoanGetConditionTemplateResponse executedResult = transactionTemplate.execute(status -> conditionTemplateController.getConditionTemplate(requestId, request));

        LoanConditionTemplate loanConditionTemplate = executedResult.getLoanConditionTemplate();
        assertEquals(1, loanConditionTemplate.getSectionsCount());
    }

    @Test
    void givenGetConditionTemplateRequest_whenLoanApplicationStatusIsWaitingForAddGuarantorAndAllOfGuarantorsAreNotIntroduced_thenVerifyTheResponse() throws JsonProcessingException {
        testHelper.initTPClient();
        testHelper.saveWaitingForAddGuarantorStateTemplateForProduct(product);
        testHelper.saveConfiguration(BFFConfigurationEnum.DISABLED_REGISTER_GUARANTOR_BUTTON_TOAST, "action://toast/display?message=test message");
        testHelper.initCifClient(testHelper.getUSER_CIF());
        String applicationId = "LN_123456";
        LoanGetConditionTemplateRequest request = LoanGetConditionTemplateRequest.newBuilder()
                .setLoanConditionTemplateQuery(LoanConditionTemplateQuery.newBuilder().setProductId(product.getCode()).setLoanApplicationId(applicationId).build())
                .build();

        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoList();
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_PRODUCT_STATUS.replace("{cif}", TestHelper.getUSER_CIF()),
                productStatusDtos, HttpStatus.OK);

        CustomerInfoDTO customerInfoDTO = PartyMockHandler.mockCustomer("12345");
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.PARTY_GET_CLIENT_INFO,
                customerInfoDTO, HttpStatus.OK);

        GetLoanApplicationDto getLoanApplicationDto = LoanApplicationMockHandler.mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status.WAITING_FOR_ADD_GUARANTOR, 3, 1);
        getLoanApplicationDto.setCif(TestHelper.getUSER_CIF());
        getLoanApplicationDto.setCreditProductCode(product.getCode());
        getLoanApplicationDto.setInquiriesResult(Map.of("SAMAT", Boolean.FALSE, "BOUNCED_CHEQUE", Boolean.FALSE, "SCORE", Boolean.FALSE, "BLU_BLACKLIST", Boolean.FALSE));
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_APPLICATION.replace("{loanApplicationReference}", request.getLoanConditionTemplateQuery().getLoanApplicationId()),
                getLoanApplicationDto, HttpStatus.OK);

        String requestId = UUID.randomUUID().toString();
        Hint expectedHint = HintMockHandler.mockHintList().stream().filter(hint -> hint.getKey().equals(HintKey.WAITING_FOR_ADD_GUARANTOR)).findFirst().get();
        LoanGetConditionTemplateResponse executedResult = transactionTemplate.execute(status -> conditionTemplateController.getConditionTemplate(requestId, request));

        LoanConditionTemplate loanConditionTemplate = executedResult.getLoanConditionTemplate();
        assertEquals(3, loanConditionTemplate.getSectionsCount());
        assertEquals(3, loanConditionTemplate.getSections(1).getGuarantorSection().getGuarantorsCount());
        assertEquals(customerInfoDTO.getFirstname(), loanConditionTemplate.getSections(1).getGuarantorSection().getGuarantors(0).getPerson().getName().getFirstName());
        assertEquals(customerInfoDTO.getLastname(), loanConditionTemplate.getSections(1).getGuarantorSection().getGuarantors(0).getPerson().getName().getLastName());
        assertEquals(MessageUtil.getMessage(MessageKey.GUARANTOR_WORD) + " " + MessageUtil.getMessage(GuarantorTemplate.builder().index(1).build()), loanConditionTemplate.getSections(1).getGuarantorSection().getGuarantors(1).getDescription());
        assertEquals(MessageUtil.getMessage(MessageKey.GUARANTOR_WORD) + " " + MessageUtil.getMessage(GuarantorTemplate.builder().index(2).build()), loanConditionTemplate.getSections(1).getGuarantorSection().getGuarantors(2).getDescription());
        assertEquals(expectedHint.getMessage(), loanConditionTemplate.getSections(0).getConditionHint().getMessage());
    }

    @Test
    void givenGetConditionTemplateRequest_whenLoanApplicationStatusIsWaitingForGuarantorApprove_thenVerifyTheResponse() throws JsonProcessingException {
        testHelper.initTPClient();
        testHelper.saveWaitingForGuarantorApproveStateTemplateForProduct(product);
        testHelper.initCifClient(testHelper.getUSER_CIF());
        String applicationId = "LN_123456";
        LoanGetConditionTemplateRequest request = LoanGetConditionTemplateRequest.newBuilder()
                .setLoanConditionTemplateQuery(LoanConditionTemplateQuery.newBuilder().setProductId(product.getCode()).setLoanApplicationId(applicationId).build())
                .build();

        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoList();
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_PRODUCT_STATUS.replace("{cif}", TestHelper.getUSER_CIF()),
                productStatusDtos, HttpStatus.OK);

        CustomerInfoDTO customerInfoDTO = PartyMockHandler.mockCustomer("12345");
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.PARTY_GET_CLIENT_INFO,
                customerInfoDTO, HttpStatus.OK);

        GetLoanApplicationDto getLoanApplicationDto = LoanApplicationMockHandler.mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status.WAITING_FOR_GUARANTOR_APPROVE, 2, 2);
        getLoanApplicationDto.setCif(TestHelper.getUSER_CIF());
        getLoanApplicationDto.setCreditProductCode(product.getCode());
        getLoanApplicationDto.setInquiriesResult(Map.of("SAMAT", Boolean.FALSE, "BOUNCED_CHEQUE", Boolean.FALSE, "SCORE", Boolean.FALSE, "BLU_BLACKLIST", Boolean.FALSE));
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_APPLICATION.replace("{loanApplicationReference}", request.getLoanConditionTemplateQuery().getLoanApplicationId()),
                getLoanApplicationDto, HttpStatus.OK);

        String requestId = UUID.randomUUID().toString();
        Hint expectedHint = HintMockHandler.mockHintList().stream().filter(hint -> hint.getKey().equals(HintKey.WAITING_FOR_GUARANTOR_APPROVE)).findFirst().get();
        LoanGetConditionTemplateResponse executedResult = transactionTemplate.execute(status -> conditionTemplateController.getConditionTemplate(requestId, request));
        LoanConditionTemplate loanConditionTemplate = executedResult.getLoanConditionTemplate();

        assertEquals(3, loanConditionTemplate.getSectionsCount());
        assertEquals(2, loanConditionTemplate.getSections(1).getGuarantorSection().getGuarantorsCount());
        assertEquals(customerInfoDTO.getFirstname(), loanConditionTemplate.getSections(1).getGuarantorSection().getGuarantors(0).getPerson().getName().getFirstName());
        assertEquals(customerInfoDTO.getLastname(), loanConditionTemplate.getSections(1).getGuarantorSection().getGuarantors(0).getPerson().getName().getLastName());
        String expectedDescription = MessageUtil.getMessage(MessageKey.GUARANTOR_WORD) + " " + "%s" + ": " + MessageUtil.getMessage(MessageKey.GUARANTOR_WAITING_FOR_APPROVE_STATUS);
        assertEquals(expectedDescription.formatted(MessageUtil.getMessage(GuarantorTemplate.builder().index(0).build())), loanConditionTemplate.getSections(1).getGuarantorSection().getGuarantors(0).getDescription());
        assertEquals(expectedDescription.formatted(MessageUtil.getMessage(GuarantorTemplate.builder().index(1).build())), loanConditionTemplate.getSections(1).getGuarantorSection().getGuarantors(1).getDescription());
        assertEquals(expectedHint.getMessage(), loanConditionTemplate.getSections(0).getConditionHint().getMessage());
        assertEquals(0, loanConditionTemplate.getSections(1).getGuarantorSection().getActionButtonsCount());
    }

    @Test
    void givenGetConditionTemplateRequest_whenLoanApplicationStatusIsWaitingForAddGuarantorAndOneOfGuarantorsDidNotApprove_thenVerifyTheResponse() throws JsonProcessingException {
        testHelper.initTPClient();
        testHelper.saveNotApprovedAndRolledBackToWaitingForAddGuarantorStateTemplateForProduct(product);
        testHelper.initCifClient(testHelper.getUSER_CIF());
        String applicationId = "LN_123456";
        LoanGetConditionTemplateRequest request = LoanGetConditionTemplateRequest.newBuilder()
                .setLoanConditionTemplateQuery(LoanConditionTemplateQuery.newBuilder().setProductId(product.getCode()).setLoanApplicationId(applicationId).build())
                .build();

        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoList();
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_PRODUCT_STATUS.replace("{cif}", TestHelper.getUSER_CIF()),
                productStatusDtos, HttpStatus.OK);

        CustomerInfoDTO customerInfoDTO = PartyMockHandler.mockCustomer("12345");
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.PARTY_GET_CLIENT_INFO,
                customerInfoDTO, HttpStatus.OK);

        GetLoanApplicationDto getLoanApplicationDto = LoanApplicationMockHandler.mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status.WAITING_FOR_ADD_GUARANTOR, 2, 2);
        getLoanApplicationDto.getGuarantorDetail().getGuarantors().get(0).setStatus(GuarantorDTO.GuarantorStatus.NOT_APPROVED);
        getLoanApplicationDto.getGuarantorDetail().getGuarantors().get(1).setStatus(GuarantorDTO.GuarantorStatus.APPROVED);
        getLoanApplicationDto.setCif(TestHelper.getUSER_CIF());
        getLoanApplicationDto.setCreditProductCode(product.getCode());
        getLoanApplicationDto.setInquiriesResult(Map.of("SAMAT", Boolean.FALSE, "BOUNCED_CHEQUE", Boolean.FALSE, "SCORE", Boolean.FALSE, "BLU_BLACKLIST", Boolean.FALSE));
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_APPLICATION.replace("{loanApplicationReference}", request.getLoanConditionTemplateQuery().getLoanApplicationId()),
                getLoanApplicationDto, HttpStatus.OK);

        String requestId = UUID.randomUUID().toString();
        Hint expectedHint = HintMockHandler.mockHintList().stream().filter(hint -> hint.getKey().equals(HintKey.NOT_APPROVED_AND_ROLLED_BACK_TO_WAITING_FOR_ADD_GUARANTOR)).findFirst().get();
        LoanGetConditionTemplateResponse executedResult = transactionTemplate.execute(status -> conditionTemplateController.getConditionTemplate(requestId, request));
        LoanConditionTemplate loanConditionTemplate = executedResult.getLoanConditionTemplate();

        assertEquals(3, loanConditionTemplate.getSectionsCount());
        assertEquals(2, loanConditionTemplate.getSections(1).getGuarantorSection().getGuarantorsCount());
        assertEquals(customerInfoDTO.getFirstname(), loanConditionTemplate.getSections(1).getGuarantorSection().getGuarantors(0).getPerson().getName().getFirstName());
        assertEquals(customerInfoDTO.getLastname(), loanConditionTemplate.getSections(1).getGuarantorSection().getGuarantors(0).getPerson().getName().getLastName());
        String expectedDescription0 = MessageUtil.getMessage(MessageKey.GUARANTOR_WORD) + " " + "%s" + ": " + MessageUtil.getMessage(MessageKey.GUARANTOR_NOT_APPROVED_STATUS);
        assertEquals(expectedDescription0.formatted(MessageUtil.getMessage(GuarantorTemplate.builder().index(0).build())), loanConditionTemplate.getSections(1).getGuarantorSection().getGuarantors(0).getDescription());
        String expectedDescription1 = MessageUtil.getMessage(MessageKey.GUARANTOR_WORD) + " " + "%s" + ": " + MessageUtil.getMessage(MessageKey.GUARANTOR_APPROVED_STATUS);
        assertEquals(expectedDescription1.formatted(MessageUtil.getMessage(GuarantorTemplate.builder().index(1).build())), loanConditionTemplate.getSections(1).getGuarantorSection().getGuarantors(1).getDescription());
        assertEquals(expectedHint.getMessage(), loanConditionTemplate.getSections(0).getConditionHint().getMessage());
        assertEquals(1, loanConditionTemplate.getSections(1).getGuarantorSection().getActionButtonsCount());
    }
}