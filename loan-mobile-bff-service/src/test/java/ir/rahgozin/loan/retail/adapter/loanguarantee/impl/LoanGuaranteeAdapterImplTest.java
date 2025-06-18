package ir.rahgozin.loan.retail.adapter.loanguarantee.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.retail.adapter.loanguarantee.LoanGuaranteeAdapter;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.base.TestHelper;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.PlaceHolderUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeRequestDTO;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapperImpl;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.utils.mockhandler.BFFConfigurationMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.GuaranteeMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ImageAssetFactoryMockHandler;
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
import solutions.saman.bluebank.LoanGuarantee;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        LoanGuaranteeAdapterImpl.class,
        ProtoMapperUtilImpl.class,
        GuarantorMapperImpl.class,
        BFFConfigurationMockHandler.class,
        PlaceHolderUtil.class

})
class LoanGuaranteeAdapterImplTest extends BaseUnitTest {
    @Autowired
    LoanGuaranteeAdapter loanGuaranteeAdapter;
    @MockBean
    ImageAssetFactory imageAssetFactory;
    @MockBean
    GlobalAppInfo globalAppInfo;
    @Autowired
    BFFConfigurationMockHandler bffConfigurationMockHandler;
    @MockBean
    BFFConfigurationService bffConfigurationService;

    MockedStatic<SecurityUtils> securityUtilsMockedStatic;


    @BeforeEach
    void setUp() {
        securityUtilsMockedStatic = mockStatic(SecurityUtils.class);
        when(SecurityUtils.getCif())
                .thenReturn(TestHelper.getUSER_CIF());
        when(imageAssetFactory.createImagePath(anyString(), anyString()))
                .thenReturn(ImageAssetFactoryMockHandler.mockImageAsset());
        when(globalAppInfo.getGuaranteeImagePath())
                .thenReturn("Guarantee");
    }

    @Test
    void givenLoanGuaranteeRequest_whileGuarantorStatusIsWaitingForApprove_thenValidateAdaptedLoanGuarantee() {
        LoanGuaranteeRequestDTO loanGuaranteeRequestDTO = GuaranteeMockHandler.mockLoanGuaranteeRequestList(GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE).get(0);

        Mockito.when(bffConfigurationService.getGeneralConfig(any(BFFConfigurationEnum.class)))
                .thenReturn(bffConfigurationMockHandler.mockBFFConfigurationForLOAN_GUARANTEE_DETAILS_PAGE_DEEP_LINK());
        Mockito.when(bffConfigurationService.getGeneralConfig(any(BFFConfigurationEnum.class)))
                .thenReturn(bffConfigurationMockHandler.mockBFFConfigurationForGUARANTEE_TEMPLATE_PAGE_DEEP_LINK());

        LoanGuarantee adaptedLoanGuarantee = loanGuaranteeAdapter.adaptLoanGuaranteeRequest(loanGuaranteeRequestDTO);

        assertEquals(loanGuaranteeRequestDTO.getGuaranteeId(), adaptedLoanGuarantee.getGuaranteeId());
        assertEquals(loanGuaranteeRequestDTO.getLoanAmount().toString(), adaptedLoanGuarantee.getLoanAmount().getValue().getRawValue());
    }

    @Test
    void givenLoanGuaranteeDTO_whileGuarantorStatusIsWaitingForApprove_thenValidateAdaptedLoanGuarantee() {
        LoanGuaranteeDTO loanGuaranteeDTO = GuaranteeMockHandler.mockLoanGuaranteeDTO(List.of(GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE,
                GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE));
        loanGuaranteeDTO.getGuarantorDetail().getGuarantors().get(0).setCif(TestHelper.getUSER_CIF());

        LoanGuarantee adaptedLoanGuarantee = loanGuaranteeAdapter.adaptLoanGuaranteeDTO(loanGuaranteeDTO);

        assertEquals(loanGuaranteeDTO.getGuaranteeId(), adaptedLoanGuarantee.getGuaranteeId());
        assertEquals(loanGuaranteeDTO.getLoanApplicationInfo().getPrincipalAmount().toString(), adaptedLoanGuarantee.getLoanAmount().getValue().getRawValue());
        assertEquals(loanGuaranteeDTO.getLoanApplicationInfo().getTotalRepaymentAmount().toString(), adaptedLoanGuarantee.getTotalRepaymentAmount().getValue().getRawValue());
        assertEquals(loanGuaranteeDTO.getLoanApplicationInfo().getTotalRepaymentAmount().toString(), adaptedLoanGuarantee.getGuaranteeAmount().getValue().getRawValue());
    }


    @AfterEach
    public void afterEach() {
        securityUtilsMockedStatic.close();
    }
}