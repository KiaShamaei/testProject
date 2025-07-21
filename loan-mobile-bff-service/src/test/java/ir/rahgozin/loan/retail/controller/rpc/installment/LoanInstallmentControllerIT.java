package ir.rahgozin.loan.retail.controller.rpc.installment;

import com.fasterxml.jackson.core.JsonProcessingException;
import ir.rahgozin.loan.retail.adapter.condition.impl.ActionComponentAdapter;
import ir.rahgozin.loan.retail.adapter.creditstate.impl.ProductCreditStateAdapterImpl;
import ir.rahgozin.loan.retail.adapter.creditstate.mapper.ProductCreditStateMapperImpl;
import ir.rahgozin.loan.retail.base.BaseIntegrationTest;
import ir.rahgozin.loan.retail.base.TestHelper;
import ir.rahgozin.loan.retail.client.login.LoginService;
import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO;
import ir.rahgozin.loan.retail.config.FeignClientsConstant;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.InstallmentRepaymentDetailsDto;
import ir.rahgozin.loan.retail.repository.calculator.ProductPlanRepository;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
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
import solutions.saman.base.App;
import solutions.saman.base.RequestAccountProfileInfo;
import solutions.saman.base.RequestContext;
import solutions.saman.base.Version;
import solutions.saman.bluebank.AccountNumber;
import solutions.saman.bluebank.AccountProfileType;
import solutions.saman.bluebank.AccountType;
import solutions.saman.bluebank.LoanInstallmentRepaymentDetailQuery;
import solutions.saman.bluebank.services.LoanInstallmentRepaymentDetailsRequest;
import solutions.saman.bluebank.services.LoanInstallmentRepaymentDetailsResponse;
import java.util.UUID;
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
public class LoanInstallmentControllerIT extends BaseIntegrationTest {

    @Autowired
    LoanInstallmentController loanInstallmentController;
    @MockBean
    LoginService loginService;
    @Autowired
    ProductPlanRepository productPlanRepository;
    Product product;

    @BeforeEach
    void setUp() {
        testHelper.initTPClient();
        testHelper.saveAllHintsAndTheirProfile();
        testHelper.initCifClient(testHelper.getUSER_CIF());
        when(loginService.getLoanToken())
                .thenReturn("Bearer ".concat(TestHelper.getTOKEN()));
        product = testHelper.saveSectionsAndProducts(false, false);

    }
    /**
     * @apiNote : We need to verify that after calling installmentsRepaymentDetail API, then check the LoanInstallmentRepaymentDetailsResponse is filling correctly
     * GIVEN installmentsRepayment API
     * WHEN calling installmentsRepaymentDetail API
     * THEN Check if fields are filling correctly
     */
    @Test
    void givenInstallmentRepaymentDetailRequest_whenCallingInstallmentRepaymentDetail_thenValidateResponse() throws JsonProcessingException {
        String requestId = UUID.randomUUID().toString();
        LoanInstallmentRepaymentDetailsRequest request = LoanInstallmentRepaymentDetailsRequest.newBuilder()
                .setContext(RequestContext.newBuilder()
                        .setAccountProfileInfo(RequestAccountProfileInfo.newBuilder()
                                .setProfileId("25")
                                .setProfileType(AccountProfileType.ACCOUNT_PROFILE_TYPE_PERSONAL)
                                .setAccountNumber(AccountNumber.newBuilder().setRawValue("12345"))
                                .setAccountType(AccountType.ACCOUNT_TYPE_CHECKING))
                        .setApp(App.newBuilder().setVersion(Version.newBuilder().setMajor(3).setMinor(6).setBuild(1))))
                .setInstallmentRepaymentDetailQuery(LoanInstallmentRepaymentDetailQuery.newBuilder()
                        .setLoanAccountId(AccountNumber.newBuilder().setRawValue("545644564").build())
                        .setRepaymentNumber(5))
                .build();

        CustomerInfoDTO customerInfoDTO = PartyMockHandler.mockCustomer("12345");
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.PARTY_GET_CLIENT_INFO,
                customerInfoDTO, HttpStatus.OK);

        InstallmentRepaymentDetailsDto installmentRepaymentDetailsDto = InstallmentMockHandler.mockInstallmentRepaymentDetailsDto();

        String endpoint = FeignClientsConstant.LOAN_INSTALLMENT_REPAYMENT_DETAIL
                .replace("{loanAccountNumber}", request.getInstallmentRepaymentDetailQuery().getLoanAccountId().getRawValue())
                .replace("{installmentNumber}", String.valueOf(request.getInstallmentRepaymentDetailQuery().getRepaymentNumber()));

        WireMockFactory.stubForGetRequestMatching(endpoint, installmentRepaymentDetailsDto, HttpStatus.OK);

        LoanInstallmentRepaymentDetailsResponse repaymentDetails = loanInstallmentController.installmentsRepayment(requestId, request);
        Assertions.assertNotNull(repaymentDetails.getContext());
        Assertions.assertNotNull(repaymentDetails.getRepaymentDetails());
        Assertions.assertNotNull(repaymentDetails.getRepaymentDetails().getInstallmentAmount());
        Assertions.assertNotNull(repaymentDetails.getRepaymentDetails().getBorrowerRepaidAmount());
        Assertions.assertNotNull(repaymentDetails.getRepaymentDetails().getGuarantorsRepaymentDetailsList());

        Assertions.assertNotNull(repaymentDetails.getRepaymentDetails().getGuarantorsRepaymentDetailsList().get(0).getGuarantor());
        Assertions.assertNotNull(repaymentDetails.getRepaymentDetails().getGuarantorsRepaymentDetailsList().get(0).getGuarantorTitle());

        Assertions.assertNotNull(repaymentDetails.getRepaymentDetails().getGuarantorsRepaymentDetailsList().get(0).getRepaidAmount());
        Assertions.assertNotNull(repaymentDetails.getRepaymentDetails().getGuarantorsRepaymentDetailsList().get(0).getRepaidAmountTitle());

    }
}
