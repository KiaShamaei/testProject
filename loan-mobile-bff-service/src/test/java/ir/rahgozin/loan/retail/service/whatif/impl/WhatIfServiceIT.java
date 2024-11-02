package ir.rahgozin.loan.retail.service.whatif.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.protobuf.ByteString;
import ir.rahgozin.loan.retail.base.BaseIntegrationTest;
import ir.rahgozin.loan.retail.base.TestHelper;
import ir.rahgozin.loan.retail.client.loanproduct.model.DecisionParam;
import ir.rahgozin.loan.retail.client.loanproduct.model.ProductBulkDecisionMakerResponse;
import ir.rahgozin.loan.retail.config.FeignClientsConstant;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.repository.calculator.ProductPlanRepository;
import ir.rahgozin.loan.retail.repository.calculator.entity.ProductPlan;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.service.productplan.ProductPlanService;
import ir.rahgozin.loan.retail.service.whatif.WhatIfService;
import ir.rahgozin.loan.retail.utils.WireMockFactory;
import ir.rahgozin.loan.retail.utils.mockhandler.ProductBulkFeignMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ProductMockHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import solutions.saman.base.Amount;
import solutions.saman.base.RequestContext;
import solutions.saman.bluebank.services.LoanInitiateApplicationRequest;
import solutions.saman.bluebank.services.LoanInitiateApplicationResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

@FieldDefaults(level = AccessLevel.PRIVATE)
class WhatIfServiceIT extends BaseIntegrationTest {
    @Autowired
    WhatIfService whatIfService;
    @Autowired
    ProductPlanRepository productPlanRepository;
    Product product;
    @Autowired
    ProductPlanService productPlanService;

    @BeforeEach
    void setUp() {
        testHelper.initCifClient(testHelper.getUSER_CIF());
        testHelper.saveAllHintsAndTheirProfile();
        product = testHelper.saveSectionsAndProducts(false, false);
    }

    @Test
    void whatIfService() throws JsonProcessingException {
        List<ProductStatusDto> productStatusDtos = ProductMockHandler.mockProductStatusDtoListForGrayList();
        WireMockFactory.stubForPostRequestMatching(FeignClientsConstant.LOAN_GET_VALIDATE_PRODUCT.replace("{productCode}", product.getCode())
                , null, HttpStatus.OK);
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_PRODUCT_STATUS.replace("{cif}", TestHelper.getUSER_CIF()),
                productStatusDtos, HttpStatus.OK);
        List<ProductPlan> productPlans = List.of(ProductMockHandler.mockProductPlan(productStatusDtos.get(0)));
        productPlans.forEach(productPlan -> {
            productPlan.setId(null);
            productPlan.setProduct(product);
        });
        testHelper.initTPClient();
        productPlanRepository.saveAllAndFlush(productPlans);
        testHelper.initCifClient(testHelper.getUSER_CIF());

        List<DecisionParam> decisionParams = productPlanService.generateDecisionParams(productStatusDtos.get(0), Optional.empty(), Optional.empty());

        Map<BigDecimal, List<DecisionParam>> decisionResultmap = decisionParams.stream().collect(Collectors.groupingBy(DecisionParam::getLoanPrincipalAmount));

        ProductBulkDecisionMakerResponse bulkDecisionMakerResponse = ProductBulkFeignMockHandler.mockBulkGetDecision(decisionParams);

        WireMockFactory.stubForPostRequest(FeignClientsConstant.LOAN_POST_BULK_DECISION,
                bulkDecisionMakerResponse, HttpStatus.OK);

        var request = LoanInitiateApplicationRequest.newBuilder()
                .setContext(RequestContext.newBuilder().setRequestId(ByteString.copyFromUtf8(UUID.randomUUID().toString())).build())
                .setLoanProductId(product.getCode())
                .build();

        LoanInitiateApplicationResponse whatIfResponse = whatIfService.whatIf(request);

        assertEquals(productStatusDtos.get(0).getMaxInstallmentCount(), whatIfResponse.getLoanApplication().getProduct().getMaximumInstallments());
        assertEquals(productStatusDtos.get(0).getMaxAmount().toString(), whatIfResponse.getLoanApplication().getProduct().getMaximumAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get(0).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getPrincipalAmount().getValue().getRawValue());
        int termsBetweenAmounts = productStatusDtos.get(0).getMaxInstallmentCount() - productStatusDtos.get(0).getMinInstallmentCount();
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1)).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(1).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 2).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(2).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 3).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(3).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 4).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(4).getPrincipalAmount().getValue().getRawValue());
        assertEquals(bulkDecisionMakerResponse.getDecisionList().get((termsBetweenAmounts + 1) * 5).getPrincipalAmount().toString(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(5).getPrincipalAmount().getValue().getRawValue());

        assertEquals(productStatusDtos.get(0).getInterestRate().toString(), String.valueOf(whatIfResponse.getLoanApplication().getProduct().getInterestRate().getRawValue()));
        assertEquals(productStatusDtos.get(0).getInterestRate().toString(), String.valueOf(whatIfResponse.getLoanApplication().getProduct().getInterestRate().getRawValue()));

        String principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(1).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(1).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(2).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(2).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(3).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(3).getCasesCount());

        principalAmountOfResponse = whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(4).getPrincipalAmount().getValue().getRawValue();
        assertEquals(decisionResultmap.get(new BigDecimal(principalAmountOfResponse)).size(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(4).getCasesCount());

        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_WHATIF_PRODUCT_MULTIPLE_REPAYMENT), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(1).getInstallmentRepayments(0).getTitle());

        BigDecimal outstandingAmount = new BigDecimal(whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(1).getOutstandingAmount().getValue().getRawValue());
        BigDecimal feeAmount = new BigDecimal(whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(1).getFeeAmount().getValue().getRawValue());
        BigDecimal totalRepaymentAmount = new BigDecimal(whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(1).getTotalRepaymentAmount().getValue().getRawValue());
        assertEquals(totalRepaymentAmount, feeAmount.add(outstandingAmount));

        assertEquals(Amount.getDefaultInstance(), whatIfResponse.getLoanApplication().getCurrentStep().getCustomizeProduct().getPrincipalCustomizations(0).getCases(0).getOutstandingAmount());
    }
}
