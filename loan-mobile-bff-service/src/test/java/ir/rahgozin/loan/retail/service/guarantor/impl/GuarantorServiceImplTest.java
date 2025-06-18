package ir.rahgozin.loan.retail.service.guarantor.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.adapter.loanapplication.impl.LoanApplicationAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loanapplication.mapper.LoanApplicationMapperImpl;
import ir.rahgozin.loan.retail.adapter.loanguarantee.impl.LoanGuaranteeAdapterImpl;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.client.account.AccountFeignHandler;
import ir.rahgozin.loan.retail.client.account.model.InquiryKeyType;
import ir.rahgozin.loan.retail.client.config.ConfigFeignHandler;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanEstablishmentFeignHandler;
import ir.rahgozin.loan.retail.client.loanorigination.LoanOriginationFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.PlaceHolderUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.ProtoMathUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapperImpl;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.guarantor.GuarantorService;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.utils.mockhandler.AccountMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ImageAssetFactoryMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.LoanApplicationMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ProductMockHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.AccountIdentifier;
import solutions.saman.bluebank.IBANNumber;
import solutions.saman.bluebank.LoanApplicationGuarantorCandidate;
import solutions.saman.bluebank.PAN;
import solutions.saman.bluebank.services.LoanApplicationAddGuarantorRequest;
import solutions.saman.bluebank.services.LoanApplicationDeleteGuarantorRequest;
import solutions.saman.bluebank.services.LoanApplicationRegisterGuarantorRequest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        LoanApplicationMockHandler.class,
        GuarantorServiceImpl.class,
        ProtoMapperUtilImpl.class,
        LoanGuaranteeAdapterImpl.class,
        ProtoMathUtil.class,
        ProtoMapperUtilImpl.class,
        LoanApplicationAdapterImpl.class,
        LoanApplicationMapperImpl.class,
        StringMapperUtilImpl.class,
        HintMapperImpl.class,
        GuarantorMapperImpl.class,
        PlaceHolderUtil.class
})
class GuarantorServiceImplTest extends BaseUnitTest {
    @Autowired
    GuarantorService guarantorService;
    @MockBean
    LoanOriginationFeignHandler loanOriginationFeignHandler;
    @MockBean
    AccountFeignHandler accountFeignHandler;
    @MockBean
    LoanEstablishmentFeignHandler loanEstablishmentFeignHandler;
    @MockBean
    ConfigFeignHandler configFeignHandler;
    @MockBean
    BFFConfigurationService configurationService;
    @MockBean
    ImageAssetFactory imageAssetFactory;
    @MockBean
    ProductService productService;
    @MockBean
    GlobalAppInfo globalAppInfo;

    MockedStatic<SecurityUtils> securityUtilsMockedStatic;

    @BeforeEach
    void setUp() {
        securityUtilsMockedStatic = Mockito.mockStatic(SecurityUtils.class);
        when(SecurityUtils.getCif())
                .thenReturn("10003333");
        when(imageAssetFactory.createIconPath(anyString()))
                .thenReturn(ImageAssetFactoryMockHandler.mockImageAsset());
        when(imageAssetFactory.createImagePath(anyString(), anyString()))
                .thenReturn(ImageAssetFactoryMockHandler.mockImageAsset());
        when(productService.getByCode(anyString()))
                .thenReturn(ProductMockHandler.mockProductForInstallmentType());
        when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("white-list");
        when(globalAppInfo.getGrayListProductImagePath())
                .thenReturn("white-list");
        when(globalAppInfo.getGuaranteeImagePath())
                .thenReturn("guarantee-image");
    }

    @Test
    void givenIban_whenCanBeIntroducedAsGuarantor_thenValidateResponse() {
        String requestId = UUID.randomUUID().toString();
        var ibanNumber = "IR540560611828005000004001";
        when(accountFeignHandler.inquiryAccount(InquiryKeyType.IBAN, ibanNumber))
                .thenReturn(AccountMockHandler.mockAccountInquiryDTO(InquiryKeyType.IBAN, ibanNumber, "10003334"));

        when(loanOriginationFeignHandler.getLoanApplicationByReference(anyString()))
                .thenReturn(LoanApplicationMockHandler.mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status.WAITING_FOR_ADD_GUARANTOR, 2, 1));

        IBANNumber.Builder iban = IBANNumber.newBuilder().setRawValue(ibanNumber);
        LoanApplicationAddGuarantorRequest request = LoanApplicationAddGuarantorRequest.newBuilder()
                .setLoanApplicationGuarantorCandidate(LoanApplicationGuarantorCandidate.newBuilder()
                        .setAccountIdentifier(AccountIdentifier.newBuilder().setIban(iban))).build();

        assertDoesNotThrow(() -> guarantorService.addGuarantor(requestId, request));
    }

    @Test
    void givenPan_whenCanBeIntroducedAsGuarantor_thenValidateResponse() {
        String requestId = UUID.randomUUID().toString();
        var panNumber = "6219861908603185";
        when(accountFeignHandler.inquiryAccount(InquiryKeyType.PAN, panNumber))
                .thenReturn(AccountMockHandler.mockAccountInquiryDTO(InquiryKeyType.PAN, panNumber, "10003334"));
        when(loanOriginationFeignHandler.getLoanApplicationByReference(anyString()))
                .thenReturn(LoanApplicationMockHandler.mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status.WAITING_FOR_ADD_GUARANTOR, 2, 1));

        PAN.Builder iban = PAN.newBuilder().setRawValue(panNumber);
        LoanApplicationAddGuarantorRequest request = LoanApplicationAddGuarantorRequest.newBuilder()
                .setLoanApplicationGuarantorCandidate(LoanApplicationGuarantorCandidate.newBuilder()
                        .setAccountIdentifier(AccountIdentifier.newBuilder().setPan(iban))).build();

        assertDoesNotThrow(() -> guarantorService.addGuarantor(requestId, request));
    }

    @Test
    void givenPan_whenBorrowerEnteredHimselfInfo_thenThrowsException() {
        String requestId = UUID.randomUUID().toString();
        var panNumber = "611812341234122322";
        when(accountFeignHandler.inquiryAccount(InquiryKeyType.PAN, panNumber))
                .thenReturn(AccountMockHandler.mockAccountInquiryDTO(InquiryKeyType.PAN, panNumber, "10003333"));

        PAN.Builder iban = PAN.newBuilder().setRawValue(panNumber);
        LoanApplicationAddGuarantorRequest request = LoanApplicationAddGuarantorRequest.newBuilder()
                .setLoanApplicationGuarantorCandidate(LoanApplicationGuarantorCandidate.newBuilder()
                        .setAccountIdentifier(AccountIdentifier.newBuilder().setPan(iban))).build();

        assertThrows(LoanGeneralException.class, () -> guarantorService.addGuarantor(requestId, request));
    }

    @Test
    void givenLoanApplication_whenAllRequiredGuarantorsAreIntroduced_thenValidateResponse() {
        String requestId = UUID.randomUUID().toString();
        when(loanOriginationFeignHandler.registerGuarantor(anyString(), anyString()))
                .thenReturn(LoanApplicationMockHandler.mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status.WAITING_FOR_ADD_GUARANTOR, 2, 2));
        when(loanOriginationFeignHandler.getLoanApplicationByReference(anyString()))
                .thenReturn(LoanApplicationMockHandler.mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status.WAITING_FOR_ADD_GUARANTOR, 2, 2));

        LoanApplicationRegisterGuarantorRequest request = LoanApplicationRegisterGuarantorRequest.newBuilder()
                .setLoanApplicationId("LN_12345678").build();

        assertDoesNotThrow(() -> guarantorService.register(requestId, request));
    }

    /**
     * @Description : We need to verify that after each call to the "deleteGuarantor" API, then does not throw exception
     * GIVEN loanApplication with guarantor and customerId
     * WHEN CallingDeleteGuarantor
     * THEN Context without exception
     */

    @Test
    void givenLoanApplicationAndCustomerId_whenDeleteGuarantor_thenDoesNotThrowException() {
        String requestId = UUID.randomUUID().toString();
        when(SecurityUtils.getCif())
                .thenReturn("50001234");

        when(loanOriginationFeignHandler.getLoanApplicationByReference(anyString()))
                .thenReturn(LoanApplicationMockHandler.mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status.WAITING_FOR_ADD_GUARANTOR, 2 , 1));
                LoanApplicationDeleteGuarantorRequest request = LoanApplicationDeleteGuarantorRequest.newBuilder().
                setCustomerId("50001230").
                setLoanApplicationId("LN_12345678").build();

        assertDoesNotThrow(() -> guarantorService.deleteGuarantor(requestId, request));

    }
    /**
     * @Description : We need to verify that after each call to the "deleteGuarantor" API, then does not throw exception
     * GIVEN loanApplication with  customerId and no guarantor
     * WHEN CallingDeleteGuarantor
     * THEN Context with exception
     */


    @Test
    void givenLoanApplicationAndCustomerId_whenDeleteGuarantor_thenThrowException() {
        String requestId = UUID.randomUUID().toString();
        when(SecurityUtils.getCif())
                .thenReturn("50001234");
        when(loanOriginationFeignHandler.getLoanApplicationByReference(anyString()))
                .thenReturn(LoanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.WAITING_FOR_ADD_GUARANTOR));
        LoanApplicationDeleteGuarantorRequest request = LoanApplicationDeleteGuarantorRequest.newBuilder().
                setCustomerId("25425").
                setLoanApplicationId("LN_12345678").build();

        assertThrows(LoanGeneralException.class, () -> guarantorService.deleteGuarantor(requestId, request));

    }

    @AfterEach
    public void afterEach() {
        securityUtilsMockedStatic.close();
    }

}