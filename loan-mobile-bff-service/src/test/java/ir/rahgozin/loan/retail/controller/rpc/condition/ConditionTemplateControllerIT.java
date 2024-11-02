package ir.rahgozin.loan.retail.controller.rpc.condition;

import com.fasterxml.jackson.core.JsonProcessingException;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.base.BaseIntegrationTest;
import ir.rahgozin.loan.retail.base.TestHelper;
import ir.rahgozin.loan.retail.client.config.model.GetConfigDto;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.config.FeignClientsConstant;
import ir.rahgozin.loan.retail.controller.rpc.loanapplication.LoanApplicationController;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.repository.condition.ConditionSectionRepository;
import ir.rahgozin.loan.retail.repository.condition.ConditionTemplateRepository;
import ir.rahgozin.loan.retail.repository.condition.ConditionTemplateSectionRepository;
import ir.rahgozin.loan.retail.repository.product.ProductRepository;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.utils.WireMockFactory;
import ir.rahgozin.loan.retail.utils.mockhandler.CreditEngineMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.LoanApplicationMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ProductMockHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;
import solutions.saman.bluebank.LoanConditionTemplate;
import solutions.saman.bluebank.LoanConditionTemplateQuery;
import solutions.saman.bluebank.services.LoanCancelApplicationRequest;
import solutions.saman.bluebank.services.LoanGetConditionTemplateRequest;
import solutions.saman.bluebank.services.LoanGetConditionTemplateResponse;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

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
    Product product;

    @BeforeEach
    void setUp() {
        testHelper.initTPClient();
        testHelper.saveAllHintsAndTheirProfile();
        product = testHelper.saveSectionsAndProducts(true, false);
        testHelper.saveRequiredConfigs();
        testHelper.initCifClient(testHelper.getUSER_CIF());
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
}