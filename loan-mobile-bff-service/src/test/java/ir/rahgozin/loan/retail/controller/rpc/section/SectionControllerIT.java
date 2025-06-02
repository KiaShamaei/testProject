package ir.rahgozin.loan.retail.controller.rpc.section;

import com.fasterxml.jackson.core.JsonProcessingException;
import ir.rahgozin.loan.retail.adapter.loanguarantee.template.LoanGuaranteeTemplate;
import ir.rahgozin.loan.retail.base.BaseIntegrationTest;
import ir.rahgozin.loan.retail.base.TestHelper;
import ir.rahgozin.loan.retail.client.config.model.GetConfigDto;
import ir.rahgozin.loan.retail.config.FeignClientsConstant;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeRequestDTO;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.repository.bffconfiguration.banner.entity.Banner;
import ir.rahgozin.loan.retail.utils.WireMockFactory;
import ir.rahgozin.loan.retail.utils.mockhandler.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import solutions.saman.base.App;
import solutions.saman.base.RequestAccountProfileInfo;
import solutions.saman.base.RequestContext;
import solutions.saman.base.Version;
import solutions.saman.bluebank.AccountNumber;
import solutions.saman.bluebank.AccountProfileType;
import solutions.saman.bluebank.AccountType;
import solutions.saman.bluebank.SectionType;
import solutions.saman.bluebank.services.GetSectionsRequest;
import solutions.saman.bluebank.services.GetSectionsResponse;

import java.util.ArrayList;
import java.util.Collections;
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
        testHelper.saveRequiredConfigs();
        testHelper.saveSectionsAndProducts(false, false);
    }

    @Test
    void givenGetSectionsRequest_whenHasTwoSections_thenValidateGetSectionsResponse() throws JsonProcessingException {
        GetSectionsRequest request = GetSectionsRequest.newBuilder()
                .setContext(RequestContext.newBuilder()
                        .setAccountProfileInfo(RequestAccountProfileInfo.newBuilder()
                                .setProfileId("25")
                                .setProfileType(AccountProfileType.ACCOUNT_PROFILE_TYPE_PERSONAL)
                                .setAccountNumber(AccountNumber.newBuilder().setRawValue("12345"))
                                .setAccountType(AccountType.ACCOUNT_TYPE_CHECKING))
                        .setApp(App.newBuilder().setVersion(Version.newBuilder().setMajor(3).setMinor(6).setBuild(1))))
                .build();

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
        WireMockFactory.stubForGetRequest(FeignClientsConstant.LOAN_GET_LOAN_GUARANTEE_REQUESTS,
                Collections.emptyList(), HttpStatus.OK);

        GetSectionsResponse getSectionsResponse = sectionController.sectionInquiry(request);

        assertEquals(2, getSectionsResponse.getSectionsCount());
        assertNotNull(getSectionsResponse.getSections(0).getTitle());
        assertNotNull(getSectionsResponse.getSections(1).getTitle());
    }

    @Test
    void givenGetSectionsRequest_whenHasGuaranteeSection_thenValidateGetSectionsResponse() throws JsonProcessingException {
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

        GuarantorDTO.GuarantorStatus guarantorStatus = GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE;
        WireMockFactory.stubForGetRequest(FeignClientsConstant.LOAN_GET_LOAN_GUARANTEE_REQUESTS,
                GuaranteeMockHandler.mockLoanGuaranteeRequestList(guarantorStatus), HttpStatus.OK);

        GetSectionsResponse getSectionsResponse = sectionController.sectionInquiry(request);
        String expectedLocalizedDesc = MessageUtil.getMessage(LoanGuaranteeTemplate.builder().page(LoanGuaranteeTemplate.Page.HOMEPAGE).status(guarantorStatus).build());
        assertEquals(3, getSectionsResponse.getSectionsCount());
        assertNotNull(getSectionsResponse.getSections(0).getTitle());
        assertNotNull(getSectionsResponse.getSections(1).getTitle());
        assertNotNull(getSectionsResponse.getSections(2).getTitle());
        assertEquals(SectionType.SECTION_TYPE_LOAN_GUARANTEE, getSectionsResponse.getSections(2).getSectionType());
        assertEquals(expectedLocalizedDesc, getSectionsResponse.getSections(2).getItemsList().get(0).getGuarantee().getGuaranteeStatus().getLocalizedDescription());
    }

    @Test
    void givenGetSectionsRequest_whenHasGuaranteeSectionButGuarantorHasOlderVersion_thenSectionsResponseHasUpdateBanner() throws JsonProcessingException {

        GetSectionsRequest request = GetSectionsRequest.newBuilder()
                .setContext(RequestContext.newBuilder()
                        .setApp(App.newBuilder().setVersion(Version.newBuilder().setMajor(3).setMinor(1).setBuild(0)))).build();

        WireMockFactory.stubForGetRequest(FeignClientsConstant.LOAN_GET_IN_PROGRESS_LOAN_APPLICATION.replace("{cif}", TestHelper.getUSER_CIF()),
                new ArrayList<>(), HttpStatus.OK);

        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_PRODUCT_STATUS.replace("{cif}", TestHelper.getUSER_CIF()),
                new ArrayList<>(), HttpStatus.OK);

        WireMockFactory.stubForPostRequestMatching(FeignClientsConstant.LOAN_POST_CONFIG_IS_DIGITAL_SIGN_REQUIRED,
                new GetConfigDto("key", false), HttpStatus.OK);

        WireMockFactory.stubForGetRequestMatching(FeignClientsConstant.LOAN_GET_LOAN_SUMMARIES,
                LoanSummaryMockHandler.mockLoanSummaries(), HttpStatus.OK);

        WireMockFactory.stubForPostRequest(FeignClientsConstant.ACCOUNT_POST_CUSTOMER_INQUIRY,
                AccountMockHandler.mockAccount(), HttpStatus.OK);

        GuarantorDTO.GuarantorStatus guarantorStatus = GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE;
        List<LoanGuaranteeRequestDTO> loanGuaranteeRequestDTOS = GuaranteeMockHandler.mockLoanGuaranteeRequestList(guarantorStatus);
        loanGuaranteeRequestDTOS.get(0).setProductCode("20");
        WireMockFactory.stubForGetRequest(FeignClientsConstant.LOAN_GET_LOAN_GUARANTEE_REQUESTS,
                loanGuaranteeRequestDTOS, HttpStatus.OK);

        GetSectionsResponse getSectionsResponse = sectionController.sectionInquiry(request);

        Banner banner = BannerMockHandler.mockUpdateBanners();

        assertNotNull(getSectionsResponse.getSections(0).getTitle());
        assertEquals(SectionType.SECTION_TYPE_BANNER, getSectionsResponse.getSections(0).getSectionType());
        assertEquals(banner.getTitle(), getSectionsResponse.getSections(0).getItems(0).getLoanBanner().getTitle());
        assertEquals(banner.getDeepLink(), getSectionsResponse.getSections(0).getItems(0).getLoanBanner().getLink().getAbsoluteString());
    }
}