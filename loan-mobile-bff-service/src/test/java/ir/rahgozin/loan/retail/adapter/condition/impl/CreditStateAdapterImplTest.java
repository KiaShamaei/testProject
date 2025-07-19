package ir.rahgozin.loan.retail.adapter.condition.impl;

import com.blubank.commons.types.util.NumberUtil;
import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.impl.CreditStateAdapterImpl;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.CreditStateAdapterFactory;
import ir.rahgozin.loan.retail.adapter.condition.creditstate.strategy.impl.*;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.adapter.creditstate.mapper.ProductCreditStateMapperImpl;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.CreditEngineReason;
import ir.rahgozin.loan.retail.model.enumuration.HintKey;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.model.mapper.ActionButtonMapperImpl;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.repository.hint.HintProfileRepository;
import ir.rahgozin.loan.retail.repository.hint.HintRepository;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.dto.CreditStateDTO;
import ir.rahgozin.loan.retail.service.condition.dto.CustomerProductDetailDTO;
import ir.rahgozin.loan.retail.service.hint.impl.HintManagementServiceImpl;
import ir.rahgozin.loan.retail.service.hint.impl.HintProfileServiceImpl;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapper;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.service.product.impl.ProductStatusServiceImpl;
import ir.rahgozin.loan.retail.service.productgraylist.ProductGrayListManagementService;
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
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.base.Amount;
import solutions.saman.bluebank.LoanBadgeStatus;
import solutions.saman.bluebank.LoanConditionSection;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        ImageAssetFactoryMockHandler.class,
        ProtoMapperUtilImpl.class,
        HintMapperImpl.class,
        CreditStateAdapterImpl.class,
        ActionButtonMapperImpl.class,
        HintProfileServiceImpl.class,
        ProductCreditStateMapperImpl.class,
        CreditEngineMockHandler.class,
        HintMockHandler.class,
        ConditionSectionMockHandler.class,
        ProductMockHandler.class,
        CreditStateAdapterFactory.class,
        BlockCreditStateAdapterStrategyImpl.class,
        WaitingCreditStateAdapterStrategyImpl.class,
        InProgressCreditStateAdapterStrategyImpl.class,
        HintManagementServiceImpl.class,
        CompletedCreditStateAdapterStrategyImpl.class,
        ProductStatusServiceImpl.class,
        GrayListCreditStateAdapterStrategyImpl.class,
        WhiteListCreditStateAdapterStrategyImpl.class
})
class CreditStateAdapterImplTest extends BaseUnitTest {
    @Autowired
    CreditStateAdapterImpl creditStateAdapterImpl;
    @Autowired
    HintMockHandler hintMockHandler;
    @Autowired
    ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    ProductMockHandler productMockHandler;
    @Autowired
    CreditEngineMockHandler creditEngineMockHandler;
    @Autowired
    ConditionSectionMockHandler conditionSectionMockHandler;
    @Autowired
    HintMapper hintMapper;
    @MockBean
    HintProfileRepository hintProfileRepository;
    @MockBean
    ProductService productService;
    @MockBean
    ImageAssetFactory imageAssetFactory;
    @MockBean
    ProductGrayListManagementService productGrayListManagementService;
    @MockBean
    GlobalAppInfo globalAppInfo;
    @MockBean
    HintRepository hintRepository;

    MockedStatic<SecurityUtils> securityUtilsMockedStatic;

    @BeforeEach
    void setUp() {
        when(productService.getProductHints(anyString()))
                .thenReturn(hintMockHandler.mockHintList());
        when(productService.getProductHintsByPages(anyString(), anyList()))
                .thenReturn(hintMockHandler.mockHintList());
        when(imageAssetFactory.createIconPath(anyString()))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(imageAssetFactory.createImagePath(anyString(), anyString()))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(productService.getByCode(anyString()))
                .thenReturn(productMockHandler.mockProductForCondition(ConditionTemplate.State.WHITE_LIST_FIRST_STEP, false));
        securityUtilsMockedStatic = Mockito.mockStatic(SecurityUtils.class);
        when(SecurityUtils.getCif())
                .thenReturn("10003333");
        when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("white-list-path");
        when(globalAppInfo.getGrayListProductImagePath())
                .thenReturn("gray-list-path");
    }

    public static Stream<Arguments> mockInProgressCreditStatesMethodSource() {
        return CreditEngineMockHandler.mockInProgressCreditStates().stream().map(Arguments::of);
    }

    public static Stream<Arguments> mockFirstLoanCompletedCreditStatesMethodSource() {
        return CreditEngineMockHandler.mockCompletedCreditStates(0).stream().map(Arguments::of);
    }

    public static Stream<Arguments> mockNextLoanCompletedCreditStatesMethodSource() {
        return CreditEngineMockHandler.mockCompletedCreditStates(1).stream().map(Arguments::of);
    }

    public static Stream<Arguments> mockUserBlockCreditStatesMethodSource() {
        return CreditEngineMockHandler.mockUserBlockCreditStates().stream().map(Arguments::of);
    }

    public static Stream<Arguments> mockLoanBlockCreditStatesMethodSource() {
        return CreditEngineMockHandler.mockLoanBlockCreditStates().stream().map(Arguments::of);
    }

    @ParameterizedTest
    @MethodSource({"mockInProgressCreditStatesMethodSource"})
    void givenCreditEnginResponse_whenStateIsGrayListFirstStepAndCreditEnginStatusIsInProgress_thenValidateAdaptedSection(CreditEngineResponseDto creditEngineResponseDto) {
        when(productGrayListManagementService.isGrayList(any(Product.class), any(ProductStatusDto.class), anyString()))
                .thenReturn(true);
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForGrayList();
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.GRAY_LIST_FIRST_STEP);
        note.put(ConditionSectionBundle.PRODUCT, productStatusDtos.get(0));
        note.put(ConditionSectionBundle.CREDIT_STATE, creditEngineResponseDto);
        note.put(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS, productMockHandler.mockCustomerProductDetailDto(false, productStatusDtos.get(0).getCode()));
        note.put(ConditionSectionBundle.CONDITION_SECTION, ConditionSectionMockHandler.mockConditionSection());
        var creditStateDTO = conditionSectionMockHandler.mockFirstLoanGrayListCreditStateDto();
        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(creditStateDTO)
                .bundle(note)
                .sectionChileId("")
                .build();

        LoanConditionSection adaptedSection = creditStateAdapterImpl.adapt(dto);

        HintKey hintKey = hintMapper.mapToHintType(creditEngineResponseDto.getState());
        Hint hint = hintMockHandler.mockHintList().stream().filter(h -> h.getKey().equals(hintKey)).findFirst().get();
        String expectedTitle = creditStateDTO.getTitle().formatted(NumberUtil.convertNumberToText(creditEngineResponseDto.getMaxLevelAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE)));

        assertEquals(1, adaptedSection.getCreditState().getActionButtonsCount());
        assertEquals(expectedTitle, adaptedSection.getCreditState().getTitle());
        assertEquals(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_INACTIVE), adaptedSection.getCreditState().getBadgeStatus().getText());
        assertEquals(creditEngineResponseDto.getAvailableAmount().toString(), adaptedSection.getCreditState().getAvailableAmount().getValue().getRawValue());
        assertEquals(creditStateDTO.getAvailableAmountDescription(), adaptedSection.getCreditState().getAvailableAmountDescription());
        String expectedHintMessage = hint.getMessage().formatted(NumberUtil.convertNumberToText(creditEngineResponseDto.getCurrentStepAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE)));
        assertEquals(expectedHintMessage, adaptedSection.getCreditState().getHints(0).getMessage());
        assertEquals(hint.isHasIcon(), adaptedSection.getCreditState().getHints(0).getHasIcon());
        assertEquals(3, adaptedSection.getCreditState().getCreditStateStepsCount());
    }


    @ParameterizedTest
    @MethodSource({"mockFirstLoanCompletedCreditStatesMethodSource"})
    void givenCreditEnginResponse_whenStateIsWhiteListFirstStepAndCreditEnginStatusIsCompleted_thenValidateAdaptedSection(CreditEngineResponseDto creditEngineResponseDto) {
        when(productGrayListManagementService.isGrayList(any(Product.class), any(ProductStatusDto.class), anyString()))
                .thenReturn(false);
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        CreditStateDTO creditStateDTO;
        CustomerProductDetailDTO customerProductDetailDTO;
        ProductStatusDto productStatusDto = productStatusDtos.get(0);
        if (creditEngineResponseDto.getState().getReason().equals(CreditEngineReason.PENDING_WHITELIST.getReason())) {
            note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.GRAY_LIST_FIRST_STEP);
            creditStateDTO = conditionSectionMockHandler.mockFirstLoanGrayListCreditStateDto();
            customerProductDetailDTO = productMockHandler.mockCustomerProductDetailDto(false, productStatusDto.getCode());
        } else {
            note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.WHITE_LIST_FIRST_STEP);
            creditStateDTO = conditionSectionMockHandler.mockFirstLoanWhiteListCreditStateDto();
            customerProductDetailDTO = productMockHandler.mockCustomerProductDetailDto(true, productStatusDto.getCode());
        }
        note.put(ConditionSectionBundle.PRODUCT, productStatusDto);
        note.put(ConditionSectionBundle.CREDIT_STATE, creditEngineResponseDto);
        note.put(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS, customerProductDetailDTO);
        note.put(ConditionSectionBundle.CONDITION_SECTION, ConditionSectionMockHandler.mockConditionSection());

        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(creditStateDTO)
                .bundle(note)
                .sectionChileId("")
                .build();

        LoanConditionSection adaptedSection = creditStateAdapterImpl.adapt(dto);


        HintKey hintKey = hintMapper.mapToHintType(creditEngineResponseDto.getState());
        Hint hint = hintMockHandler.mockHintList().stream().filter(h -> h.getKey().equals(hintKey)).findFirst().get();
        String expectedTitle = creditStateDTO.getTitle().formatted(NumberUtil.convertNumberToText(creditEngineResponseDto.getMaxLevelAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE)));
        if (creditEngineResponseDto.getState().getReason().equals(CreditEngineReason.PENDING_WHITELIST.getReason())) {
            assertEquals(1, adaptedSection.getCreditState().getActionButtonsCount());
        } else {
            assertEquals(2, adaptedSection.getCreditState().getActionButtonsCount());
        }
        assertEquals(expectedTitle, adaptedSection.getCreditState().getTitle());
        if (creditEngineResponseDto.getState().getReason().equals(CreditEngineReason.PENDING_WHITELIST.getReason())) {
            assertEquals(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_WAITING_FOR_ACTIVATION), adaptedSection.getCreditState().getBadgeStatus().getText());
        } else {
            assertEquals(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_ACTIVE), adaptedSection.getCreditState().getBadgeStatus().getText());
        }
        if (customerProductDetailDTO.isWhiteList()) {
            assertEquals(productStatusDto.getMaxAmount().toString(), adaptedSection.getCreditState().getAvailableAmount().getValue().getRawValue());
        } else {
            assertEquals(creditEngineResponseDto.getAvailableAmount().toString(), adaptedSection.getCreditState().getAvailableAmount().getValue().getRawValue());
        }
        assertEquals(creditStateDTO.getAvailableAmountDescription(), adaptedSection.getCreditState().getAvailableAmountDescription());
        assertEquals(hint.getMessage(), adaptedSection.getCreditState().getHints(0).getMessage());
        assertEquals(hint.isHasIcon(), adaptedSection.getCreditState().getHints(0).getHasIcon());
        if (!creditEngineResponseDto.getState().getReason().equals(CreditEngineReason.SETTLEMENT_LOAN_BY_GOOD_CUSTOMER.getReason())) {
            assertEquals(3, adaptedSection.getCreditState().getCreditStateStepsCount());
        }
    }

    @ParameterizedTest
    @MethodSource({"mockNextLoanCompletedCreditStatesMethodSource"})
    void givenCreditEnginResponse_whenStateIsWhiteListNextStepAndCreditEnginStatusIsCompleted_thenValidateAdaptedSection(CreditEngineResponseDto creditEngineResponseDto) {
        when(productGrayListManagementService.isGrayList(any(Product.class), any(ProductStatusDto.class), anyString()))
                .thenReturn(false);
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.WHITE_LIST_NEXT_STEP);
        note.put(ConditionSectionBundle.PRODUCT, productStatusDtos.get(0));
        note.put(ConditionSectionBundle.CREDIT_STATE, creditEngineResponseDto);
        note.put(ConditionSectionBundle.CONDITION_SECTION, ConditionSectionMockHandler.mockConditionSection());
        note.put(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS, productMockHandler.mockCustomerProductDetailDto(true, productStatusDtos.get(0).getCode()));

        var creditStateDTO = conditionSectionMockHandler.mockNextLoanWhiteListCreditStateDto();
        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(creditStateDTO)
                .bundle(note)
                .sectionChileId("")
                .build();

        LoanConditionSection adaptedSection = creditStateAdapterImpl.adapt(dto);


        HintKey hintKey = hintMapper.mapToHintType(creditEngineResponseDto.getState());
        if (creditEngineResponseDto.getState().getReason().equals(CreditEngineReason.PENDING_WHITELIST.getReason())) {
            hintKey = HintKey.COMPLETED_STEP_PASS;
        }
        HintKey finalHintKey = hintKey;
        Hint hint = hintMockHandler.mockHintList().stream().filter(h -> h.getKey().equals(finalHintKey)).findFirst().get();
        String expectedTitle = creditStateDTO.getTitle().formatted(NumberUtil.convertNumberToText(creditEngineResponseDto.getMaxLevelAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE)));

        assertEquals(2, adaptedSection.getCreditState().getActionButtonsCount());
        assertEquals(expectedTitle, adaptedSection.getCreditState().getTitle());
        assertEquals(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_ACTIVE), adaptedSection.getCreditState().getBadgeStatus().getText());

        assertEquals(productStatusDtos.get(0).getMaxAmount().toString(), adaptedSection.getCreditState().getAvailableAmount().getValue().getRawValue());
        assertEquals(creditStateDTO.getAvailableAmountDescription(), adaptedSection.getCreditState().getAvailableAmountDescription());
        assertEquals(hint.getMessage(), adaptedSection.getCreditState().getHints(0).getMessage());
        assertEquals(hint.isHasIcon(), adaptedSection.getCreditState().getHints(0).getHasIcon());
        assertEquals(0, adaptedSection.getCreditState().getCreditStateStepsCount());
    }

    @ParameterizedTest
    @MethodSource({"mockUserBlockCreditStatesMethodSource"})
    void givenCreditEnginResponse_whenStateIsUserBlockAndCreditEnginStatusIsBlock_thenValidateAdaptedSection(CreditEngineResponseDto creditEngineResponseDto) {
        when(productGrayListManagementService.isGrayList(any(Product.class), any(ProductStatusDto.class), anyString()))
                .thenReturn(false);
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForGrayList();
        ProductStatusDto productStatusDto = productStatusDtos.get(0);
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.BLOCK_USER);
        note.put(ConditionSectionBundle.PRODUCT, productStatusDto);
        note.put(ConditionSectionBundle.CREDIT_STATE, creditEngineResponseDto);
        note.put(ConditionSectionBundle.CONDITION_SECTION, ConditionSectionMockHandler.mockConditionSection());
        note.put(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS, productMockHandler.mockCustomerProductDetailDto(false, productStatusDto.getCode()));

        var creditStateDTO = conditionSectionMockHandler.mockBlockCreditStateDto();
        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(creditStateDTO)
                .bundle(note)
                .sectionChileId("")
                .build();

        LoanConditionSection adaptedSection = creditStateAdapterImpl.adapt(dto);

        HintKey hintKey = hintMapper.mapToHintType(creditEngineResponseDto.getState());
        Hint hint = hintMockHandler.mockHintList().stream().filter(h -> h.getKey().equals(hintKey)).findFirst().get();
        assertEquals(0, adaptedSection.getCreditState().getActionButtonsCount());

        if (creditEngineResponseDto.getState().getReason().equals(CreditEngineReason.IN_PROGRESS_LOAN.getReason()) || creditEngineResponseDto.getState().getReason().equals(CreditEngineReason.WHITELIST_LOAN.getReason())) {
            String expectedTitle = creditStateDTO.getTitle().formatted(NumberUtil.convertNumberToText(creditEngineResponseDto.getMaxLevelAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE)));
            assertEquals(expectedTitle, adaptedSection.getCreditState().getTitle());
        } else {
            assertEquals("", adaptedSection.getCreditState().getTitle());
        }

        if (creditEngineResponseDto.getState().getReason().equals(CreditEngineReason.IN_PROGRESS_LOAN.getReason()) || creditEngineResponseDto.getState().getReason().equals(CreditEngineReason.WHITELIST_LOAN.getReason())) {
            assertEquals(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_INACTIVE), adaptedSection.getCreditState().getBadgeStatus().getText());
        } else {
            assertEquals(LoanBadgeStatus.getDefaultInstance(), adaptedSection.getCreditState().getBadgeStatus());
        }

        assertEquals(Amount.getDefaultInstance(), adaptedSection.getCreditState().getAvailableAmount());
        assertTrue(adaptedSection.getCreditState().getAvailableAmountDescription().isEmpty());
        assertEquals(hint.getMessage(), adaptedSection.getCreditState().getHints(0).getMessage());
        assertEquals(hint.isHasIcon(), adaptedSection.getCreditState().getHints(0).getHasIcon());
        assertEquals(0, adaptedSection.getCreditState().getCreditStateStepsCount());
    }

    @ParameterizedTest
    @MethodSource({"mockLoanBlockCreditStatesMethodSource"})
    void givenCreditEnginResponse_whenStateIsLoanBlockAndCreditEnginStatusIsBlock_thenValidateAdaptedSection(CreditEngineResponseDto creditEngineResponseDto) {
        when(productGrayListManagementService.isGrayList(any(Product.class), any(ProductStatusDto.class), anyString()))
                .thenReturn(false);
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForGrayList();
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.BLOCK_LOAN);
        ProductStatusDto productStatusDto = productStatusDtos.get(0);
        note.put(ConditionSectionBundle.PRODUCT, productStatusDto);
        note.put(ConditionSectionBundle.CREDIT_STATE, creditEngineResponseDto);
        note.put(ConditionSectionBundle.CONDITION_SECTION, ConditionSectionMockHandler.mockConditionSection());
        note.put(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS, productMockHandler.mockCustomerProductDetailDto(false, productStatusDto.getCode()));

        var creditStateDTO = conditionSectionMockHandler.mockBlockCreditStateDto();
        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(creditStateDTO)
                .bundle(note)
                .sectionChileId("")
                .build();

        LoanConditionSection adaptedSection = creditStateAdapterImpl.adapt(dto);

        HintKey hintKey = hintMapper.mapToHintType(creditEngineResponseDto.getState());
        Hint hint = hintMockHandler.mockHintList().stream().filter(h -> h.getKey().equals(hintKey)).findFirst().get();
        assertEquals(0, adaptedSection.getCreditState().getActionButtonsCount());

        if (creditEngineResponseDto.getState().getReason().equals(CreditEngineReason.IN_PROGRESS_LOAN.getReason()) || creditEngineResponseDto.getState().getReason().equals(CreditEngineReason.WHITELIST_LOAN.getReason())) {
            String expectedTitle = creditStateDTO.getTitle().formatted(NumberUtil.convertNumberToText(creditEngineResponseDto.getMaxLevelAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE)));
            assertEquals(expectedTitle, adaptedSection.getCreditState().getTitle());
        } else {
            assertEquals("", adaptedSection.getCreditState().getTitle());
        }

        if (creditEngineResponseDto.getState().getReason().equals(CreditEngineReason.IN_PROGRESS_LOAN.getReason()) || creditEngineResponseDto.getState().getReason().equals(CreditEngineReason.WHITELIST_LOAN.getReason())) {
            assertEquals(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_INACTIVE), adaptedSection.getCreditState().getBadgeStatus().getText());
        } else {
            assertEquals(LoanBadgeStatus.getDefaultInstance(), adaptedSection.getCreditState().getBadgeStatus());
        }

        assertEquals(Amount.getDefaultInstance(), adaptedSection.getCreditState().getAvailableAmount());
        assertTrue(adaptedSection.getCreditState().getAvailableAmountDescription().isEmpty());
        assertEquals(hint.getMessage(), adaptedSection.getCreditState().getHints(0).getMessage());
        assertEquals(hint.isHasIcon(), adaptedSection.getCreditState().getHints(0).getHasIcon());
        assertEquals(0, adaptedSection.getCreditState().getCreditStateStepsCount());
    }

    @Test
    void givenCreditEnginResponse_whenStateIsWhiteListAndCreditEnginStatusIsCompletedAndReasonIsVIP_thenValidateAdaptedSection() {
        when(productGrayListManagementService.isGrayList(any(Product.class), any(ProductStatusDto.class), anyString()))
                .thenReturn(false);
        CreditEngineResponseDto creditEngineResponseDto = creditEngineMockHandler.mockVipCreditStates();
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.WHITE_LIST_NEXT_STEP);
        ProductStatusDto productStatusDto = productStatusDtos.get(0);
        note.put(ConditionSectionBundle.PRODUCT, productStatusDto);
        note.put(ConditionSectionBundle.CREDIT_STATE, creditEngineResponseDto);
        note.put(ConditionSectionBundle.CONDITION_SECTION, ConditionSectionMockHandler.mockConditionSection());
        note.put(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS, productMockHandler.mockCustomerProductDetailDto(true, productStatusDto.getCode()));

        var creditStateDTO = conditionSectionMockHandler.mockNextLoanWhiteListCreditStateDto();
        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(creditStateDTO)
                .bundle(note)
                .sectionChileId("")
                .build();

        LoanConditionSection adaptedSection = creditStateAdapterImpl.adapt(dto);

        HintKey hintKey = hintMapper.mapToHintType(creditEngineResponseDto.getState());
        List<Hint> hints = hintMockHandler.mockHintList();
        Hint hint = hints.stream().filter(h -> h.getKey().equals(hintKey)).findFirst().get();
        Hint titleHint = hints.stream().filter(hint1 -> HintKey.CREDIT_STATE_VIP_TITLE.equals(hint1.getKey())).findFirst().get();

        assertEquals(2, adaptedSection.getCreditState().getActionButtonsCount());
        assertEquals(titleHint.getMessage(), adaptedSection.getCreditState().getTitle());
        assertEquals(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_ACTIVE), adaptedSection.getCreditState().getBadgeStatus().getText());
        assertEquals(productStatusDto.getMaxAmount().toString(), adaptedSection.getCreditState().getAvailableAmount().getValue().getRawValue());
        assertEquals(creditStateDTO.getAvailableAmountDescription(), adaptedSection.getCreditState().getAvailableAmountDescription());
        assertEquals(hint.getMessage(), adaptedSection.getCreditState().getHints(0).getMessage());
        assertEquals(hint.isHasIcon(), adaptedSection.getCreditState().getHints(0).getHasIcon());
        assertEquals(0, adaptedSection.getCreditState().getCreditStateStepsCount());
    }

    @Test
    void givenCreditEnginResponse_whenStateIsWaitingAndCreditEnginStatusIsWaiting_thenValidateAdaptedSection() {
        when(productGrayListManagementService.isGrayList(any(Product.class), any(ProductStatusDto.class), anyString()))
                .thenReturn(true);
        CreditEngineResponseDto creditEngineResponseDto = creditEngineMockHandler.mockWaitingCreditState();
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForGrayList();
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.GRAY_LIST_NEXT_STEP);
        ProductStatusDto productStatusDto = productStatusDtos.get(0);
        note.put(ConditionSectionBundle.PRODUCT, productStatusDto);
        note.put(ConditionSectionBundle.CREDIT_STATE, creditEngineResponseDto);
        note.put(ConditionSectionBundle.CONDITION_SECTION, ConditionSectionMockHandler.mockConditionSection());
        note.put(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS, productMockHandler.mockCustomerProductDetailDto(false, productStatusDto.getCode()));

        var creditStateDTO = conditionSectionMockHandler.mockNextStepLoanGrayListCreditStateDto();
        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(creditStateDTO)
                .bundle(note)
                .sectionChileId("")
                .build();

        LoanConditionSection adaptedSection = creditStateAdapterImpl.adapt(dto);

        HintKey hintKey = hintMapper.mapToHintType(creditEngineResponseDto.getState());
        Hint hint = hintMockHandler.mockHintList().stream().filter(h -> h.getKey().equals(hintKey)).findFirst().get();

        assertEquals(1, adaptedSection.getCreditState().getActionButtonsCount());
        String expectedTitle = creditStateDTO.getTitle().formatted(NumberUtil.convertNumberToText(creditEngineResponseDto.getMaxLevelAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE)));
        assertEquals(expectedTitle, adaptedSection.getCreditState().getTitle());
        assertEquals(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_INACTIVE), adaptedSection.getCreditState().getBadgeStatus().getText());
        assertEquals(Amount.getDefaultInstance(), adaptedSection.getCreditState().getAvailableAmount());
        assertTrue(adaptedSection.getCreditState().getAvailableAmountDescription().isEmpty());
        assertEquals(hint.getMessage(), adaptedSection.getCreditState().getHints(0).getMessage());
        assertEquals(hint.isHasIcon(), adaptedSection.getCreditState().getHints(0).getHasIcon());
        assertEquals(0, adaptedSection.getCreditState().getCreditStateStepsCount());
    }

    @Test
    void givenGrayListCreditState_whenProductStatusIsGrayListAndCreditEngineIsNotRequired_thenValidateAdaptedSection() {
        when(productGrayListManagementService.isGrayList(any(Product.class), any(ProductStatusDto.class), anyString()))
                .thenReturn(true);
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForGrayList();
        ProductStatusDto productStatusDto = productStatusDtos.get(0);
        CustomerProductDetailDTO customerProductDetailDto = productMockHandler.mockCustomerProductDetailDto(false,productStatusDto.getCode());
        customerProductDetailDto.setCreditEngineInquiryRequired(false);
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.GRAY_LIST_FIRST_STEP);
        note.put(ConditionSectionBundle.PRODUCT, productStatusDto);
        note.put(ConditionSectionBundle.CONDITION_SECTION, ConditionSectionMockHandler.mockConditionSection());
        note.put(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS, customerProductDetailDto);

        var creditStateDTO = conditionSectionMockHandler.mockGrayListCreditState();
        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(creditStateDTO)
                .bundle(note)
                .sectionChileId("")
                .build();

        LoanConditionSection adaptedSection = creditStateAdapterImpl.adapt(dto);

        String expectedTitle = creditStateDTO.getTitle().formatted(NumberUtil.convertNumberToText(productStatusDto.getMaxAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE)));
        assertEquals(0, adaptedSection.getCreditState().getActionButtonsCount());
        assertEquals(expectedTitle, adaptedSection.getCreditState().getTitle());
        assertEquals(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_INACTIVE), adaptedSection.getCreditState().getBadgeStatus().getText());
    }

    @Test
    void givenWhiteListCreditState_whenProductStatusIsWhiteListAndCreditEngineIsNotRequired_thenValidateAdaptedSection() {
        when(productGrayListManagementService.isGrayList(any(Product.class), any(ProductStatusDto.class), anyString()))
                .thenReturn(false);
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        ProductStatusDto productStatusDto = productStatusDtos.get(0);
        CustomerProductDetailDTO customerProductDetailDto = productMockHandler.mockCustomerProductDetailDto(true, productStatusDto.getCode());
        customerProductDetailDto.setCreditEngineInquiryRequired(false);
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.WHITE_LIST_FIRST_STEP);
        note.put(ConditionSectionBundle.PRODUCT, productStatusDto);
        note.put(ConditionSectionBundle.CONDITION_SECTION, ConditionSectionMockHandler.mockConditionSection());
        note.put(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS, customerProductDetailDto);

        var creditStateDTO = conditionSectionMockHandler.mockWhiteListCreditState();
        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(creditStateDTO)
                .bundle(note)
                .sectionChileId("")
                .build();

        LoanConditionSection adaptedSection = creditStateAdapterImpl.adapt(dto);

        String expectedTitle = creditStateDTO.getTitle().formatted(NumberUtil.convertNumberToText(productStatusDto.getMaxAmount(), LocaleContextHolder.getLocale()).concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE)));
        assertEquals(1, adaptedSection.getCreditState().getActionButtonsCount());
        assertEquals(expectedTitle, adaptedSection.getCreditState().getTitle());
        assertEquals(MessageUtil.getMessage(MessageKey.CONDITION_CREDIT_STATE_BADGE_ACTIVE), adaptedSection.getCreditState().getBadgeStatus().getText());
    }

    @AfterEach
    public void afterEach() {
        securityUtilsMockedStatic.close();
    }
}