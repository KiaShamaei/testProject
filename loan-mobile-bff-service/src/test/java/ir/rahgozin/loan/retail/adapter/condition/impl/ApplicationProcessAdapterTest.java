package ir.rahgozin.loan.retail.adapter.condition.impl;

import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.adapter.creditstate.impl.ProductCreditStateAdapterImpl;
import ir.rahgozin.loan.retail.adapter.creditstate.mapper.ProductCreditStateMapperImpl;
import ir.rahgozin.loan.retail.adapter.loanapplication.impl.LoanApplicationAdapterImpl;
import ir.rahgozin.loan.retail.adapter.loanapplication.mapper.LoanApplicationMapperImpl;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.client.account.AccountFeignHandler;
import ir.rahgozin.loan.retail.client.config.ConfigFeignHandler;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanEstablishmentFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.ProtoMathUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.mapper.ActionButtonMapperImpl;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapperImpl;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.repository.hint.HintProfileRepository;
import ir.rahgozin.loan.retail.repository.hint.HintRepository;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapperImpl;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.hint.impl.HintProfileServiceImpl;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.utils.mockhandler.ConditionSectionMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ImageAssetFactoryMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.LoanApplicationMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ProductMockHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.LoanConditionSection;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        ProductCreditStateAdapterImpl.class,
        ImageAssetFactoryMockHandler.class,
        ProtoMapperUtilImpl.class,
        HintMapperImpl.class,
        HintProfileServiceImpl.class,
        ProductCreditStateMapperImpl.class,
        ConditionTemplateMapperImpl.class,
        ApplicationProcessAdapter.class,
        ProductMockHandler.class,
        ImageAssetFactoryMockHandler.class,
        ConditionSectionMockHandler.class,
        LoanApplicationMapperImpl.class,
        LoanApplicationMockHandler.class,
        LoanApplicationAdapterImpl.class,
        ProtoMathUtil.class,
        StringMapperUtilImpl.class,
        ActionButtonMapperImpl.class,
        GuarantorMapperImpl.class
})
class ApplicationProcessAdapterTest extends BaseUnitTest {
    @Autowired
    ApplicationProcessAdapter applicationProcessAdapter;
    @Autowired
    LoanApplicationMockHandler loanApplicationMockHandler;
    @Autowired
    ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    ProductMockHandler productMockHandler;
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
        when(imageAssetFactory.createImagePath(anyString(), anyString()))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        when(globalAppInfo.getGrayListProductImagePath())
                .thenReturn("products/gray-list/");
        when(globalAppInfo.getLoanApplicationProcessesImagePath())
                .thenReturn("loanApplication/image/");
        when(globalAppInfo.getCreditStateImagePath())
                .thenReturn("credit-state/image/");
        when(productService.getByCode(any(String.class)))
                .thenReturn(productMockHandler.mockProductForCondition(ConditionTemplate.State.WAITING_FOR_SIGN, false));
        when(imageAssetFactory.createImagePath(anyString(), anyString()))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(imageAssetFactory.createAnimatedImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
    }

    @Test
    void givenLoanConditionSectionAdapterDTO_whenConditionTemplateStateIsWaitingForInquiry_thenVerifyTheAdaptedSectionWithInputValues() {
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.WAITING_FOR_INQUIRY);
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.WAITING_FOR_INQUIRY);
        note.put(ConditionSectionBundle.PRODUCT, productStatusDtos.get(0));
        note.put(ConditionSectionBundle.CONDITION_SECTION, ConditionSectionMockHandler.mockConditionSection());
        note.put(ConditionSectionBundle.LOAN_APPLICATION, loanApplicationDto);

        var applicationProcessDTO = conditionSectionMockHandler.mockApplicationProcessDto();
        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(applicationProcessDTO)
                .bundle(note)
                .sectionChileId("")
                .build();

        LoanConditionSection adaptedSection = applicationProcessAdapter.adapt(dto);
        assertEquals(loanApplicationDto.getLoanPrincipalAmount().toString(), adaptedSection.getApplicationProcess().getLoanApplication().getPrincipalAmount().getValue().getRawValue());
        assertEquals(applicationProcessDTO.getExplanation(), adaptedSection.getApplicationProcess().getExplanation());
        assertEquals(applicationProcessDTO.getButtonAction().getTitle(), adaptedSection.getApplicationProcess().getActionButton().getTitle());
        assertEquals(applicationProcessDTO.getButtonAction().getAbsoluteAddress(), adaptedSection.getApplicationProcess().getActionButton().getActionUri().getAbsoluteString());
    }
}