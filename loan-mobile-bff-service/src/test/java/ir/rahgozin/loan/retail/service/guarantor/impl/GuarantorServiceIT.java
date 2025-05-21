package ir.rahgozin.loan.retail.service.guarantor.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import ir.rahgozin.loan.retail.base.BaseIntegrationTest;
import ir.rahgozin.loan.retail.base.TestHelper;
import ir.rahgozin.loan.retail.client.login.LoginService;
import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO;
import ir.rahgozin.loan.retail.config.FeignClientsConstant;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.service.guarantor.GuarantorService;
import ir.rahgozin.loan.retail.utils.WireMockFactory;
import ir.rahgozin.loan.retail.utils.mockhandler.LoanApplicationMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.PartyMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ProductMockHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import solutions.saman.bluebank.services.*;

import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class GuarantorServiceIT extends BaseIntegrationTest {

    @Autowired
    GuarantorService guarantorService;
    @MockBean
    LoginService loginService;
    Product product;
    @Autowired
    ProductMockHandler productMockHandler;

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
    /**
     * @Description : We need to verify that after each call to the "deleteGuarantor" API, then get context back
     * GIVEN loanApplication
     * WHEN CallingDeleteGuarantor
     * THEN Context should return
     */
        @Test
        void givenDeleteGuarantorRequest_whileGuarantorDeleteCall_thenDeleteIsSuccessful () throws JsonProcessingException {

            String applicationId = "LN_123456";
            String customerId = "50001230";

            LoanApplicationDeleteGuarantorRequest  request = LoanApplicationDeleteGuarantorRequest.newBuilder().
                    setCustomerId(customerId).
                    setLoanApplicationId(applicationId).
                    build();

            List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoList();
            WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_PRODUCT_STATUS.replace("{cif}", TestHelper.getUSER_CIF()),
                    productStatusDtos, HttpStatus.OK);

            CustomerInfoDTO customerInfoDTO = PartyMockHandler.mockCustomer("5000123");
            WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.PARTY_GET_CLIENT_INFO,
                    customerInfoDTO, HttpStatus.OK);

            GetLoanApplicationDto getLoanApplicationDto = LoanApplicationMockHandler.mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status.WAITING_FOR_GUARANTOR_APPROVE, 2, 2);
            getLoanApplicationDto.setCif(TestHelper.getUSER_CIF());
            getLoanApplicationDto.setCreditProductCode(product.getCode());
            WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_APPLICATION.replace("{loanApplicationReference}", request.getLoanApplicationId()),
                    getLoanApplicationDto, HttpStatus.OK);

            WireMockFactory.stubForDeleteRequest(FeignClientsConstant.LOAN_DELETE_LOAN_GUARANTOR.replace("{loanApplicationReference}",
                                    request.getLoanApplicationId()).
                                    replace("{guarantorCif}", request.getCustomerId()),
                            null, HttpStatus.OK);

            String requestId = UUID.randomUUID().toString();
            LoanApplicationDeleteGuarantorRequest requestDelete = LoanApplicationDeleteGuarantorRequest.newBuilder()
                    .setLoanApplicationId(request.getLoanApplicationId())
                    .setCustomerId(request.getCustomerId())
                    .build();

            LoanApplicationDeleteGuarantorResponse loanApplicationDeleteGuarantorResponse = guarantorService.deleteGuarantor(requestId, requestDelete);
            assertNotNull(loanApplicationDeleteGuarantorResponse.getContext());
            assertEquals(0, loanApplicationDeleteGuarantorResponse.getContext()
                    .getStatus().getCode(), "Expected successful status code");
        }


}
