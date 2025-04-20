package ir.rahgozin.loan.retail.adapter.condition.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.adapter.loanapplication.impl.LoanApplicationAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loanapplication.mapper.LoanApplicationMapperImpl;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.client.account.AccountFeignHandler;
import ir.rahgozin.loan.retail.client.config.ConfigFeignHandler;
import ir.rahgozin.loan.retail.client.config.model.GetConfigDto;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanEstablishmentFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.ProtoMathUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.mapper.ActionButtonMapperImpl;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapperImpl;
import ir.rahgozin.loan.retail.repository.bffconfiguration.entity.BFFConfiguration;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.dto.CustomerProductDetailDTO;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapperImpl;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.utils.mockhandler.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.LoanConditionSection;

import java.time.ZonedDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({ActionButtonMapperImpl.class,
        ProductMockHandler.class,
        GuarantorComponentAdapter.class,
        LoanApplicationMockHandler.class,
        ImageAssetFactoryMockHandler.class,
        ConditionSectionMockHandler.class,
        ConditionTemplateMapperImpl.class,
        ActionButtonMapperImpl.class,
        GuarantorMapperImpl.class,
        ProtoMapperUtilImpl.class,
        LoanApplicationMapperImpl.class,
        ProtoMathUtil.class,
        StringMapperUtilImpl.class,
        HintMapperImpl.class,
        LoanApplicationAdapterImpl.class
})
class GuarantorDTOComponentAdapterTest extends BaseUnitTest {
    @Autowired
    GuarantorComponentAdapter guarantorComponentAdapter;
    @Autowired
    ProductMockHandler productMockHandler;
    @Autowired
    ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    ConditionSectionMockHandler conditionSectionMockHandler;
    @MockBean
    ImageAssetFactory imageAssetFactory;
    @MockBean
    GlobalAppInfo globalAppInfo;
    @MockBean
    BFFConfigurationService configurationService;
    @MockBean
    AccountFeignHandler accountFeignHandler;
    @MockBean
    LoanEstablishmentFeignHandler loanEstablishmentFeignHandler;
    @MockBean
    ConfigFeignHandler configFeignHandler;
    @MockBean
    ProductService productService;

    MockedStatic<SecurityUtils> securityUtilsMockedStatic;

    public static Stream<Arguments> mockLoanApplication() {
        List<GetLoanApplicationDto> applicationDtos = List.of(
                LoanApplicationMockHandler.mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status.WAITING_FOR_ADD_GUARANTOR, 2, 1),
                LoanApplicationMockHandler.mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status.WAITING_FOR_ADD_GUARANTOR, 3, 0),
                LoanApplicationMockHandler.mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status.WAITING_FOR_ADD_GUARANTOR, 3, 3)
        );
        return applicationDtos.stream().map(Arguments::of);
    }

    @BeforeEach
    void setUp() {
        when(imageAssetFactory.createIconPath(anyString()))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(imageAssetFactory.createImagePath(anyString(), anyString()))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        securityUtilsMockedStatic = Mockito.mockStatic(SecurityUtils.class);
        when(SecurityUtils.getCif())
                .thenReturn("10003333");
    }

    @ParameterizedTest
    @MethodSource({"mockLoanApplication"})
    void givenGuarantorComponent_whileLoanApplicationStatusIsWaitingForAddGuarantor_thenValidateAdaptedSection(GetLoanApplicationDto loanApplicationDto) {
        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setValue("action://toast/display?message=test toast");
        when(configurationService.get(BFFConfigurationEnum.DISABLED_REGISTER_GUARANTOR_BUTTON_TOAST))
                .thenReturn(bffConfiguration);
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.WAITING_FOR_ADD_GUARANTOR);
        note.put(ConditionSectionBundle.PRODUCT, productStatusDtos.get(0));
        note.put(ConditionSectionBundle.CONDITION_SECTION, ConditionSectionMockHandler.mockConditionSection());
        note.put(ConditionSectionBundle.LOAN_APPLICATION, loanApplicationDto);
        List<String> guarantorsCif = loanApplicationDto.getGuarantorDetail().getGuarantors().stream().map(GuarantorDTO::getCif).toList();
        note.put(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS, productMockHandler.mockCustomerProductDetailDto(guarantorsCif));

        var guarantorComponentDTO = conditionSectionMockHandler.mockGuarantorComponentDTO();
        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(guarantorComponentDTO)
                .bundle(note)
                .sectionChileId("")
                .build();

        LoanConditionSection adaptedGuarantorSection = guarantorComponentAdapter.adapt(dto);
        boolean buttonDisabled = adaptedGuarantorSection.getGuarantorSection().getGuarantorsList().stream().anyMatch(loanApplicationGuarantor -> !loanApplicationGuarantor.hasPerson());

        assertEquals(guarantorComponentDTO.getTitle(), adaptedGuarantorSection.getGuarantorSection().getTitle());
        if (loanApplicationDto.getGuarantorDetail().getGuarantors().size() == loanApplicationDto.getGuarantorDetail().getGuarantorsCount()) {
            assertEquals(guarantorComponentDTO.getActionButtons().get(0).getAbsoluteAddress(), adaptedGuarantorSection.getGuarantorSection().getActionButtons(0).getActionUri().getAbsoluteString());
        } else {
            assertEquals(bffConfiguration.getStringValue(), adaptedGuarantorSection.getGuarantorSection().getActionButtons(0).getActionUri().getAbsoluteString());
        }
        assertEquals(guarantorComponentDTO.getActionButtons().get(0).getTitle(), adaptedGuarantorSection.getGuarantorSection().getActionButtons(0).getTitle());
        assertEquals(buttonDisabled, adaptedGuarantorSection.getGuarantorSection().getActionButtons(0).getDisabled());
    }

    @Test
    void givenGuarantorComponent_whileLoanApplicationStatusIsRejected_thenValidateAdaptedSection() {
        GetLoanApplicationDto loanApplicationDto = LoanApplicationMockHandler.mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status.INQUIRY_REJECTED, 2, 2);
        loanApplicationDto.getGuarantorDetail().getGuarantors().get(0).setStatus(GuarantorDTO.GuarantorStatus.INQUIRY_ACCEPTED);
        loanApplicationDto.getGuarantorDetail().getGuarantors().get(1).setStatus(GuarantorDTO.GuarantorStatus.INQUIRY_ACCEPTED);
        loanApplicationDto.setLastInquiryDate(ZonedDateTime.now());
        loanApplicationDto.setInquiriesResult(Map.of("SAMAT", Boolean.FALSE, "BOUNCED_CHEQUE", Boolean.FALSE, "SCORE", Boolean.FALSE, "BLU_BLACKLIST", Boolean.FALSE));

        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setValue("action://toast/display?message=test toast");
        when(configurationService.getGeneralConfig(BFFConfigurationEnum.LOAN_APPLICATION_INQUIRY_REJECTED_DISABLED_MESSAGE))
                .thenReturn(bffConfiguration);

        GetConfigDto<Long> configDto = new GetConfigDto<>();
        configDto.setValue(1440L);
        when(configFeignHandler.getInquiryCoolDownCuration())
                .thenReturn(configDto);

        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.INQUIRY_REJECTED);
        note.put(ConditionSectionBundle.PRODUCT, productStatusDtos.get(0));
        note.put(ConditionSectionBundle.CONDITION_SECTION, ConditionSectionMockHandler.mockConditionSection());
        note.put(ConditionSectionBundle.LOAN_APPLICATION, loanApplicationDto);
        List<String> guarantorsCif = loanApplicationDto.getGuarantorDetail().getGuarantors().stream().map(GuarantorDTO::getCif).toList();
        CustomerProductDetailDTO customerProductDetailDto = productMockHandler.mockCustomerProductDetailDto(guarantorsCif);
        customerProductDetailDto.setBorrowerInfo(PartyMockHandler.mockCustomer("10003333"));
        note.put(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS, customerProductDetailDto);

        var guarantorComponentDTO = conditionSectionMockHandler.mockGuarantorComponentDTO();
        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(guarantorComponentDTO)
                .bundle(note)
                .sectionChileId("")
                .build();

        LoanConditionSection adaptedGuarantorSection = guarantorComponentAdapter.adapt(dto);

        assertEquals(guarantorComponentDTO.getActionButtons().get(0).getTitle(), adaptedGuarantorSection.getGuarantorSection().getActionButtons(0).getTitle());
        assertTrue(adaptedGuarantorSection.getGuarantorSection().getActionButtons(0).getDisabled());
    }

    @AfterEach
    public void afterEach() {
        securityUtilsMockedStatic.close();
    }
}