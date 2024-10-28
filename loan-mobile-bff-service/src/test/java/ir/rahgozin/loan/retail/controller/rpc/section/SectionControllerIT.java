package ir.rahgozin.loan.retail.controller.rpc.section;

import com.fasterxml.jackson.core.JsonProcessingException;
import ir.rahgozin.loan.retail.base.BaseIntegrationTest;
import ir.rahgozin.loan.retail.base.TestHelper;
import ir.rahgozin.loan.retail.client.config.model.GetConfigDto;
import ir.rahgozin.loan.retail.config.FeignClientsConstant;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.utils.WireMockFactory;
import ir.rahgozin.loan.retail.utils.mockhandler.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import solutions.saman.base.App;
import solutions.saman.base.RequestContext;
import solutions.saman.base.Version;
import solutions.saman.bluebank.services.GetSectionsRequest;
import solutions.saman.bluebank.services.GetSectionsResponse;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@FieldDefaults(level = AccessLevel.PRIVATE)
class SectionControllerIT extends BaseIntegrationTest {
    @Autowired
    SectionController sectionController;
    @Autowired
    ProductMockHandler productMockHandler;

    @BeforeEach
    void setUp() {
        testHelper.initCifClient(testHelper.getUSER_CIF());
        testHelper.saveAllHintsAndTheirProfile();
        testHelper.saveSectionsAndProducts(false, false);
    }

    @Test
    void givenGetSectionsRequest_whenHasTwoSections_thenValidateGetSectionsResponse() throws JsonProcessingException {
        GetSectionsRequest request = GetSectionsRequest.newBuilder()
                .setContext(RequestContext.newBuilder()
                        .setApp(App.newBuilder().setVersion(Version.newBuilder().setMajor(3).setMinor(2).setBuild(0)))).build();

        List<GetLoanApplicationDto> applicationDtos = LoanApplicationMockHandler.mockGetLoanApplicationDtoList();
        WireMockFactory.stubForGetRequest(FeignClientsConstant.LOAN_GET_IN_PROGRESS_LOAN_APPLICATION.replace("{cif}", TestHelper.getUSER_CIF()),
                applicationDtos, HttpStatus.OK);

        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoList();
        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_PRODUCT_STATUS.replace("{cif}", TestHelper.getUSER_CIF()),
                productStatusDtos, HttpStatus.OK);

        WireMockFactory.stubForPostRequestMatching(FeignClientsConstant.LOAN_POST_CONFIG_IS_DIGITAL_SIGN_REQUIRED,
                new GetConfigDto("key", false), HttpStatus.OK);

        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_SUMMARIES,
                LoanSummaryMockHandler.mockLoanSummaries(), HttpStatus.OK);

        WireMockFactory.stubForPostRequest(FeignClientsConstant.ACCOUNT_POST_CUSTOMER_INQUIRY,
                AccountMockHandler.mockAccount(), HttpStatus.OK);

        GetSectionsResponse getSectionsResponse = sectionController.sectionInquiry(request);

        assertEquals(2, getSectionsResponse.getSectionsCount());
        assertNotNull(getSectionsResponse.getSections(0).getTitle());
        assertNotNull(getSectionsResponse.getSections(1).getTitle());
    }
}