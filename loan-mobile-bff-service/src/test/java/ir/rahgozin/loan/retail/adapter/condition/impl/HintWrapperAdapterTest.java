package ir.rahgozin.loan.retail.adapter.condition.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.HintKey;
import ir.rahgozin.loan.retail.model.mapper.ActionButtonMapperImpl;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapperImpl;
import ir.rahgozin.loan.retail.service.hint.HintProfileService;
import ir.rahgozin.loan.retail.service.hint.impl.HintManagementServiceImpl;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.service.product.ProductStatusService;
import ir.rahgozin.loan.retail.service.productgraylist.ProductGrayListManagementService;
import ir.rahgozin.loan.retail.utils.mockhandler.ConditionSectionMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.HintMockHandler;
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
import solutions.saman.bluebank.LoanConditionSection;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({ActionButtonMapperImpl.class,
        ProductMockHandler.class,
        LoanApplicationMockHandler.class,
        ConditionTemplateMapperImpl.class,
        HintWrapperAdapter.class,
        HintMapperImpl.class,
        HintManagementServiceImpl.class
})
class HintWrapperAdapterTest extends BaseUnitTest {
    @Autowired
    HintWrapperAdapter hintWrapperAdapter;
    @Autowired
    ProductMockHandler productMockHandler;
    @MockBean
    ProductService productService;
    @MockBean
    ProductStatusService productStatusService;
    @MockBean
    ProductGrayListManagementService productGrayListManagementService;
    @MockBean
    GlobalAppInfo globalAppInfo;
    @MockBean
    ImageAssetFactory imageAssetFactory;
    @MockBean
    HintProfileService hintProfileService;

    MockedStatic<SecurityUtils> securityUtilsMockedStatic;

    @BeforeEach
    void setUp() {
        when(productService.getByCode(any()))
                .thenReturn(productMockHandler.mockProductForCondition(ConditionTemplate.State.WAITING_FOR_ADD_GUARANTOR, false));
        when(productService.getProductHintsByHintProfileIdAndPages(anyLong(), anyList()))
                .thenReturn(HintMockHandler.mockHintList());
        securityUtilsMockedStatic = Mockito.mockStatic(SecurityUtils.class);
        when(SecurityUtils.getCif())
                .thenReturn("10003333");
    }

    @Test
    void adapt() {
        when(productGrayListManagementService.isGrayList(any(), any(), anyString()))
                .thenReturn(false);
        when(productStatusService.isWhiteList(any()))
                .thenReturn(true);
        GetLoanApplicationDto loanApplicationDto = LoanApplicationMockHandler.mockGetLoanApplicationDtoWithGuarantor(GetLoanApplicationDto.Status.WAITING_FOR_ADD_GUARANTOR, 3, 1);
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, ConditionTemplate.State.WAITING_FOR_ADD_GUARANTOR);
        note.put(ConditionSectionBundle.PRODUCT, productStatusDtos.get(0));
        note.put(ConditionSectionBundle.CONDITION_SECTION, ConditionSectionMockHandler.mockConditionSection());
        note.put(ConditionSectionBundle.LOAN_APPLICATION, loanApplicationDto);
        List<String> guarantorsCif = loanApplicationDto.getGuarantorDetail().getGuarantors().stream().map(GuarantorDTO::getCif).toList();
        note.put(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS, productMockHandler.mockCustomerProductDetailDto(guarantorsCif));

        var hintWrapperDTO = ConditionSectionMockHandler.mockHintWrapper(HintKey.WAITING_FOR_ADD_GUARANTOR);
        var dto = LoanConditionSectionAdapterDTO.builder()
                .sectionId("1")
                .object(hintWrapperDTO)
                .bundle(note)
                .sectionChileId("")
                .build();

        LoanConditionSection adaptedHintWrapper = hintWrapperAdapter.adapt(dto);

        List<Hint> hints = HintMockHandler.mockHintList();
        Hint expectedHint = hints.stream().filter(hint -> hint.getKey().equals(HintKey.WAITING_FOR_ADD_GUARANTOR)).findFirst().get();
        assertEquals(expectedHint.getMessage(), adaptedHintWrapper.getConditionHint().getMessage());
    }

    @AfterEach
    public void afterEach() {
        securityUtilsMockedStatic.close();
    }
}