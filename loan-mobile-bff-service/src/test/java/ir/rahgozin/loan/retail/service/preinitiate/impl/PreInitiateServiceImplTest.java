package ir.rahgozin.loan.retail.service.preinitiate.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.client.creditengine.CreditEngineFeignHandlerImpl;
import ir.rahgozin.loan.retail.client.creditengine.client.CreditEngineFeign;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineCustomerActionDto;
import ir.rahgozin.loan.retail.client.loanonboarding.ProductOnboardingFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.utils.BffSystemConfig;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.repository.productgraylist.ProductGrayListRepository;
import ir.rahgozin.loan.retail.service.hint.HintManagementService;
import ir.rahgozin.loan.retail.service.hint.HintProfileService;
import ir.rahgozin.loan.retail.service.hint.impl.HintManagementServiceImpl;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.preinitiate.PreInitiateService;
import ir.rahgozin.loan.retail.service.preinitiate.mapper.PreInitiateServiceMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.service.product.impl.ProductStatusServiceImpl;
import ir.rahgozin.loan.retail.service.productgraylist.impl.ProductGrayListManagementServiceImpl;
import ir.rahgozin.loan.retail.service.productgraylist.impl.ProductGrayListServiceImpl;
import ir.rahgozin.loan.retail.utils.mockhandler.CreditEngineMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.HintMockHandler;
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
import solutions.saman.bluebank.LoanApplicationPreInitiateQuery;
import solutions.saman.bluebank.services.LoanApplicationPreInitiateRequest;
import solutions.saman.bluebank.services.LoanApplicationPreInitiateResponse;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        PreInitiateServiceImpl.class,
        CreditEngineMockHandler.class,
        HintMapperImpl.class,
        ProtoMapperUtilImpl.class,
        HintMockHandler.class,
        HintManagementServiceImpl.class,
        ProductStatusServiceImpl.class,
        PreInitiateServiceMapperImpl.class,
        CreditEngineFeignHandlerImpl.class,
        ProductGrayListManagementServiceImpl.class,
        ProductGrayListServiceImpl.class,
        ProductMockHandler.class
})
class PreInitiateServiceImplTest extends BaseUnitTest {
    @Autowired
    ProductMockHandler productMockHandler;
    @Autowired
    PreInitiateService preInitiateService;
    @Autowired
    HintManagementService hintManagementService;
    @Autowired
    CreditEngineMockHandler creditEngineMockHandler;
    @Autowired
    HintMockHandler hintMockHandler;
    @MockBean
    ProductOnboardingFeignHandler productOnboardingFeignHandler;
    @MockBean
    ProductService productService;
    @MockBean
    CreditEngineFeign creditEngineFeign;
    @MockBean
    ProductGrayListRepository productGrayListRepository;
    @MockBean
    BffSystemConfig bffSystemConfig;
    @MockBean
    HintProfileService hintProfileService;

    MockedStatic<SecurityUtils> securityUtilsMockedStatic;

    @BeforeEach
    void setUp() {
        securityUtilsMockedStatic = Mockito.mockStatic(SecurityUtils.class);
        when(SecurityUtils.getCif()).thenReturn("10003333");
        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), anyList()))
                .thenReturn(productStatusDtos);
        when(productService.getByCode(anyString()))
                .thenReturn(productMockHandler.mockProductWithPreInitiateState());
        when(productService.getProductHintsByPages(anyString(), anyList()))
                .thenReturn(hintMockHandler.mockHintList());
        when(bffSystemConfig.getLoanApplicationActionsDatePattern()).thenReturn("E dd MMM yyyy HH:mm");
        when(productService.getVisibleBannerProductCodes())
                .thenReturn(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListTrue());
    }

    @Test
    void givenPreInitiateRequest_whenUserIsWhiteListAndHasActions_thenValidatePreInitiateResponse() {
        LoanApplicationPreInitiateRequest request = LoanApplicationPreInitiateRequest.newBuilder()
                .setLoanApplicationPreInitiateQuery(LoanApplicationPreInitiateQuery.newBuilder()
                        .setLoanProductId("10")
                        .build())
                .build();

        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForWhiteList();
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), anyList()))
                .thenReturn(productStatusDtos);
        ProductStatusDto productStatusDto = productStatusDtos.get(0);
        List<CreditEngineCustomerActionDto> userActionDtos = creditEngineMockHandler.mockUserActions(10, productStatusDto.getMaxAmount());
        when(creditEngineFeign.getCustomerActions(anyString(), anyString(), any()))
                .thenReturn(userActionDtos);

        LoanApplicationPreInitiateResponse loanApplicationPreInitiateResponse = preInitiateService.preInitiate(request);

        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_PRODUCT_PREFIX).concat(productStatusDto.getName()), loanApplicationPreInitiateResponse.getLoanApplicationPreInitiate().getTitle());
        assertEquals(productStatusDto.getMaxAmount().toString(), loanApplicationPreInitiateResponse.getLoanApplicationPreInitiate().getAvailableAmount().getValue().getRawValue());
        assertEquals(userActionDtos.get(0).getDescription(), loanApplicationPreInitiateResponse.getLoanApplicationPreInitiate().getActions(0).getTitle());
        assertEquals(userActionDtos.get(0).getReferenceNumber(), loanApplicationPreInitiateResponse.getLoanApplicationPreInitiate().getActions(0).getId());
    }

    @Test
    void givenPreInitiateRequest_whenUserIsGrayList_thenDoesThrowException() {
        LoanApplicationPreInitiateRequest request = LoanApplicationPreInitiateRequest.newBuilder()
                .setLoanApplicationPreInitiateQuery(LoanApplicationPreInitiateQuery.newBuilder()
                        .setLoanProductId("10")
                        .build())
                .build();

        List<ProductStatusDto> productStatusDtos = productMockHandler.mockProductStatusDtoListForGrayList();
        when(productOnboardingFeignHandler.getEligibleProductStatus(anyString(), anyList()))
                .thenReturn(productStatusDtos);

        assertThrows(LoanGeneralException.class, () -> preInitiateService.preInitiate(request));
    }

    @Test
    void givenPreInitiateRequest_whenProductDoesNotSupportInitiate_thenDoesThrowException() {
        LoanApplicationPreInitiateRequest request = LoanApplicationPreInitiateRequest.newBuilder()
                .setLoanApplicationPreInitiateQuery(LoanApplicationPreInitiateQuery.newBuilder()
                        .setLoanProductId("10")
                        .build())
                .build();

        when(productService.getByCode(anyString()))
                .thenReturn(productMockHandler.mockActiveVisibleProductListWithVisibleInLoanListTrue().get(0));

        assertThrows(LoanGeneralException.class, () -> preInitiateService.preInitiate(request));
    }

    @AfterEach
    public void afterEach() {
        securityUtilsMockedStatic.close();
    }
}