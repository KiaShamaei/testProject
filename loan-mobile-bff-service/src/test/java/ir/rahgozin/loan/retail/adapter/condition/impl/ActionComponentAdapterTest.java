package ir.rahgozin.loan.retail.adapter.condition.impl;

import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.adapter.creditstate.impl.ProductCreditStateAdapterImpl;
import ir.rahgozin.loan.retail.adapter.creditstate.mapper.ProductCreditStateMapperImpl;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.mapper.ActionButtonMapperImpl;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.dto.CustomerProductDetailDTO;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapperImpl;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapper;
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
import solutions.saman.bluebank.LoanConditionSection;
import solutions.saman.presentation.ActionButton;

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
        CreditEngineMockHandler.class,
        ProtoMapperUtilImpl.class,
        ProductCreditStateMapperImpl.class,
        ConditionTemplateMapperImpl.class,
        ActionComponentAdapter.class,
        ProductMockHandler.class,
        ImageAssetFactoryMockHandler.class,
        ConditionSectionMockHandler.class,
        LoanApplicationMockHandler.class,
        HintMapperImpl.class,
        ActionButtonMapperImpl.class,
})
class ActionComponentAdapterTest extends BaseUnitTest {
    @Autowired
    ActionComponentAdapter actionComponentAdapter;
    @Autowired
    LoanApplicationMockHandler loanApplicationMockHandler;
    @Autowired
    ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    ProductMockHandler productMockHandler;
    @Autowired
    ConditionSectionMockHandler conditionSectionMockHandler;
    @Autowired
    CreditEngineMockHandler creditEngineMockHandler;
    @Autowired
    HintMapper hintMapper;
    @MockBean
    ImageAssetFactory imageAssetFactory;
    @MockBean
    GlobalAppInfo globalAppInfo;
    @MockBean
    ProductService productService;

    @BeforeEach
    void setUp() {
        when(imageAssetFactory.createImagePath(anyString(), anyString()))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        when(globalAppInfo.getGrayListProductImagePath())
                .thenReturn("products/gray-list/");
        when(globalAppInfo.getCreditStateImagePath())
                .thenReturn("credit-state/image/");
    }

    @Test
    void givenLoanConditionSectionAdapterDTO_whenLoanApplicationStateIsWaitingForInquiry_thenVerifyAdaptedComponentWithInputActionComponent() {
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        var loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto(GetLoanApplicationDto.Status.WAITING_FOR_INQUIRY);
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.WAITING_FOR_INQUIRY);
        note.put(ConditionSectionBundle.PRODUCT, productStatusDtos.get(0));
        note.put(ConditionSectionBundle.CONDITION_SECTION, conditionSectionMockHandler.mockConditionSection(ConditionSection.Code.GENERAL));
        note.put(ConditionSectionBundle.LOAN_APPLICATION, loanApplicationDto);

        var actionComponentDTO = conditionSectionMockHandler.mockActionComponentDTO();
        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(actionComponentDTO)
                .bundle(note)
                .sectionChileId("")
                .build();
        LoanConditionSection adaptedSection = actionComponentAdapter.adapt(dto);
        assertEquals(actionComponentDTO.getDescription(), adaptedSection.getActionComponent().getDescription());
        assertEquals(actionComponentDTO.getTitle(), adaptedSection.getActionComponent().getTitle());
        assertEquals(actionComponentDTO.getButtonAction().getAbsoluteAddress(), adaptedSection.getActionComponent().getAction().getActionUri().getAbsoluteString());
        assertEquals(actionComponentDTO.getButtonAction().getTitle(), adaptedSection.getActionComponent().getAction().getTitle());
    }

    @Test
    void givenLoanConditionSectionAdapterDTO_whenLoanApplicationStateIsGrayList_thenVerifyAdaptedComponentWithInputActionComponent() {
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.GRAY_LIST_FIRST_STEP);
        note.put(ConditionSectionBundle.PRODUCT, productStatusDtos.get(0));
        note.put(ConditionSectionBundle.CONDITION_SECTION, conditionSectionMockHandler.mockConditionSection(ConditionSection.Code.GENERAL));

        var actionComponentDTO = conditionSectionMockHandler.mockActionComponentDTO();
        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(actionComponentDTO)
                .bundle(note)
                .sectionChileId("")
                .build();
        LoanConditionSection adaptedSection = actionComponentAdapter.adapt(dto);
        assertEquals(actionComponentDTO.getDescription(), adaptedSection.getActionComponent().getDescription());
        assertEquals(actionComponentDTO.getTitle(), adaptedSection.getActionComponent().getTitle());
        assertEquals(actionComponentDTO.getButtonAction().getAbsoluteAddress(), adaptedSection.getActionComponent().getAction().getActionUri().getAbsoluteString());
        assertEquals(actionComponentDTO.getButtonAction().getTitle(), adaptedSection.getActionComponent().getAction().getTitle());
        assertEquals(actionComponentDTO.getMarkdownDescription(), adaptedSection.getActionComponent().getMarkdownDescription());
    }

    @Test
    void givenLoanConditionSectionAdapterDTO_whenLoanApplicationStateIsGrayListAndMinAndMaxMustBeSetInDeeplinkForConditionSectionWithCalculatorCode_thenVerifyAdaptedComponentWithInputActionComponent() {
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.GRAY_LIST_FIRST_STEP);
        note.put(ConditionSectionBundle.PRODUCT, productStatusDtos.get(0));
        note.put(ConditionSectionBundle.CONDITION_SECTION, conditionSectionMockHandler.mockConditionSection(ConditionSection.Code.INSTALLMENT_CALCULATOR));
        note.put(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS, CustomerProductDetailDTO.builder()
                .isCreditEngineInquiryRequired(true).isGrayList(true).isWhiteList(false).build());
        note.put(ConditionSectionBundle.CREDIT_STATE, creditEngineMockHandler.mockWaitingCreditState());

        var actionComponentDTO = conditionSectionMockHandler.mockCalculatorActionComponentDTO();
        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(actionComponentDTO)
                .bundle(note)
                .sectionChileId("")
                .build();
        LoanConditionSection adaptedSection = actionComponentAdapter.adapt(dto);
        assertEquals(actionComponentDTO.getDescription(), adaptedSection.getActionComponent().getDescription());
        assertEquals(actionComponentDTO.getTitle(), adaptedSection.getActionComponent().getTitle());
        assertEquals(actionComponentDTO.getButtonAction().getAbsoluteAddress(), adaptedSection.getActionComponent().getAction().getActionUri().getAbsoluteString());
        assertEquals(actionComponentDTO.getButtonAction().getTitle(), adaptedSection.getActionComponent().getAction().getTitle());
        assertEquals(actionComponentDTO.getMarkdownDescription(), adaptedSection.getActionComponent().getMarkdownDescription());
    }

    @Test
    void givenLoanConditionSectionAdapterDTO_whenActionComponentNotContainsButton_thenVerifyAdaptedComponentWithInputActionComponent() {
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.GRAY_LIST_FIRST_STEP);
        note.put(ConditionSectionBundle.PRODUCT, productStatusDtos.get(0));
        note.put(ConditionSectionBundle.CONDITION_SECTION, conditionSectionMockHandler.mockConditionSection(ConditionSection.Code.INSTALLMENT_CALCULATOR));
        note.put(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS, CustomerProductDetailDTO.builder()
                .isCreditEngineInquiryRequired(true).isGrayList(true).isWhiteList(false).build());
        note.put(ConditionSectionBundle.CREDIT_STATE, creditEngineMockHandler.mockWaitingCreditState());

        var actionComponentDTO = conditionSectionMockHandler.mockActionComponentDTOWithoutButton();
        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(actionComponentDTO)
                .bundle(note)
                .sectionChileId("")
                .build();
        LoanConditionSection adaptedSection = actionComponentAdapter.adapt(dto);
        assertEquals(actionComponentDTO.getDescription(), adaptedSection.getActionComponent().getDescription());
        assertEquals(actionComponentDTO.getTitle(), adaptedSection.getActionComponent().getTitle());
        assertEquals(ActionButton.getDefaultInstance(), adaptedSection.getActionComponent().getAction());
        assertEquals(actionComponentDTO.getMarkdownDescription(), adaptedSection.getActionComponent().getMarkdownDescription());
    }
}