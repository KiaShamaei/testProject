package ir.rahgozin.loan.retail.controller.rpc.condition;

import com.fasterxml.jackson.core.JsonProcessingException;
import ir.rahgozin.loan.retail.base.BaseIntegrationTest;
import ir.rahgozin.loan.retail.base.TestHelper;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.config.FeignClientsConstant;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.repository.condition.ConditionSectionRepository;
import ir.rahgozin.loan.retail.repository.condition.ConditionTemplateRepository;
import ir.rahgozin.loan.retail.repository.condition.ConditionTemplateSectionRepository;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplateSection;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.utils.WireMockFactory;
import ir.rahgozin.loan.retail.utils.mockhandler.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;
import solutions.saman.bluebank.LoanConditionTemplate;
import solutions.saman.bluebank.LoanConditionTemplateQuery;
import solutions.saman.bluebank.services.LoanGetConditionTemplateRequest;
import solutions.saman.bluebank.services.LoanGetConditionTemplateResponse;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
    Product product;

    @BeforeEach
    void setUp() {
        product = testHelper.saveAllHintsAndProduct(true, false);
        testHelper.initTPClient();

        ConditionTemplate conditionTemplate = new ConditionTemplate();
        conditionTemplate.setCode(RandomStringUtils.randomAlphabetic(7));
        conditionTemplate.setType(ConditionTemplate.Type.MAIN);
        conditionTemplate.setTitle("test");
        conditionTemplate.setState(ConditionTemplate.State.GRAY_LIST_FIRST_STEP);
        conditionTemplate.setDescription("test description");
        ConditionTemplate savedConditionTemplate = conditionTemplateRepository.saveAndFlush(conditionTemplate);

        List<ConditionTemplateSection> sectionsForGrayListFirstStep = ConditionSectionMockHandler.getSectionsForGrayListFirstStep();
        sectionsForGrayListFirstStep.forEach(conditionTemplateSection -> {
            conditionTemplateSection.setId(null);
            ConditionSection conditionSection = conditionTemplateSection.getConditionSection();
            conditionSection.setId(null);
            if (conditionSection.getConditionSectionChild() != null) {
                ConditionSection conditionSectionChild = conditionSection.getConditionSectionChild();
                conditionSectionChild.setId(null);
                ConditionSection savedChild = conditionSectionRepository.saveAndFlush(conditionSectionChild);
                conditionSection.setConditionSectionChild(savedChild);
            }
            ConditionSection savedSection = conditionSectionRepository.saveAndFlush(conditionSection);
            conditionTemplateSection.setConditionSection(savedSection);
            conditionTemplateSection.setConditionTemplate(savedConditionTemplate);
        });
        jdbcTemplate.update("insert into LR_CONDITION_TEMPLATE_PRODUCT (ID, PRODUCT_ID, CONDITION_TEMPLATE_ID) VALUES (1,?,?)", product.getId(), savedConditionTemplate.getId());
        product.setConditionTemplates(Set.of(conditionTemplate));
        conditionTemplateSectionRepository.saveAll(sectionsForGrayListFirstStep);
        testHelper.initCifClient(testHelper.getUSER_CIF());
    }

    @Test
    void getConditionTemplate() throws JsonProcessingException {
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
}