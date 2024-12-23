package ir.rahgozin.loan.retail.adapter.condition.impl;

import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.adapter.creditstate.impl.ProductCreditStateAdapterImpl;
import ir.rahgozin.loan.retail.adapter.creditstate.mapper.ProductCreditStateMapperImpl;
import ir.rahgozin.loan.retail.adapter.loanapplication.impl.LoanApplicationAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loanapplication.mapper.LoanApplicationMapperImpl;
import ir.rahgozin.loan.retail.adapter.loanbanner.impl.LoanBannerAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loanbanner.mapper.LoanBannerMapperImpl;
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
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.mapper.ActionButtonMapperImpl;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapperImpl;
import ir.rahgozin.loan.retail.repository.bffconfiguration.entity.BFFConfiguration;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.repository.hint.HintProfileRepository;
import ir.rahgozin.loan.retail.repository.hint.HintRepository;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapperImpl;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.hint.impl.HintProfileServiceImpl;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.utils.mockhandler.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.LoanConditionTemplateFooter;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        ProductCreditStateAdapterImpl.class,
        ImageAssetFactoryMockHandler.class,
        ProtoMapperUtilImpl.class,
        ProductCreditStateMapperImpl.class,
        ConditionTemplateMapperImpl.class,
        LoanApplicationMockHandler.class,
        FooterActionButtonAdapter.class,
        HintMapperImpl.class,
        HintProfileServiceImpl.class,
        ImageAssetFactoryMockHandler.class,
        ConditionSectionMockHandler.class,
        LoanApplicationAdapterImpl.class,
        LoanBannerAdapterImpl.class,
        LoanBannerMapperImpl.class,
        LoanApplicationMapperImpl.class,
        ProductMockHandler.class,
        StringMapperUtilImpl.class,
        ProtoMathUtil.class,
        BannerMockHandler.class,
        ActionButtonMapperImpl.class,
        GuarantorMapperImpl.class
})
class FooterActionButtonAdapterTest extends BaseUnitTest {
    @Autowired
    FooterActionButtonAdapter footerActionButtonAdapter;
    @Autowired
    ProductMockHandler productMockHandler;
    @Autowired
    LoanApplicationMockHandler loanApplicationMockHandler;
    @Autowired
    ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    ConditionSectionMockHandler conditionSectionMockHandler;
    @MockBean
    ImageAssetFactory imageAssetFactory;
    @MockBean
    GlobalAppInfo globalAppInfo;
    @MockBean
    ProductService productService;
    @MockBean
    AccountFeignHandler accountFeignHandler;
    @MockBean
    LoanEstablishmentFeignHandler loanEstablishmentFeignHandler;
    @MockBean
    ConfigFeignHandler configFeignHandler;
    @MockBean
    BFFConfigurationService bffConfigurationService;
    @MockBean
    HintProfileRepository hintProfileRepository;
    @MockBean
    HintRepository hintRepository;

    @BeforeEach
    void setUp() {
        when(imageAssetFactory.createIconPath(anyString()))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        when(globalAppInfo.getGrayListProductImagePath())
                .thenReturn("products/gray-list/");
        when(globalAppInfo.getLoanApplicationProcessesImagePath())
                .thenReturn("loanApplication/image/");
        when(globalAppInfo.getCreditStateImagePath())
                .thenReturn("credit-state/image/");
        when(imageAssetFactory.createImagePath(anyString(), anyString()))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(configFeignHandler.getInquiryCoolDownCuration())
                .thenReturn(new GetConfigDto("COOL_DOWN_DURATION", 1440L));
        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setValue("action://toast/display?message=test&event.action=reinquiry-disabled");
        when(bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.LOAN_APPLICATION_INQUIRY_REJECTED_DISABLED_MESSAGE))
                .thenReturn(bffConfiguration);
    }

    @Test
    void givenLoanConditionSectionAdapterDTO_whenLoanApplicationIsWaitingForInquiry_thenVerifyTheAdaptedFooterWithInputValues() {
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.WAITING_FOR_INQUIRY);
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.WAITING_FOR_INQUIRY);
        note.put(ConditionSectionBundle.PRODUCT, productStatusDtos.get(0));
        note.put(ConditionSectionBundle.CONDITION_SECTION, "1");
        note.put(ConditionSectionBundle.LOAN_APPLICATION, loanApplicationDto);

        var footerActionButton = conditionSectionMockHandler.mockFooterActionButton();
        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(footerActionButton)
                .bundle(note)
                .sectionChileId("")
                .build();

        LoanConditionTemplateFooter adaptedFooter = footerActionButtonAdapter.adapt(dto);

        assertEquals(footerActionButton.getActionButtons().size(), adaptedFooter.getActionButtonsCount());
        assertEquals(footerActionButton.getActionButtons().get(0).getAbsoluteAddress(), adaptedFooter.getActionButtons(0).getActionUri().getAbsoluteString());
        assertEquals(footerActionButton.getActionButtons().get(1).getAbsoluteAddress(), adaptedFooter.getActionButtons(1).getActionUri().getAbsoluteString());
        assertEquals(footerActionButton.getActionButtons().get(0).getTitle(), adaptedFooter.getActionButtons(0).getTitle());
        assertEquals(footerActionButton.getActionButtons().get(1).getTitle(), adaptedFooter.getActionButtons(1).getTitle());
    }
}