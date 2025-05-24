package ir.rahgozin.loan.retail.service.facade.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.adapter.loanapplication.impl.LoanApplicationAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loanapplication.mapper.LoanApplicationMapperImpl;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.client.account.AccountFeignHandler;
import ir.rahgozin.loan.retail.client.account.model.GetAccountInfoDto;
import ir.rahgozin.loan.retail.client.config.ConfigFeignHandler;
import ir.rahgozin.loan.retail.client.config.model.GetConfigDto;
import ir.rahgozin.loan.retail.client.creditengine.CreditEngineFeignHandler;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanEstablishmentFeignHandler;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanScheduleRepaymentFeignHandler;
import ir.rahgozin.loan.retail.client.loanonboarding.ProductOnboardingFeignHandler;
import ir.rahgozin.loan.retail.client.loanorigination.LoanOriginationFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.utils.BffSystemConfig;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.ProtoMathUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.*;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapperImpl;
import ir.rahgozin.loan.retail.repository.bffconfiguration.entity.BFFConfiguration;
import ir.rahgozin.loan.retail.repository.calculator.ProductPlanRepository;
import ir.rahgozin.loan.retail.repository.calculator.entity.ProductPlan;
import ir.rahgozin.loan.retail.repository.loyaltycardblacklist.LoyaltyCardBlackListRepository;
import ir.rahgozin.loan.retail.service.blacklist.impl.LoyaltyCardBlackListServiceImpl;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.facade.SelfFacadeService;
import ir.rahgozin.loan.retail.service.facade.mapper.SelfFacadeServiceMapperImpl;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.loanapplication.impl.LoanApplicationValidationServiceImpl;
import ir.rahgozin.loan.retail.service.loansummary.mapper.LoanSummaryServiceMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.service.product.impl.ProductStatusServiceImpl;
import ir.rahgozin.loan.retail.service.productgraylist.ProductGrayListService;
import ir.rahgozin.loan.retail.service.productgraylist.impl.ProductGrayListManagementServiceImpl;
import ir.rahgozin.loan.retail.service.productplan.impl.ProductPlanServiceImpl;
import ir.rahgozin.loan.retail.service.productplan.mapper.ProductPlanServiceMapperImpl;
import ir.rahgozin.loan.retail.utils.mockhandler.*;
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
import solutions.saman.bluebank.LoanApplicationCustomization;
import solutions.saman.bluebank.services.LoanRegisterApplicationRequest;
import solutions.saman.bluebank.services.LoanSignContractRequest;
import solutions.saman.bluebank.services.LoanSignContractResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        StringMapperUtilImpl.class,
        ProtoMapperUtilImpl.class,
        ProtoMathUtil.class,
        ProductPlanServiceImpl.class,
        StringMapperUtilImpl.class,
        LoanApplicationMapperImpl.class,
        LoanApplicationAdapterImpl.class,
        SelfFacadeServiceMapperImpl.class,
        LoyaltyCardBlackListServiceImpl.class,
        ProductPlanServiceMapperImpl.class,
        ProductMockHandler.class,
        LoanApplicationValidationServiceImpl.class,
        CreditEngineMockHandler.class,
        ProductGrayListManagementServiceImpl.class,
        ProductStatusServiceImpl.class,
        SelfFacadeServiceImpl.class,
        LoanApplicationMockHandler.class,
        ImageAssetFactoryMockHandler.class,
        HintMapperImpl.class,
        LoanSummaryServiceMapperImpl.class,
        GuarantorMapperImpl.class
})
class SelfFacadeServiceImplTest extends BaseUnitTest {
    @Autowired
    SelfFacadeService selfFacadeService;
    @Autowired
    ProductMockHandler productMockHandler;
    @Autowired
    LoanApplicationMockHandler loanApplicationMockHandler;
    @Autowired
    CreditEngineMockHandler creditEngineMockHandler;
    @Autowired
    ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    ProtoMapperUtilImpl protoMapperUtilImpl;
    @MockBean
    ImageAssetFactory imageAssetFactory;
    @MockBean
    AccountFeignHandler accountFeignHandler;
    @MockBean
    LoanEstablishmentFeignHandler loanEstablishmentFeignHandler;
    @MockBean
    LoyaltyCardBlackListRepository loyaltyCardBlackListRepository;
    @MockBean
    ProductGrayListService productGrayListService;
    @MockBean
    ConfigFeignHandler configFeignHandler;
    @MockBean
    BFFConfigurationService bffConfigurationService;
    @MockBean
    CreditEngineFeignHandler creditEngineFeignHandler;
    @MockBean
    ProductService productService;
    @MockBean
    GlobalAppInfo globalAppInfo;
    @MockBean
    ProductOnboardingFeignHandler productOnboardingFeignHandler;
    @MockBean
    LoanScheduleRepaymentFeignHandler loanScheduleRepaymentFeignHandler;
    @MockBean
    ProductPlanRepository productPlanRepository;
    @MockBean
    LoanOriginationFeignHandler loanOriginationFeignHandler;
    @MockBean
    BffSystemConfig bffSystemConfig;
    MockedStatic<SecurityUtils> securityUtilsMockedStatic;


    @BeforeEach
    void setUp() {
        securityUtilsMockedStatic = Mockito.mockStatic(SecurityUtils.class);
        when(SecurityUtils.getCif())
                .thenReturn("10003333");
        BFFConfiguration configuration = new BFFConfiguration();
        configuration.setValue("1,2");
        when(bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.DEFAULT_PRODUCT_PLAN_IDS))
                .thenReturn(configuration);
        BFFConfiguration configuration1 = new BFFConfiguration();
        configuration1.setValue("30");
        when(bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.ACTION_REFERENCES_MAX_NUMBER))
                .thenReturn(configuration1);
        when(bffSystemConfig.getWhatIfMaxModes())
                .thenReturn(300);
        GetAccountInfoDto accountInfoDto = new GetAccountInfoDto();
        accountInfoDto.setFindingAccountNumber("123445667");
        accountInfoDto.setFirstName("Test");
        accountInfoDto.setLastName("Test");

        when(accountFeignHandler.getAccountInfo(anyString()))
                .thenReturn(accountInfoDto);
        when(loanOriginationFeignHandler.createLoanApplication(anyString(), any()))
                .thenReturn(loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.WAITING_FOR_ESTABLISH));
        GetConfigDto<Boolean> configDto = new GetConfigDto<>("", true);
        when(configFeignHandler.isDigitalSignatureRequired(anyString()))
                .thenReturn(configDto);
        when(imageAssetFactory.createImagePath(anyString(), anyString()))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(imageAssetFactory.createIconPath(anyString()))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(globalAppInfo.getProductCardBaseImagePath())
                .thenReturn("test");
        when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("test");
    }

    @Test
    void givenLoanRegisterApplicationRequest_whenProductHasPreInitiateAndReferenceNumbersAreValid_thenDoesNotThrowException() {
        List<String> referenceNumbers = List.of(UUID.randomUUID().toString(), UUID.randomUUID().toString(), UUID.randomUUID().toString());
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        int installments = 6;
        LoanRegisterApplicationRequest request = LoanRegisterApplicationRequest.newBuilder()
                .setLoanCustomization(LoanApplicationCustomization.newBuilder()
                        .addAllActionIds(referenceNumbers)
                        .setInstallments(installments)
                        .setPrincipalAmount(protoMapperUtilImpl.mapAmount(productStatusDtos.get(0).getMaxAmount()))
                        .build())
                .setLoanProductId("/10")
                .build();
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), anyList()))
                .thenReturn(productStatusDtos);
        when(productService.getByCode(anyString()))
                .thenReturn(productMockHandler.mockProductWithPreInitiateState());
        when(creditEngineFeignHandler.getCustomerActions(anyString(), anyString(), any()))
                .thenReturn(creditEngineMockHandler.mockUserActions(referenceNumbers, productStatusDtos.get(0).getMaxAmount()));
        ProductPlan productPlan = productMockHandler.mockProductPlan(productStatusDtos.get(0).getMaxAmount(), productStatusDtos.get(0).getMaxAmount(), BigDecimal.valueOf(1), installments, installments, "6");
        when(productPlanRepository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), anyBoolean()))
                .thenReturn(List.of(productPlan));
        assertDoesNotThrow(() -> selfFacadeService.registerLoanApplication(UUID.randomUUID().toString(), request));
    }

    @Test
    void givenLoanRegisterApplicationRequest_whenProductHasPreInitiateAndReferenceNumbersAreNotValid_thenThrowsException() {
        List<String> referenceNumbers = List.of(UUID.randomUUID().toString(), UUID.randomUUID().toString(), UUID.randomUUID().toString());
        List<String> differentReferenceNumbers = List.of(UUID.randomUUID().toString(), UUID.randomUUID().toString(), UUID.randomUUID().toString());
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        int installments = 6;
        LoanRegisterApplicationRequest request = LoanRegisterApplicationRequest.newBuilder()
                .setLoanCustomization(LoanApplicationCustomization.newBuilder()
                        .addAllActionIds(referenceNumbers)
                        .setInstallments(installments)
                        .setPrincipalAmount(protoMapperUtilImpl.mapAmount(productStatusDtos.get(0).getMaxAmount()))
                        .build())
                .setLoanProductId("/10")
                .build();
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), anyList()))
                .thenReturn(productStatusDtos);
        when(productService.getByCode(anyString()))
                .thenReturn(productMockHandler.mockProductWithPreInitiateState());
        when(creditEngineFeignHandler.getCustomerActions(anyString(), anyString(), any()))
                .thenReturn(creditEngineMockHandler.mockUserActions(differentReferenceNumbers, productStatusDtos.get(0).getMaxAmount()));
        ProductPlan productPlan = productMockHandler.mockProductPlan(productStatusDtos.get(0).getMaxAmount(), productStatusDtos.get(0).getMaxAmount(), BigDecimal.valueOf(1), installments, installments, "6");
        when(productPlanRepository.findAllByProduct_CodeAndEnabledOrderByFromAmount(anyString(), anyBoolean()))
                .thenReturn(List.of(productPlan));
        assertThrows(LoanGeneralException.class, () -> selfFacadeService.registerLoanApplication(UUID.randomUUID().toString(), request));
    }

    @Test
    void givenLoanSignContractRequest_whenRequestIsFromGuarantor_thenSingIsSuccessful() {
        var requestId = UUID.randomUUID().toString();
        GetLoanApplicationDto loanApplicationDto = LoanApplicationMockHandler.mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status.WAITING_FOR_SIGN, 2, 2);
        //set client cif as one of guarantors
        loanApplicationDto.getGuarantorDetail().getGuarantors().get(0).setCif("10003333");
        when(loanOriginationFeignHandler.getLoanApplicationByReference(anyString()))
                .thenReturn(loanApplicationDto);
        when(productService.getByCode(anyString()))
                .thenReturn(productMockHandler.mockProductWithPreInitiateState());

        GuaranteeGuarantorDto guaranteeGuarantorDto = GuaranteeGuarantorDto.builder()
                .guaranteeId("123456677")
                .loanApplicationReference(loanApplicationDto.getLoanApplicationReference())
                .build();

        when(loanOriginationFeignHandler.getGuaranteeGuarantorByCif(anyString(), anyString()))
                .thenReturn(guaranteeGuarantorDto);

        LoanGuaranteeDTO loanGuaranteeDTO = GuaranteeMockHandler.mockLoanGuaranteeDTO(
                List.of(GuarantorDTO.GuarantorStatus.SIGNED,
                        GuarantorDTO.GuarantorStatus.SIGNED)
        );

        when(loanOriginationFeignHandler.signLoanApplicationByGuarantor(anyString(), anyString()))
                .thenReturn(loanGuaranteeDTO);

        LoanSignContractRequest loanSignContractRequest = LoanSignContractRequest.newBuilder()
                .setLoanApplicationId(loanApplicationDto.getLoanApplicationReference())
                .build();

        LoanSignContractResponse loanSignContractResponse = selfFacadeService.signContract(requestId, loanSignContractRequest);

        assertEquals(loanApplicationDto.getLoanApplicationReference(), loanSignContractResponse.getLoanApplication().getId());
    }

    @Test
    void givenLoanSignContractRequest_whenRequestIsFromNoneOfGuarantorsOrCustomer_thenThrowsException() {
        var requestId = UUID.randomUUID().toString();
        GetLoanApplicationDto loanApplicationDto = LoanApplicationMockHandler.mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status.WAITING_FOR_SIGN, 2, 2);
        when(loanOriginationFeignHandler.getLoanApplicationByReference(anyString()))
                .thenReturn(loanApplicationDto);
        when(productService.getByCode(anyString()))
                .thenReturn(productMockHandler.mockProductWithPreInitiateState());

        GuaranteeGuarantorDto guaranteeGuarantorDto = GuaranteeGuarantorDto.builder()
                .guaranteeId("123456677")
                .loanApplicationReference(loanApplicationDto.getLoanApplicationReference())
                .build();

        when(loanOriginationFeignHandler.getGuaranteeGuarantorByCif(anyString(), anyString()))
                .thenReturn(guaranteeGuarantorDto);

        LoanGuaranteeDTO loanGuaranteeDTO = GuaranteeMockHandler.mockLoanGuaranteeDTO(
                List.of(GuarantorDTO.GuarantorStatus.SIGNED,
                        GuarantorDTO.GuarantorStatus.SIGNED)
        );

        when(loanOriginationFeignHandler.signLoanApplicationByGuarantor(anyString(), anyString()))
                .thenReturn(loanGuaranteeDTO);

        LoanSignContractRequest loanSignContractRequest = LoanSignContractRequest.newBuilder()
                .setLoanApplicationId(loanApplicationDto.getLoanApplicationReference())
                .build();

        assertThrows(LoanGeneralException.class, () -> selfFacadeService.signContract(requestId, loanSignContractRequest));
    }

    @AfterEach
    public void afterEach() {
        securityUtilsMockedStatic.close();
    }
}