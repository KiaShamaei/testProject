package ir.rahgozin.loan.retail.service.preinitiate.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import ir.rahgozin.loan.retail.base.BaseIntegrationTest;
import ir.rahgozin.loan.retail.base.TestHelper;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineCustomerActionDto;
import ir.rahgozin.loan.retail.config.FeignClientsConstant;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.service.preinitiate.PreInitiateService;
import ir.rahgozin.loan.retail.utils.WireMockFactory;
import ir.rahgozin.loan.retail.utils.mockhandler.CreditEngineMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ProductMockHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import solutions.saman.bluebank.LoanApplicationPreInitiateQuery;
import solutions.saman.bluebank.services.LoanApplicationPreInitiateRequest;
import solutions.saman.bluebank.services.LoanApplicationPreInitiateResponse;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@FieldDefaults(level = AccessLevel.PRIVATE)
class PrInitiateServiceIT extends BaseIntegrationTest {
    @Autowired
    PreInitiateService preInitiateService;
    Product product;

    @BeforeEach
    void setUp() {
        testHelper.saveAllHintsAndTheirProfile();
        product = testHelper.saveSectionsAndProducts(false, true);
    }

    @Test
    void preInitiate() throws JsonProcessingException {
        List<ProductStatusDto> productStatusDtos = ProductMockHandler.mockProductStatusDtoListForWhiteList();
        List<CreditEngineCustomerActionDto> customerActions = CreditEngineMockHandler.mockUserActions(10, productStatusDtos.get(0).getMaxAmount());
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.CREDIT_ENGINE_GET_CUSTOMER_ACTIONS
                , customerActions, HttpStatus.OK);
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_PRODUCT_STATUS.replace("{cif}", TestHelper.getUSER_CIF())
                , productStatusDtos, HttpStatus.OK);
        WireMockFactory.stubForPostRequestMatching(FeignClientsConstant.LOAN_GET_VALIDATE_PRODUCT.replace("{productCode}", product.getCode())
                , null, HttpStatus.OK);

        LoanApplicationPreInitiateRequest request = LoanApplicationPreInitiateRequest.newBuilder()
                .setLoanApplicationPreInitiateQuery(LoanApplicationPreInitiateQuery.newBuilder()
                        .setLoanProductId(product.getCode())
                        .build())
                .build();

        LoanApplicationPreInitiateResponse loanApplicationPreInitiateResponse = preInitiateService.preInitiate(request);
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_PRODUCT_PREFIX).concat(productStatusDtos.get(0).getName()), loanApplicationPreInitiateResponse.getLoanApplicationPreInitiate().getTitle());
        assertEquals(productStatusDtos.get(0).getMaxAmount().toString(), loanApplicationPreInitiateResponse.getLoanApplicationPreInitiate().getAvailableAmount().getValue().getRawValue());
        assertEquals(customerActions.get(0).getDescription(), loanApplicationPreInitiateResponse.getLoanApplicationPreInitiate().getActions(0).getTitle());
        assertEquals(customerActions.get(0).getReferenceNumber(), loanApplicationPreInitiateResponse.getLoanApplicationPreInitiate().getActions(0).getId());
    }
}
