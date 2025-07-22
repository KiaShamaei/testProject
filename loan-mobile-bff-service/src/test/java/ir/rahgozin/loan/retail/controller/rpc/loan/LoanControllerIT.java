package ir.rahgozin.loan.retail.controller.rpc.loan;

import com.fasterxml.jackson.core.JsonProcessingException;
import ir.rahgozin.loan.retail.adapter.condition.impl.ActionComponentAdapter;
import ir.rahgozin.loan.retail.adapter.creditstate.impl.ProductCreditStateAdapterImpl;
import ir.rahgozin.loan.retail.adapter.creditstate.mapper.ProductCreditStateMapperImpl;
import ir.rahgozin.loan.retail.base.BaseIntegrationTest;
import ir.rahgozin.loan.retail.base.TestHelper;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanScheduleRepaymentFeignHandler;
import ir.rahgozin.loan.retail.client.login.LoginService;
import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO;
import ir.rahgozin.loan.retail.config.FeignClientsConstant;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.GetInstallmentsDto;
import ir.rahgozin.loan.retail.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.retail.model.enumuration.HintKey;
import ir.rahgozin.loan.retail.repository.calculator.ProductPlanRepository;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.utils.WireMockFactory;
import ir.rahgozin.loan.retail.utils.mockhandler.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.AccountNumber;
import solutions.saman.bluebank.LoanInstallmentQuery;
import solutions.saman.bluebank.services.LoanListInstallmentsRequest;
import solutions.saman.bluebank.services.LoanListInstallmentsResponse;
import java.util.List;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        ProductCreditStateAdapterImpl.class,
        ProtoMapperUtilImpl.class,
        ProductCreditStateMapperImpl.class,
        ActionComponentAdapter.class,
        ProductMockHandler.class,
        LoanApplicationMockHandler.class,
        HintMapperImpl.class,
        InstallmentMockHandler.class,
        ProtoMockHandler.class
})
public class LoanControllerIT extends BaseIntegrationTest {

    @Autowired
    LoanController loanController;
    @MockBean
    LoginService loginService;
    @Autowired
    ProtoMockHandler protoMockHandler;
    @Autowired
    ProductPlanRepository productPlanRepository;
    Product product;
    @MockBean
    LoanScheduleRepaymentFeignHandler loanScheduleRepaymentFeignHandler;
    @MockBean
    ProductService productService;
    @Autowired
    BFFConfigurationService bffConfigurationService;


    @BeforeEach
    void setUp() {
        testHelper.initTPClient();
        testHelper.saveAllHintsAndTheirProfile();
        testHelper.initCifClient(testHelper.getUSER_CIF());
        when(loginService.getLoanToken())
                .thenReturn("Bearer ".concat(TestHelper.getTOKEN()));
        product = testHelper.saveSectionsAndProducts(false, false);
        testHelper.saveAllHintsAndTheirProfile();
        when(productService.getProductHintsByPages(anyString(), anyList()))
                .thenReturn(HintMockHandler.mockHintList());
    }

    /**
     * @apiNote : We need to verify that after calling installments API, then check the installment with hint is getting back or not
     * GIVEN installmentsList
     * WHEN calling installments that has paid with guarantor
     * THEN returning related hint
     */
    @Test
    void givenLoanListInstallmentsRequest_whenCallingInstallments_thenValidateResponseForReturningHint() throws JsonProcessingException {

        testHelper.initTPClient();
        testHelper.initCifClient(testHelper.getUSER_CIF());
        testHelper.saveAllHintsAndTheirProfile();

        CustomerInfoDTO customerInfoDTO = PartyMockHandler.mockCustomer("12345");
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.PARTY_GET_CLIENT_INFO,
                customerInfoDTO, HttpStatus.OK);

        List<LoanSummaryDto> loanSummary = LoanSummaryMockHandler.mockLoanSummaries();
        loanSummary.get(0).setCif("500001327");

        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_SUMMARIES,
                loanSummary, HttpStatus.OK);

        GetInstallmentsDto getInstallmentsDto = InstallmentMockHandler.mockGetInstallmentsDto(product);
        when(loanScheduleRepaymentFeignHandler.getInstallments(any())).thenReturn(getInstallmentsDto);

        LoanInstallmentQuery installmentQuery = LoanInstallmentQuery.newBuilder().
                addAccountIds(AccountNumber.newBuilder()
                        .setRawValue("611812341234122322")
                        .build()).build();
        LoanListInstallmentsRequest loanListInstallmentsRequest = LoanListInstallmentsRequest.newBuilder().
                setLoanInstallmentQuery(installmentQuery).build();

        LoanListInstallmentsResponse repaymentDetails = loanController.listInstallments(loanListInstallmentsRequest);
        Assertions.assertNotNull(repaymentDetails.getLoanInstallments(0).getLoanHint().getId(), HintKey.INSTALLMENT_REPAID_BY_GUARANTOR_DETAIL.toString());
        Assertions.assertNotNull(repaymentDetails.getLoanInstallments(0).getLoanHint().getActionButton());
    }
}
